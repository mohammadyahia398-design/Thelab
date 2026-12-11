package com.marlin.codelibrary.stress

import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.shapebuilder.ShapeBooleanOperation
import com.marlin.codelibrary.shapebuilder.ShapeBuilderEngine
import com.marlin.codelibrary.shapebuilder.ShapeBuilderOptions
import com.marlin.codelibrary.shapebuilder.ShapeBuilderOutcome
import com.marlin.codelibrary.shapebuilder.ShapeOperand
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DeterministicShapeFuzzTest {
    private fun generatedOperands(seed: Int, count: Int): List<ShapeOperand> {
        val random = Random(seed)
        return List(count) { index ->
            val left = random.nextFloat() * 80f - 40f
            val top = random.nextFloat() * 80f - 40f
            val width = 2f + random.nextFloat() * 18f
            val height = 2f + random.nextFloat() * 18f
            ShapeOperand(
                id = "seed-$seed-$index",
                contours = listOf(
                    listOf(
                        Vec2(left, top),
                        Vec2(left + width, top),
                        Vec2(left + width, top + height),
                        Vec2(left, top + height),
                    ),
                ),
            )
        }
    }

    @Test
    fun boundedSeededBooleanCasesAlwaysReturnFiniteCoordinates() {
        val seeds = listOf(7, 41, 2026, 65_537, 991_827)
        for (seed in seeds) {
            val operands = generatedOperands(seed, count = 4)
            val outcome = ShapeBuilderEngine.combine(
                operands,
                ShapeBooleanOperation.UNION,
                ShapeBuilderOptions(maxSegments = 128),
            )
            val result = assertIs<ShapeBuilderOutcome.Success>(outcome).result
            assertTrue(result.vertexCount <= 128 * 4)
            assertTrue(result.contours.all { contour ->
                contour.size >= 3 && contour.all { it.x.isFinite() && it.y.isFinite() }
            }, "Non-finite or undersized contour for seed=$seed")
        }
    }

    @Test
    fun identicalSeedProducesIdenticalInputAndOutput() {
        val firstInputs = generatedOperands(seed = 314_159, count = 5)
        val secondInputs = generatedOperands(seed = 314_159, count = 5)
        assertEquals(firstInputs, secondInputs)

        val first = assertIs<ShapeBuilderOutcome.Success>(
            ShapeBuilderEngine.combine(firstInputs, ShapeBooleanOperation.EXCLUDE),
        ).result
        val second = assertIs<ShapeBuilderOutcome.Success>(
            ShapeBuilderEngine.combine(secondInputs, ShapeBooleanOperation.EXCLUDE),
        ).result
        assertEquals(first.contours, second.contours)
    }
}
