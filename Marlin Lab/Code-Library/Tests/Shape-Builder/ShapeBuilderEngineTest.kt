package com.marlin.codelibrary.shapebuilder

import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.geometry.VectorPath
import com.marlin.codelibrary.geometry.VectorPathCommand
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ShapeBuilderEngineTest {
    private fun square(id: String, left: Float, top: Float, right: Float, bottom: Float) =
        ShapeOperand(
            id,
            listOf(
                listOf(
                    Vec2(left, top), Vec2(right, top),
                    Vec2(right, bottom), Vec2(left, bottom),
                ),
            ),
        )

    private fun success(
        operands: List<ShapeOperand>,
        operation: ShapeBooleanOperation,
        options: ShapeBuilderOptions = ShapeBuilderOptions(),
    ): ShapeBuilderResult {
        val outcome = ShapeBuilderEngine.combine(operands, operation, options)
        return assertIs<ShapeBuilderOutcome.Success>(outcome).result
    }

    private fun area(contour: List<Vec2>): Float {
        var twiceArea = 0f
        contour.indices.forEach { index ->
            val a = contour[index]
            val b = contour[(index + 1) % contour.size]
            twiceArea += a.x * b.y - b.x * a.y
        }
        return abs(twiceArea) / 2f
    }

    private fun totalAbsoluteArea(result: ShapeBuilderResult): Float =
        result.contours.sumOf { area(it).toDouble() }.toFloat()

    @Test
    fun emptyOperandsReturnTypedFailure() {
        val outcome = ShapeBuilderEngine.combine(emptyList(), ShapeBooleanOperation.UNION)
        assertEquals(ShapeBuilderOutcome.Failure(ShapeBuilderError.NoOperands), outcome)
    }

    @Test
    fun singleOperandOperationsFollowDocumentedSemantics() {
        val operand = square("solo", 0f, 0f, 4f, 4f)
        assertEquals(16f, totalAbsoluteArea(success(listOf(operand), ShapeBooleanOperation.UNION)), 1e-4f)
        assertEquals(16f, totalAbsoluteArea(success(listOf(operand), ShapeBooleanOperation.INTERSECTION)), 1e-4f)
        assertTrue(success(listOf(operand), ShapeBooleanOperation.SUBTRACT).isEmpty)
        assertTrue(success(listOf(operand), ShapeBooleanOperation.EXCLUDE).isEmpty)
    }

    @Test
    fun crossingSquaresProduceExpectedAreasForAllBooleanOperations() {
        val first = square("first", 0f, 0f, 2f, 2f)
        val second = square("second", 1f, 1f, 3f, 3f)

        assertEquals(7f, totalAbsoluteArea(success(listOf(first, second), ShapeBooleanOperation.UNION)), 1e-3f)
        assertEquals(1f, totalAbsoluteArea(success(listOf(first, second), ShapeBooleanOperation.INTERSECTION)), 1e-3f)
        assertEquals(3f, totalAbsoluteArea(success(listOf(first, second), ShapeBooleanOperation.SUBTRACT)), 1e-3f)
        assertEquals(6f, totalAbsoluteArea(success(listOf(first, second), ShapeBooleanOperation.EXCLUDE)), 1e-3f)
    }

    @Test
    fun disjointOperandsRemainSeparateForUnionAndEmptyForIntersection() {
        val operands = listOf(square("a", 0f, 0f, 2f, 2f), square("b", 5f, 0f, 7f, 2f))
        val union = success(operands, ShapeBooleanOperation.UNION)
        val intersection = success(operands, ShapeBooleanOperation.INTERSECTION)

        assertEquals(2, union.contours.size)
        assertEquals(8f, totalAbsoluteArea(union), 1e-3f)
        assertTrue(intersection.isEmpty)
    }

    @Test
    fun containedSubtractionProducesOuterAndInnerBoundaries() {
        val outer = square("outer", 0f, 0f, 6f, 6f)
        val inner = square("inner", 2f, 2f, 4f, 4f)
        val result = success(listOf(outer, inner), ShapeBooleanOperation.SUBTRACT)

        assertEquals(2, result.contours.size)
        assertTrue(result.contours.all { it.size >= 3 && it.all { point -> point.x.isFinite() && point.y.isFinite() } })
        assertEquals(setOf("outer", "inner"), result.sourceIds)
    }

    @Test
    fun duplicateAdjacentVerticesDoNotCreateNonFiniteOutput() {
        val operand = ShapeOperand(
            "with-duplicate",
            listOf(listOf(Vec2(0f, 0f), Vec2(2f, 0f), Vec2(2f, 0f), Vec2(2f, 2f), Vec2(0f, 2f))),
        )
        val result = success(listOf(operand, square("overlap", 1f, 1f, 3f, 3f)), ShapeBooleanOperation.UNION)
        assertTrue(result.contours.flatten().all { it.x.isFinite() && it.y.isFinite() })
    }

    @Test
    fun segmentLimitReturnsTypedComplexityFailure() {
        fun polygon(id: String, offset: Float): ShapeOperand {
            val points = (0 until 9).map { index ->
                val angle = index * (2.0 * Math.PI / 9.0)
                Vec2(offset + kotlin.math.cos(angle).toFloat(), kotlin.math.sin(angle).toFloat())
            }
            return ShapeOperand(id, listOf(points))
        }
        val outcome = ShapeBuilderEngine.combine(
            listOf(polygon("a", 0f), polygon("b", 0.25f)),
            ShapeBooleanOperation.UNION,
            ShapeBuilderOptions(maxSegments = 16),
        )
        val failure = assertIs<ShapeBuilderOutcome.Failure>(outcome)
        val complexity = assertIs<ShapeBuilderError.TooComplex>(failure.error)
        assertEquals(18, complexity.segmentCount)
        assertEquals(16, complexity.limit)
    }

    @Test
    fun closedCubicPathFlattensToOneFinitePolygon() {
        val path = VectorPath(
            listOf(
                VectorPathCommand.MoveTo(Vec2(0f, 0f)),
                VectorPathCommand.CubicTo(
                    Vec2(0f, 4f), Vec2(4f, 4f), Vec2(4f, 0f),
                ),
                VectorPathCommand.LineTo(Vec2(0f, 0f)),
                VectorPathCommand.Close,
            ),
        )
        val contours = ShapeBuilderEngine.flattenPath(path, tolerance = 0.1f)
        assertEquals(1, contours.size)
        assertTrue(contours.single().size >= 3)
        assertTrue(contours.flatten().all { it.x.isFinite() && it.y.isFinite() })
    }

    @Test
    fun openPathDoesNotBecomeFilledOperand() {
        val path = VectorPath(
            listOf(
                VectorPathCommand.MoveTo(Vec2(0f, 0f)),
                VectorPathCommand.LineTo(Vec2(2f, 0f)),
                VectorPathCommand.LineTo(Vec2(2f, 2f)),
            ),
        )
        assertTrue(ShapeBuilderEngine.flattenPath(path).isEmpty())
    }

    @Test
    fun optionsRejectInvalidToleranceAndSegmentLimits() {
        kotlin.test.assertFailsWith<IllegalArgumentException> { ShapeBuilderOptions(flattenTolerance = 0f) }
        kotlin.test.assertFailsWith<IllegalArgumentException> { ShapeBuilderOptions(intersectionEpsilon = Float.NaN) }
        kotlin.test.assertFailsWith<IllegalArgumentException> { ShapeBuilderOptions(maxSegments = 15) }
    }
}
