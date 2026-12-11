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

data class BooleanGeometryInput(
    val id: String,
    val contours: List<List<Vec2>>,
    val isInverted: Boolean = false,
) {
    init { require(id.isNotBlank()); require(contours.isNotEmpty()) }
}

data class BooleanGeometryResult(
    val contours: List<List<Vec2>>,
    val operation: BooleanOperation,
    val sourceIds: Set<String>,
    val inputVertexCount: Int,
    val outputVertexCount: Int,
    val isInverted: Boolean = false,
    val diagnostics: List<String> = emptyList(),
) {
    /** Signed contour sum preserves opposite winding for inner boundary loops. */
    fun signedArea(): Double = contours.sumOf { contour ->
        contour.indices.sumOf { index ->
            val a = contour[index]
            val b = contour[(index + 1) % contour.size]
            a.x.toDouble() * b.y - b.x.toDouble() * a.y
        } * 0.5
    } * if (isInverted) -1.0 else 1.0
}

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

object BooleanGeometryEngine {
    fun combine(
        operands: List<BooleanGeometryInput>,
        operation: BooleanOperation,
        options: BooleanGeometryOptions = BooleanGeometryOptions(),
    ): BooleanGeometryOutcome {
        if (operands.isEmpty()) return BooleanGeometryOutcome.Failure(BooleanGeometryFailure.NoOperands)
        if (operands.map { it.id }.toSet().size != operands.size) {
            return invalid(operands.first().id, "Operand IDs must be unique.")
        }
        var vertexCount = 0
        for (operand in operands) {
            for (contour in operand.contours) {
                if (contour.size < 3) return invalid(operand.id, "Each contour requires at least three vertices.")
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
            val rawContours = result.regions.map { region ->
                region.map { point -> Vec2(point[0].toFloat(), point[1].toFloat()) }
            }.filter { it.size >= 3 }
            val contours = normalizeContourWinding(rawContours)
            BooleanGeometryOutcome.Success(
                BooleanGeometryResult(
                    contours = contours,
                    operation = operation,
                    sourceIds = operands.map { it.id }.toSet(),
                    inputVertexCount = vertexCount,
                    outputVertexCount = contours.sumOf { it.size },
                    isInverted = result.isInverted,
                    diagnostics = if (contours.isEmpty()) listOf("The operation produced an empty region set.") else emptyList(),
                ),
            )
        } catch (failure: Exception) {
            BooleanGeometryOutcome.Failure(
                BooleanGeometryFailure.EngineFailure(failure.message?.take(240) ?: failure::class.simpleName.orEmpty()),
            )
        }
    }

    private fun normalizeContourWinding(contours: List<List<Vec2>>): List<List<Vec2>> =
        contours.mapIndexed { index, contour ->
            val probe = contour.first()
            val nestingDepth = contours.indices.count { other ->
                other != index && containsPoint(contours[other], probe)
            }
            val shouldBePositive = nestingDepth % 2 == 0
            val isPositive = signedArea(contour) >= 0.0
            if (shouldBePositive == isPositive) contour else contour.reversed()
        }

    private fun signedArea(contour: List<Vec2>): Double =
        contour.indices.sumOf { index ->
            val a = contour[index]
            val b = contour[(index + 1) % contour.size]
            a.x.toDouble() * b.y - b.x.toDouble() * a.y
        } * 0.5

    private fun containsPoint(contour: List<Vec2>, point: Vec2): Boolean {
        var inside = false
        var previous = contour.last()
        for (current in contour) {
            val crosses = (current.y > point.y) != (previous.y > point.y)
            if (crosses) {
                val xAtY = (previous.x - current.x) *
                    (point.y - current.y) / (previous.y - current.y) + current.x
                if (point.x < xAtY) inside = !inside
            }
            previous = current
        }
        return inside
    }

    private fun invalid(id: String, reason: String) =
        BooleanGeometryOutcome.Failure(BooleanGeometryFailure.InvalidInput(id, reason))

    private fun toPolygon(input: BooleanGeometryInput) = Polygon(
        regions = input.contours.map { contour ->
            contour.map { doubleArrayOf(it.x.toDouble(), it.y.toDouble()) }
        },
        isInverted = input.isInverted,
    )
}
