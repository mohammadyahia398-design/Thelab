package com.marlin.codelibrary.rendering

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.geometry.VectorPath
import com.marlin.codelibrary.geometry.VectorPathCommand

data class VectorScene(val objects: List<VectorObject> = emptyList())

data class VectorObject(
    val id: String,
    val geometry: VectorGeometry,
    val fill: Color? = null,
    val stroke: VectorStroke? = null,
    val opacity: Float = 1f,
    val isVisible: Boolean = true,
) {
    init {
        require(id.isNotBlank())
        require(opacity.isFinite() && opacity in 0f..1f)
    }
}

sealed interface VectorGeometry {
    data class Rectangle(val bounds: Rect2, val cornerRadius: Float = 0f) : VectorGeometry {
        init { require(cornerRadius.isFinite() && cornerRadius >= 0f) }
    }
    data class Ellipse(val bounds: Rect2) : VectorGeometry
    data class Line(val start: Vec2, val end: Vec2) : VectorGeometry
    data class Polygon(val points: List<Vec2>, val closed: Boolean = true) : VectorGeometry {
        init { require(points.size >= if (closed) 3 else 2) }
    }
    data class PathData(val path: VectorPath) : VectorGeometry
}

data class VectorStroke(
    val color: Color,
    val width: Float,
    val cap: StrokeCap = StrokeCap.Round,
    val join: StrokeJoin = StrokeJoin.Round,
) {
    init { require(width.isFinite() && width > 0f) }
}

/** Draws a scene in document coordinates. Camera transforms belong to CanvasViewport. */
fun DrawScope.drawVectorScene(scene: VectorScene) {
    scene.objects.asSequence().filter { it.isVisible }.forEach { drawVectorObject(it) }
}

private fun DrawScope.drawVectorObject(item: VectorObject) {
    val alphaFill = item.fill?.let { it.copy(alpha = it.alpha * item.opacity) }
    val alphaStroke = item.stroke?.let { it.copy(color = it.color.copy(alpha = it.color.alpha * item.opacity)) }

    when (val shape = item.geometry) {
        is VectorGeometry.Rectangle -> {
            val topLeft = Offset(shape.bounds.left, shape.bounds.top)
            val size = Size(shape.bounds.width, shape.bounds.height)
            if (alphaFill != null) {
                if (shape.cornerRadius > 0f) {
                    drawRoundRect(alphaFill, topLeft, size, androidx.compose.ui.geometry.CornerRadius(shape.cornerRadius))
                } else drawRect(alphaFill, topLeft, size)
            }
            alphaStroke?.let {
                drawRoundRect(
                    it.color, topLeft, size,
                    androidx.compose.ui.geometry.CornerRadius(shape.cornerRadius),
                    style = Stroke(it.width, cap = it.cap, join = it.join),
                )
            }
        }
        is VectorGeometry.Ellipse -> {
            val topLeft = Offset(shape.bounds.left, shape.bounds.top)
            val size = Size(shape.bounds.width, shape.bounds.height)
            if (alphaFill != null) drawOval(alphaFill, topLeft, size)
            alphaStroke?.let { drawOval(it.color, topLeft, size, style = Stroke(it.width, cap = it.cap, join = it.join)) }
        }
        is VectorGeometry.Line -> {
            val line = alphaStroke ?: alphaFill?.let { VectorStroke(it, 1f) } ?: return
            drawLine(line.color, shape.start.toOffset(), shape.end.toOffset(), line.width, line.cap)
        }
        is VectorGeometry.Polygon -> {
            val path = Path().apply {
                moveTo(shape.points.first().x, shape.points.first().y)
                shape.points.drop(1).forEach { lineTo(it.x, it.y) }
                if (shape.closed) close()
            }
            if (alphaFill != null && shape.closed) drawPath(path, alphaFill)
            alphaStroke?.let { drawPath(path, it.color, style = Stroke(it.width, cap = it.cap, join = it.join)) }
        }
        is VectorGeometry.PathData -> {
            val path = shape.path.toComposePath()
            if (alphaFill != null) drawPath(path, alphaFill)
            alphaStroke?.let { drawPath(path, it.color, style = Stroke(it.width, cap = it.cap, join = it.join)) }
        }
    }
}

private fun Vec2.toOffset() = Offset(x, y)

private fun VectorPath.toComposePath(): Path = Path().apply {
    commands.forEach { command ->
        when (command) {
            is VectorPathCommand.MoveTo -> moveTo(command.point.x, command.point.y)
            is VectorPathCommand.LineTo -> lineTo(command.point.x, command.point.y)
            is VectorPathCommand.QuadraticTo -> quadraticTo(
                command.control.x, command.control.y, command.end.x, command.end.y,
            )
            is VectorPathCommand.CubicTo -> cubicTo(
                command.control1.x, command.control1.y,
                command.control2.x, command.control2.y,
                command.end.x, command.end.y,
            )
            VectorPathCommand.Close -> close()
        }
    }
}

@Composable
fun VectorSceneCanvas(
    scene: VectorScene,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) { drawVectorScene(scene) }
}
