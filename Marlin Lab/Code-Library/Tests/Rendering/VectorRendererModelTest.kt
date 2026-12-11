package com.marlin.codelibrary.rendering

import androidx.compose.ui.graphics.Color
import com.marlin.codelibrary.geometry.Rect2
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VectorRendererModelTest {
    private fun rectangle(id: String, visible: Boolean = true, opacity: Float = 1f) = VectorObject(
        id = id,
        geometry = VectorGeometry.Rectangle(Rect2(0f, 0f, 10f, 10f)),
        fill = Color.Blue,
        opacity = opacity,
        isVisible = visible,
    )

    @Test fun scenePreservesInputObjectOrder() {
        val scene = VectorScene(listOf(rectangle("back"), rectangle("front")))
        assertEquals(listOf("back", "front"), scene.objects.map { it.id })
    }

    @Test fun objectRejectsBlankIdsAndInvalidOpacity() {
        kotlin.test.assertFailsWith<IllegalArgumentException> { rectangle(" ") }
        kotlin.test.assertFailsWith<IllegalArgumentException> { rectangle("bad", opacity = Float.NaN) }
        kotlin.test.assertFailsWith<IllegalArgumentException> { rectangle("bad", opacity = 1.1f) }
    }

    @Test fun polygonRequiresEnoughPointsForOpenAndClosedShapes() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            VectorGeometry.Polygon(listOf(com.marlin.codelibrary.geometry.Vec2(0f, 0f), com.marlin.codelibrary.geometry.Vec2(1f, 1f)))
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            VectorGeometry.Polygon(
                listOf(
                    com.marlin.codelibrary.geometry.Vec2(0f, 0f),
                    com.marlin.codelibrary.geometry.Vec2(1f, 1f),
                ),
                closed = false,
            )
        }
    }

    @Test fun invisibleObjectsRemainInModelForNonRenderingConsumers() {
        val scene = VectorScene(listOf(rectangle("shown"), rectangle("hidden", visible = false)))
        assertEquals(2, scene.objects.size)
        assertTrue(scene.objects.first().isVisible)
        assertFalse(scene.objects.last().isVisible)
    }

    @Test fun strokeRejectsNonPositiveOrNonFiniteWidth() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            VectorStroke(Color.Black, 0f)
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            VectorStroke(Color.Black, Float.POSITIVE_INFINITY)
        }
    }
}
