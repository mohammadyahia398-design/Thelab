package com.marlin.codelibrary.regression

import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.shapebuilder.ShapeBooleanOperation
import com.marlin.codelibrary.shapebuilder.ShapeBuilderEngine
import com.marlin.codelibrary.shapebuilder.ShapeBuilderOutcome
import com.marlin.codelibrary.shapebuilder.ShapeOperand
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ShapeBuilderRegressionTest {
    private fun square(id: String, left: Float, top: Float, right: Float, bottom: Float, reverse: Boolean = false): ShapeOperand {
        val points = listOf(
            Vec2(left, top), Vec2(right, top),
            Vec2(right, bottom), Vec2(left, bottom),
        )
        return ShapeOperand(id, listOf(if (reverse) points.reversed() else points))
    }

    @Test
    fun unionOutputIsDeterministicAcrossRepeatedRuns() {
        val inputs = listOf(
            square("a", 0f, 0f, 12f, 10f),
            square("b", 7f, 3f, 18f, 14f),
        )
        val first = assertIs<ShapeBuilderOutcome.Success>(
            ShapeBuilderEngine.combine(inputs, ShapeBooleanOperation.UNION),
        ).result
        repeat(5) {
            val next = assertIs<ShapeBuilderOutcome.Success>(
                ShapeBuilderEngine.combine(inputs, ShapeBooleanOperation.UNION),
            ).result
            assertEquals(first.contours, next.contours)
        }
    }

    @Test
    fun reversingContourWindingDoesNotChangeSingleContourCoverageArea() {
        val forward = square("forward", 0f, 0f, 10f, 8f)
        val reversed = square("reverse", 0f, 0f, 10f, 8f, reverse = true)
        val forwardResult = assertIs<ShapeBuilderOutcome.Success>(
            ShapeBuilderEngine.combine(listOf(forward, square("overlap-a", 4f, 2f, 14f, 10f)), ShapeBooleanOperation.UNION),
        ).result
        val reverseResult = assertIs<ShapeBuilderOutcome.Success>(
            ShapeBuilderEngine.combine(listOf(reversed, square("overlap-b", 4f, 2f, 14f, 10f)), ShapeBooleanOperation.UNION),
        ).result

        fun area(contours: List<List<Vec2>>) = contours.sumOf { contour ->
            contour.indices.sumOf { index ->
                val a = contour[index]
                val b = contour[(index + 1) % contour.size]
                (a.x * b.y - b.x * a.y).toDouble()
            }.let { kotlin.math.abs(it) / 2.0 }
        }
        assertEquals(area(forwardResult.contours), area(reverseResult.contours), 1e-3)
    }

    @Test
    fun booleanResultContainsOnlyFiniteVerticesAndDoesNotMutateInputs() {
        val first = square("first", -3f, -2f, 9f, 11f)
        val second = square("second", 2f, 1f, 13f, 15f)
        val snapshot = listOf(first, second).map { it.contours.map { contour -> contour.toList() } }

        val result = assertIs<ShapeBuilderOutcome.Success>(
            ShapeBuilderEngine.combine(listOf(first, second), ShapeBooleanOperation.EXCLUDE),
        ).result

        assertTrue(result.contours.flatten().all { it.x.isFinite() && it.y.isFinite() })
        assertEquals(snapshot, listOf(first, second).map { it.contours.map { contour -> contour.toList() } })
    }
}
