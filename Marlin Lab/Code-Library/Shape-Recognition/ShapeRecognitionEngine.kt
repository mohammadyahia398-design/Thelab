package com.marlin.codelibrary.shaperecognition

import com.marlin.codelibrary.geometry.Vec2
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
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
    /** Principal-axis orientation in radians, normalized to [-PI/2, PI/2). */
    val rotationRadians: Float = 0f,
)

private data class OrientedFrame(
    val center: Vec2,
    val angle: Float,
    val cos: Float,
    val sin: Float,
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float,
) {
    fun toLocal(point: Vec2): Vec2 {
        val dx = point.x - center.x
        val dy = point.y - center.y
        return Vec2(dx * cos + dy * sin, -dx * sin + dy * cos)
    }

    fun toWorld(point: Vec2): Vec2 = Vec2(
        center.x + point.x * cos - point.y * sin,
        center.y + point.x * sin + point.y * cos,
    )
}

object ShapeRecognitionEngine {
    fun recognize(samples: List<Vec2>, options: ShapeRecognitionOptions = ShapeRecognitionOptions()): RecognizedShape? {
        if (samples.size < options.minimumSamples) return null
        val bounds = bounds(samples) ?: return null
        val diagonal = sqrt(bounds.width * bounds.width + bounds.height * bounds.height)
        if (!diagonal.isFinite() || diagonal <= 1e-5f) return null

        val closed = samples.first().distanceTo(samples.last()) <= diagonal * options.closureRatio
        val points = if (closed) samples.dropLast(1) else samples
        if (points.size < 3) return null

        if (!closed) {
            val error = points.maxOf { distanceToSegment(it, points.first(), points.last()) } / diagonal
            val confidence = (1f - error / options.lineErrorRatio).coerceIn(0f, 1f)
            return RecognizedShape(
                if (error <= options.lineErrorRatio) RecognizedShapeType.LINE else RecognizedShapeType.UNKNOWN,
                confidence, listOf(points.first(), points.last()), false, bounds,
            )
        }

        val frame = principalFrame(points) ?: return null
        val local = points.map(frame::toLocal)
        val width = frame.maxX - frame.minX
        val height = frame.maxY - frame.minY
        val scale = max(width, height).coerceAtLeast(1e-5f)
        if (width <= 1e-5f || height <= 1e-5f) return null

        val ellipseError = local.map { point ->
            val nx = (point.x - (frame.minX + frame.maxX) * 0.5f) / (width * 0.5f)
            val ny = (point.y - (frame.minY + frame.maxY) * 0.5f) / (height * 0.5f)
            abs(sqrt(nx * nx + ny * ny) - 1f)
        }.average().toFloat()

        val cornersLocal = listOf(
            Vec2(frame.minX, frame.minY), Vec2(frame.maxX, frame.minY),
            Vec2(frame.maxX, frame.maxY), Vec2(frame.minX, frame.maxY),
        )
        val rectangleError = local.map { point ->
            minOf(
                distanceToSegment(point, cornersLocal[0], cornersLocal[1]),
                distanceToSegment(point, cornersLocal[1], cornersLocal[2]),
                distanceToSegment(point, cornersLocal[2], cornersLocal[3]),
                distanceToSegment(point, cornersLocal[3], cornersLocal[0]),
            )
        }.average().toFloat() / scale

        if (ellipseError <= options.ellipseErrorRatio && ellipseError <= rectangleError * 1.15f) {
            val center = Vec2((frame.minX + frame.maxX) * 0.5f, (frame.minY + frame.maxY) * 0.5f)
            val ellipse = (0..96).map { index ->
                val angle = 2.0 * PI * index / 96.0
                frame.toWorld(Vec2(
                    center.x + width * 0.5f * cos(angle).toFloat(),
                    center.y + height * 0.5f * sin(angle).toFloat(),
                ))
            }
            return RecognizedShape(
                RecognizedShapeType.ELLIPSE,
                (1f - ellipseError / options.ellipseErrorRatio).coerceIn(0f, 1f),
                ellipse, true, bounds, frame.angle,
            )
        }

        if (rectangleError <= options.rectangleErrorRatio) {
            return RecognizedShape(
                RecognizedShapeType.RECTANGLE,
                (1f - rectangleError / options.rectangleErrorRatio).coerceIn(0f, 1f),
                cornersLocal.map(frame::toWorld) + frame.toWorld(cornersLocal.first()),
                true, bounds, frame.angle,
            )
        }

        val simplified = simplify(local, sqrt(width * width + height * height) * options.simplifyRatio)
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
        val worldPoints = simplified.map(frame::toWorld)
        return RecognizedShape(
            type, confidence,
            if (worldPoints.isNotEmpty()) worldPoints + worldPoints.first() else worldPoints,
            true, bounds, frame.angle,
        )
    }

    private fun principalFrame(points: List<Vec2>): OrientedFrame? {
        val cx = points.map { it.x.toDouble() }.average()
        val cy = points.map { it.y.toDouble() }.average()
        var xx = 0.0; var yy = 0.0; var xy = 0.0
        points.forEach {
            val dx = it.x - cx
            val dy = it.y - cy
            xx += dx * dx; yy += dy * dy; xy += dx * dy
        }
        val angle = (0.5 * atan2(2.0 * xy, xx - yy)).toFloat()
        val c = cos(angle); val s = sin(angle)
        val center = Vec2(cx.toFloat(), cy.toFloat())
        val projected = points.map {
            val dx = it.x - center.x
            val dy = it.y - center.y
            Vec2(dx * c + dy * s, -dx * s + dy * c)
        }
        return OrientedFrame(
            center, angle, c, s,
            projected.minOf { it.x }, projected.maxOf { it.x },
            projected.minOf { it.y }, projected.maxOf { it.y },
        )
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
