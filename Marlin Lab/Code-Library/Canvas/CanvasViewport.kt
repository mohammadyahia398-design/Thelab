package com.marlin.codelibrary.canvas

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.marlin.codelibrary.architecture.ViewportSnapshot

@Stable
class CanvasViewportState(
    initial: ViewportSnapshot = ViewportSnapshot(),
    private val minimumScale: Float = 0.08f,
    private val maximumScale: Float = 32f,
) {
    var snapshot by mutableStateOf(initial)
        private set

    init {
        require(minimumScale.isFinite() && minimumScale > 0f)
        require(maximumScale.isFinite() && maximumScale >= minimumScale)
        require(initial.scale in minimumScale..maximumScale)
    }

    fun documentToScreen(point: Offset): Offset =
        point * snapshot.scale + snapshot.offset

    fun screenToDocument(point: Offset): Offset =
        (point - snapshot.offset) / snapshot.scale

    fun panBy(screenDelta: Offset) {
        snapshot = snapshot.copy(offset = snapshot.offset + screenDelta)
    }

    /** Zoom around a screen-space focal point without moving the document point beneath it. */
    fun zoomBy(factor: Float, focalPoint: Offset) {
        if (!factor.isFinite() || factor <= 0f) return
        val oldScale = snapshot.scale
        val newScale = (oldScale * factor).coerceIn(minimumScale, maximumScale)
        if (newScale == oldScale) return
        val actualFactor = newScale / oldScale
        val nextOffset = focalPoint - (focalPoint - snapshot.offset) * actualFactor
        snapshot = ViewportSnapshot(offset = nextOffset, scale = newScale)
    }

    fun reset() {
        snapshot = ViewportSnapshot(scale = 1f.coerceIn(minimumScale, maximumScale))
    }
}

@Composable
fun rememberCanvasViewportState(
    initial: ViewportSnapshot = ViewportSnapshot(),
    minimumScale: Float = 0.08f,
    maximumScale: Float = 32f,
): CanvasViewportState = remember(minimumScale, maximumScale) {
    CanvasViewportState(initial, minimumScale, maximumScale)
}

/**
 * Displays document-space content inside a clipped, pannable and zoomable viewport.
 * The host owns document rendering, selection hit-testing, persistence and history.
 */
@Composable
fun CanvasViewport(
    state: CanvasViewportState,
    modifier: Modifier = Modifier,
    background: Color = Color(0xFF0D0F13),
    onViewportChanged: (ViewportSnapshot) -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    val currentOnViewportChanged = rememberUpdatedState(onViewportChanged)
    Box(
        modifier = modifier.fillMaxSize()
            .clipToBounds()
            .background(background)
            .pointerInput(state) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    state.zoomBy(zoom, centroid)
                    state.panBy(pan)
                    currentOnViewportChanged.value(state.snapshot)
                }
            }
    ) {
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                translationX = state.snapshot.offset.x
                translationY = state.snapshot.offset.y
                scaleX = state.snapshot.scale
                scaleY = state.snapshot.scale
                transformOrigin = TransformOrigin(0f, 0f)
            },
            content = content,
        )
    }
}
