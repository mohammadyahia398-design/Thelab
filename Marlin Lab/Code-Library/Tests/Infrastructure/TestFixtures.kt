package com.marlin.codelibrary.testinfra

import androidx.compose.ui.graphics.Color
import com.marlin.codelibrary.document.DocumentCanvas
import com.marlin.codelibrary.document.MarlinDocument
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.rendering.VectorGeometry
import com.marlin.codelibrary.rendering.VectorObject
import com.marlin.codelibrary.rendering.VectorScene

/** Shared deterministic fixtures; no Android Context, files or global mutable state. */
object TestFixtures {
    fun document(
        id: String = "test-document",
        title: String = "Test document",
        width: Float = 256f,
        height: Float = 256f,
        objects: List<VectorObject> = emptyList(),
        timestamp: Long = 1_000L,
    ) = MarlinDocument(
        id = id,
        title = title,
        canvas = DocumentCanvas(width, height),
        scene = VectorScene(objects),
        createdAtEpochMillis = timestamp,
    )

    fun rectangle(
        id: String = "rectangle",
        bounds: Rect2 = Rect2(0f, 0f, 32f, 24f),
        color: Color = Color(0.15f, 0.35f, 0.75f),
    ) = VectorObject(
        id = id,
        geometry = VectorGeometry.Rectangle(bounds),
        fill = color,
    )

    fun squareOperandPoints(left: Float = 0f, top: Float = 0f, size: Float = 10f) =
        listOf(
            com.marlin.codelibrary.geometry.Vec2(left, top),
            com.marlin.codelibrary.geometry.Vec2(left + size, top),
            com.marlin.codelibrary.geometry.Vec2(left + size, top + size),
            com.marlin.codelibrary.geometry.Vec2(left, top + size),
        )
}
