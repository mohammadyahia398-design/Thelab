package com.marlin.codelibrary.canvas

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.geometry.Offset
import com.marlin.codelibrary.architecture.ViewportSnapshot
import kotlin.math.max
import kotlin.math.min

@Composable
fun CanvasViewport(
    modifier: Modifier = Modifier,
    initialViewport: ViewportSnapshot = ViewportSnapshot(),
    minScale: Float = 0.15f,
    maxScale: Float = 8f,
    background: Color = Color(0xFF0D0F13),
    onViewportChanged: (ViewportSnapshot) -> Unit = {},
    content: @Composable () -> Unit,
) {
    require(minScale > 0f && maxScale >= minScale)
    var viewport by remember { mutableStateOf(initialViewport) }

    Box(
        modifier = modifier.fillMaxSize().clipToBounds().background(background)
            .pointerInput(minScale, maxScale) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val oldScale = viewport.scale
                    val newScale = (oldScale * zoom).coerceIn(minScale, maxScale)
                    val scaleFactor = newScale / oldScale
                    val nextX = centroid.x - (centroid.x - viewport.offsetX) * scaleFactor + pan.x
                    val nextY = centroid.y - (centroid.y - viewport.offsetY) * scaleFactor + pan.y
                    viewport = ViewportSnapshot(newScale, nextX, nextY)
                    onViewportChanged(viewport)
                }
            }
    ) {
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                translationX = viewport.offsetX
                translationY = viewport.offsetY
                scaleX = viewport.scale
                scaleY = viewport.scale
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
            }
        ) {
            content()
        }
    }
}
