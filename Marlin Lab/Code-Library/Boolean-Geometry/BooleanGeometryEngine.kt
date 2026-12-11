package com.marlin.codelibrary.booleangeometry

import com.marlin.codelibrary.geometry.Vec2
import de.stefan_oltmann.polybool.Epsilon
import de.stefan_oltmann.polybool.PolyBool
import de.stefan_oltmann.polybool.models.Polygon

enum class BooleanOperation { UNION, INTERSECTION, SUBTRACT, XOR }

data class BooleanGeometryOptions(
    val epsilon: Double = 1e-8,
    val maxInputVertices: Int = 50_000,
) {
    init { require(epsilon.isFinite() && epsilon > 0.0); require(maxInputVertices >= 3) }
}

data class BooleanGeometryInput(val id: String, val contours: List<List<Vec2>>) {
    init { require(id.isNotBlank()); require(contours.isNotEmpty()) }
}

data class BooleanGeometryResult(
    val contours: List<List<Vec2>>,
    val operation: BooleanOperation,
    val sourceIds: Set<String>,
    val inputVertexCount: Int,
    val outputVertexCount: Int,
    val diagnostics: List<String> = emptyList(),
)

sealed interface BooleanGeometryFailure {
    data object NoOperands : BooleanGeometryFailure
    data class InvalidInput(val operandId: String, val reason: String) : BooleanGeometryFailure
    data class ComplexityLimit(val count: Int, val limit: Int) : BooleanGeometryFailure
    data class EngineFailure(val message: String) : BooleanGeometryFailure
}

sealed interface BooleanGeometryOutcome {
    data class Success(val result: BooleanGeometryResult) : BooleanGeometryOutcome
    data class Failure(val reason: BooleanGeometryFailure) : BooleanGeometryOutcome
}

/**
 * Adapter around the pinned MIT PolyBool sweep-line implementation.
 * Inputs remain immutable; the host must validate and commit output through history.
 */
object BooleanGeometryEngine {
    fun combine(
        operands: List<BooleanGeometryInput>,
        operation: BooleanOperation,
        options: BooleanGeometryOptions = BooleanGeometryOptions(),
    ): BooleanGeometryOutcome {
        if (operands.isEmpty()) return BooleanGeometryOutcome.Failure(BooleanGeometryFailure.NoOperands)
        var vertexCount = 0
        for (operand in operands) {
            if (operand.contours.isEmpty()) return invalid(operand.id, "No contours were supplied.")
            for (contour in operand.contours) {
                if (contour.size < 3) return invalid(operand.id, "Each contour requires at least three vertices.")
                if (contour.any { !it.x.isFinite() || !it.y.isFinite() }) {
                    return invalid(operand.id, "Coordinates must be finite.")
                }
                vertexCount += contour.size
                if (vertexCount > options.maxInputVertices) {
                    return BooleanGeometryOutcome.Failure(
                        BooleanGeometryFailure.ComplexityLimit(vertexCount, options.maxInputVertices),
                    )
                }
            }
        }

        return try {
            val epsilon = Epsilon(options.epsilon)
            var result = toPolygon(operands.first())
            operands.drop(1).forEach { operand ->
                val next = toPolygon(operand)
                result = when (operation) {
                    BooleanOperation.UNION -> PolyBool.union(epsilon, result, next)
                    BooleanOperation.INTERSECTION -> PolyBool.intersect(epsilon, result, next)
                    BooleanOperation.SUBTRACT -> PolyBool.difference(epsilon, result, next)
                    BooleanOperation.XOR -> PolyBool.xor(epsilon, result, next)
                }
            }
            val contours = result.regions.map { region ->
                region.map { point -> Vec2(point[0].toFloat(), point[1].toFloat()) }
            }.filter { it.size >= 3 }
            if (contours.any { contour -> contour.any { !it.x.isFinite() || !it.y.isFinite() } }) {
                BooleanGeometryOutcome.Failure(BooleanGeometryFailure.EngineFailure("The engine produced non-finite coordinates."))
            } else {
                BooleanGeometryOutcome.Success(
                    BooleanGeometryResult(
                        contours = contours,
                        operation = operation,
                        sourceIds = operands.map { it.id }.toSet(),
                        inputVertexCount = vertexCount,
                        outputVertexCount = contours.sumOf { it.size },
                        diagnostics = if (contours.isEmpty()) listOf("The operation produced an empty region set.") else emptyList(),
                    ),
                )
            }
        } catch (failure: Exception) {
            BooleanGeometryOutcome.Failure(
                BooleanGeometryFailure.EngineFailure(failure.message?.take(240) ?: failure::class.simpleName.orEmpty()),
            )
        }
    }

    private fun invalid(id: String, reason: String) =
        BooleanGeometryOutcome.Failure(BooleanGeometryFailure.InvalidInput(id, reason))

    private fun toPolygon(input: BooleanGeometryInput) = Polygon(
        regions = input.contours.map { contour ->
            contour.map { doubleArrayOf(it.x.toDouble(), it.y.toDouble()) }
        },
        isInverted = false,
    )
}
