package com.marlin.codelibrary.shaperecognition

import com.marlin.codelibrary.geometry.Vec2
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

enum class RecognizedShapeType { LINE, RECTANGLE, ELLIPSE, TRIANGLE, POLYGON, UNKNOWN }

data class ShapeRecognitionOptions(
    val closureRatio: Float = 0.08f,
    val lineErrorRatio: Float = 0.015f,
    val ellipseErrorRatio: Float = 0.12f,
    val rectangleErrorRatio: Float = 0.035f,
    val simplifyRatio: Float = 0.012f,
    val minimumSamples: Int = 8,
) {
    init {
        require(closureRatio > 0f && closureRatio.isFinite())
        require(lineErrorRatio > 0f && lineErrorRatio.isFinite())
        require(ellipseErrorRatio > 0f && ellipseErrorRatio.isFinite())
        require(rectangleErrorRatio > 0f && rectangleErrorRatio.isFinite())
        require(simplifyRatio > 0f && simplifyRatio.isFinite())
        require(minimumSamples >= 4)
    }
}
data class ShapeBounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
    val center get() = Vec2((left + right) * 0.5f, (top + bottom) * 0.5f)
}
data class RecognizedShape(
    val type: RecognizedShapeType,
    val confidence: Float,
    val points: List<Vec2>,
    val closed: Boolean,
    val bounds: ShapeBounds,
)

object ShapeRecognitionEngine {
    fun recognize(samples: List<Vec2>, options: ShapeRecognitionOptions = ShapeRecognitionOptions()): RecognizedShape? {
        if (samples.size < options.minimumSamples || samples.any { !it.x.isFinite() || !it.y.isFinite() }) return null
        val bounds = bounds(samples) ?: return null
        val diagonal = sqrt(bounds.width * bounds.width + bounds.height * bounds.height)
        if (diagonal <= 1e-5f) return null
        val closed = samples.first().distanceTo(samples.last()) <= diagonal * options.closureRatio
        val points = if (closed) samples.dropLast(1) else samples
        if (points.size < 3) return null
        if (!closed) {
            val error = points.maxOf { distanceToSegment(it, points.first(), points.last()) } / diagonal
            val confidence = (1f - error / options.lineErrorRatio).coerceIn(0f, 1f)
            return RecognizedShape(
                if (error <= options.lineErrorRatio) RecognizedShapeType.LINE else RecognizedShapeType.UNKNOWN,
                confidence,
                listOf(points.first(), points.last()),
                false,
                bounds,
            )
        }

        val ellipseError = points.map { point ->
            val rx = bounds.width * 0.5f
            val ry = bounds.height * 0.5f
            if (rx <= 1e-5f || ry <= 1e-5f) Float.POSITIVE_INFINITY else {
                val nx = (point.x - bounds.center.x) / rx
                val ny = (point.y - bounds.center.y) / ry
                abs(sqrt(nx * nx + ny * ny) - 1f)
            }
        }.average().toFloat()
        if (ellipseError <= options.ellipseErrorRatio) {
            return RecognizedShape(
                RecognizedShapeType.ELLIPSE,
                (1f - ellipseError / options.ellipseErrorRatio).coerceIn(0f, 1f),
                ellipse(bounds, 64),
                true,
                bounds,
            )
        }

        val corners = listOf(
            Vec2(bounds.left, bounds.top), Vec2(bounds.right, bounds.top),
            Vec2(bounds.right, bounds.bottom), Vec2(bounds.left, bounds.bottom),
        )
        val scale = max(bounds.width, bounds.height).coerceAtLeast(1e-5f)
        val rectangleError = points.map { point ->
            minOf(
                distanceToSegment(point, corners[0], corners[1]),
                distanceToSegment(point, corners[1], corners[2]),
                distanceToSegment(point, corners[2], corners[3]),
                distanceToSegment(point, corners[3], corners[0]),
            )
        }.average().toFloat() / scale
        if (rectangleError <= options.rectangleErrorRatio) {
            return RecognizedShape(
                RecognizedShapeType.RECTANGLE,
                (1f - rectangleError / options.rectangleErrorRatio).coerceIn(0f, 1f),
                corners + corners.first(),
                true,
                bounds,
            )
        }

        val simplified = simplify(points, diagonal * options.simplifyRatio)
        val type = when (simplified.size) {
            3 -> RecognizedShapeType.TRIANGLE
            in 4..12 -> RecognizedShapeType.POLYGON
            else -> RecognizedShapeType.UNKNOWN
        }
        val confidence = when (type) {
            RecognizedShapeType.TRIANGLE -> 0.78f
            RecognizedShapeType.POLYGON -> 0.60f
            else -> 0.25f
        }
        val closedPoints = if (simplified.isNotEmpty()) simplified + simplified.first() else simplified
        return RecognizedShape(type, confidence, closedPoints, true, bounds)
    }

    private fun simplify(points: List<Vec2>, tolerance: Float): List<Vec2> {
        if (points.size <= 3) return points
        val keep = BooleanArray(points.size)
        keep[0] = true
        keep[points.lastIndex] = true
        fun reduce(first: Int, last: Int) {
            var greatest = tolerance
            var candidate = -1
            for (i in first + 1 until last) {
                val distance = distanceToSegment(points[i], points[first], points[last])
                if (distance > greatest) { greatest = distance; candidate = i }
            }
            if (candidate >= 0) {
                keep[candidate] = true
                reduce(first, candidate)
                reduce(candidate, last)
            }
        }
        reduce(0, points.lastIndex)
        return points.filterIndexed { index, _ -> keep[index] }
    }

    private fun ellipse(bounds: ShapeBounds, count: Int): List<Vec2> {
        val center = bounds.center
        return (0..count).map { index ->
            val angle = 2.0 * PI * index / count
            Vec2(
                center.x + bounds.width * 0.5f * cos(angle).toFloat(),
                center.y + bounds.height * 0.5f * sin(angle).toFloat(),
            )
        }
    }

    private fun bounds(points: List<Vec2>): ShapeBounds? = if (points.isEmpty()) null else ShapeBounds(
        points.minOf { it.x }, points.minOf { it.y }, points.maxOf { it.x }, points.maxOf { it.y },
    )

    private fun distanceToSegment(point: Vec2, start: Vec2, end: Vec2): Float {
        val delta = end - start
        val squared = delta.dot(delta)
        if (squared <= 1e-12f) return point.distanceTo(start)
        val t = ((point - start).dot(delta) / squared).coerceIn(0f, 1f)
        return point.distanceTo(start + delta * t)
    }
}
