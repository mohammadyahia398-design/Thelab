package com.marlin.codelibrary.geometry

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/** Document-space point. Coordinates are floats in the document's chosen unit. */
data class Vec2(val x: Float, val y: Float) {
    init { require(x.isFinite() && y.isFinite()) }

    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(factor: Float): Vec2 {
        require(factor.isFinite())
        return Vec2(x * factor, y * factor)
    }
    operator fun div(divisor: Float): Vec2 {
        require(divisor.isFinite() && divisor != 0f)
        return Vec2(x / divisor, y / divisor)
    }
    fun dot(other: Vec2): Float = x * other.x + y * other.y
    fun cross(other: Vec2): Float = x * other.y - y * other.x
    fun length(): Float = hypot(x, y)
    fun distanceTo(other: Vec2): Float = (this - other).length()
    fun normalized(): Vec2 = length().let { if (it <= 1e-7f) Zero else this / it }

    companion object { val Zero = Vec2(0f, 0f) }
}

/** Axis-aligned rectangle with normalized edges. */
data class Rect2(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    init {
        require(listOf(left, top, right, bottom).all(Float::isFinite))
        require(right >= left && bottom >= top)
    }

    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val center: Vec2 get() = Vec2((left + right) / 2f, (top + bottom) / 2f)
    val isEmpty: Boolean get() = width <= 0f || height <= 0f

    fun contains(point: Vec2): Boolean =
        point.x >= left && point.x <= right && point.y >= top && point.y <= bottom

    fun intersects(other: Rect2): Boolean =
        left <= other.right && right >= other.left && top <= other.bottom && bottom >= other.top

    fun inflate(amount: Float): Rect2 {
        require(amount.isFinite() && amount >= 0f)
        return Rect2(left - amount, top - amount, right + amount, bottom + amount)
    }

    fun union(other: Rect2) = Rect2(
        min(left, other.left), min(top, other.top),
        max(right, other.right), max(bottom, other.bottom),
    )

    companion object {
        fun fromPoints(points: Iterable<Vec2>): Rect2? {
            val iterator = points.iterator()
            if (!iterator.hasNext()) return null
            val first = iterator.next()
            var l = first.x; var r = first.x; var t = first.y; var b = first.y
            while (iterator.hasNext()) {
                val p = iterator.next()
                l = min(l, p.x); r = max(r, p.x)
                t = min(t, p.y); b = max(b, p.y)
            }
            return Rect2(l, t, r, b)
        }

        fun fromCorners(a: Vec2, b: Vec2) = Rect2(
            min(a.x, b.x), min(a.y, b.y), max(a.x, b.x), max(a.y, b.y),
        )
    }
}

data class CubicBezier(val p0: Vec2, val p1: Vec2, val p2: Vec2, val p3: Vec2) {
    fun pointAt(t: Float): Vec2 {
        val u = 1f - t.coerceIn(0f, 1f)
        val v = 1f - u
        return p0 * (u * u * u) +
            p1 * (3f * u * u * v) +
            p2 * (3f * u * v * v) +
            p3 * (v * v * v)
    }

    fun tangentAt(t: Float): Vec2 {
        val v = t.coerceIn(0f, 1f)
        val u = 1f - v
        return (p1 - p0) * (3f * u * u) +
            (p2 - p1) * (6f * u * v) +
            (p3 - p2) * (3f * v * v)
    }

    /** Control-point bounds are conservative and never clip the curve. */
    fun conservativeBounds(): Rect2 = Rect2(
        min(min(p0.x, p1.x), min(p2.x, p3.x)),
        min(min(p0.y, p1.y), min(p2.y, p3.y)),
        max(max(p0.x, p1.x), max(p2.x, p3.x)),
        max(max(p0.y, p1.y), max(p2.y, p3.y)),
    )

    fun approximateLength(steps: Int = 24): Float {
        require(steps >= 2)
        var total = 0f
        var previous = p0
        for (i in 1..steps) {
            val next = pointAt(i.toFloat() / steps)
            total += previous.distanceTo(next)
            previous = next
        }
        return total
    }
}

fun distanceToSegment(point: Vec2, start: Vec2, end: Vec2): Float {
    val delta = end - start
    val lengthSquared = delta.dot(delta)
    if (lengthSquared <= 1e-12f) return point.distanceTo(start)
    val t = ((point - start).dot(delta) / lengthSquared).coerceIn(0f, 1f)
    return point.distanceTo(start + delta * t)
}

fun distanceToPolyline(point: Vec2, points: List<Vec2>): Float {
    if (points.isEmpty()) return Float.POSITIVE_INFINITY
    if (points.size == 1) return point.distanceTo(points.first())
    var result = Float.POSITIVE_INFINITY
    for (index in 0 until points.lastIndex) {
        result = min(result, distanceToSegment(point, points[index], points[index + 1]))
    }
    return result
}

/** Path commands are stored in document coordinates and are renderer-neutral. */
sealed interface VectorPathCommand {
    data class MoveTo(val point: Vec2) : VectorPathCommand
    data class LineTo(val point: Vec2) : VectorPathCommand
    data class QuadraticTo(val control: Vec2, val end: Vec2) : VectorPathCommand
    data class CubicTo(val control1: Vec2, val control2: Vec2, val end: Vec2) : VectorPathCommand
    data object Close : VectorPathCommand
}

data class VectorPath(val commands: List<VectorPathCommand>) {
    init {
        require(commands.isNotEmpty())
        require(commands.first() is VectorPathCommand.MoveTo) {
            "A vector path must begin with MoveTo."
        }
    }
}
