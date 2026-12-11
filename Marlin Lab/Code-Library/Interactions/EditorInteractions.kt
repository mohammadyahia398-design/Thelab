package com.marlin.codelibrary.interactions

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset

data class PointerSample(
    val position: Offset,
    val previousPosition: Offset,
    val pressure: Float,
    val type: PointerType,
)

data class EditorInteractionCallbacks(
    val onTap: (Offset) -> Unit = {},
    val onDragStart: (Offset) -> Unit = {},
    val onDrag: (PointerSample, Offset) -> Unit = { _, _ -> },
    val onDragEnd: () -> Unit = {},
    val onDragCancel: () -> Unit = {},
)

/**
 * Adds tap and single-pointer drag callbacks to a surface.
 * Pan/zoom gestures are owned by CanvasViewport; this modifier is for tool-level
 * interactions such as drawing, moving a node, or starting a marquee selection.
 */
fun Modifier.editorInteractions(
    callbacks: EditorInteractionCallbacks,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    return pointerInput(callbacks, enabled) {
        detectTapGestures(onTap = callbacks.onTap)
    }.pointerInput(callbacks, enabled) {
        detectDragGestures(
            onDragStart = callbacks.onDragStart,
            onDragEnd = callbacks.onDragEnd,
            onDragCancel = callbacks.onDragCancel,
            onDrag = { change, dragAmount ->
                callbacks.onDrag(
                    PointerSample(
                        position = change.position,
                        previousPosition = change.previousPosition,
                        pressure = change.pressure.coerceIn(0f, 1f),
                        type = change.type,
                    ),
                    dragAmount,
                )
                change.consume()
            },
        )
    }
}
