package com.marlin.codelibrary.pathengine

import com.marlin.codelibrary.geometry.CubicBezier
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.geometry.VectorPath
import com.marlin.codelibrary.geometry.VectorPathCommand
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class PathEngineOptions(
    val tolerance: Float = 0.25f,
    val maxDepth: Int = 16,
    val maxPoints: Int = 100_000,
) {
    init { require(tolerance.isFinite() && tolerance > 0f); require(maxDepth in 1..24); require(maxPoints >= 2) }
}

data class FlattenedContour(val points: List<Vec2>, val closed: Boolean)
data class ClosestPathPoint(val point: Vec2, val distance: Float, val commandIndex: Int, val t: Float)
data class CubicSplit(val left: CubicBezier, val right: CubicBezier, val point: Vec2)

object PathEngine {
    fun split(curve: CubicBezier, parameter: Float): CubicSplit {
        require(parameter.isFinite())
        val t = parameter.coerceIn(0f, 1f)
        val p01 = lerp(curve.p0, curve.p1, t)
        val p12 = lerp(curve.p1, curve.p2, t)
        val p23 = lerp(curve.p2, curve.p3, t)
        val p012 = lerp(p01, p12, t)
        val p123 = lerp(p12, p23, t)
        val middle = lerp(p012, p123, t)
        return CubicSplit(
            CubicBezier(curve.p0, p01, p012, middle),
            CubicBezier(middle, p123, p23, curve.p3),
            middle,
        )
    }

    fun flatten(path: VectorPath, options: PathEngineOptions = PathEngineOptions()): List<FlattenedContour> {
        val output = mutableListOf<FlattenedContour>()
        var points = mutableListOf<Vec2>()
        var current = Vec2.Zero
        var start = Vec2.Zero
        var pointCount = 0
        fun append(point: Vec2) {
            if (points.lastOrNull() != point) {
                points += point
                pointCount++
                require(pointCount <= options.maxPoints) { "Flattened path exceeded maxPoints." }
            }
        }
        fun finish(closed: Boolean) {
            if (points.size >= if (closed) 3 else 2) output += FlattenedContour(points.toList(), closed)
            points = mutableListOf()
        }
        path.commands.forEach { command ->
            when (command) {
                is VectorPathCommand.MoveTo -> { finish(false); current = command.point; start = current; append(current) }
                is VectorPathCommand.LineTo -> { current = command.point; append(current) }
                is VectorPathCommand.QuadraticTo -> {
                    flattenQuadratic(current, command.control, command.end, options, 0, ::append)
                    current = command.end
                }
                is VectorPathCommand.CubicTo -> {
                    flattenCubic(CubicBezier(current, command.control1, command.control2, command.end), options, 0, ::append)
                    current = command.end
                }
                VectorPathCommand.Close -> {
                    if (points.isNotEmpty() && points.last() != start) append(start)
                    finish(true)
                    current = start
                }
            }
        }
        finish(false)
        return output
    }

    fun bounds(path: VectorPath, options: PathEngineOptions = PathEngineOptions(tolerance = 0.1f)): Rect2? =
        Rect2.fromPoints(flatten(path, options).flatMap { it.points })

    fun approximateLength(path: VectorPath, options: PathEngineOptions = PathEngineOptions()): Float {
        var length = 0f
        flatten(path, options).forEach { contour ->
            for (i in 0 until contour.points.lastIndex) length += contour.points[i].distanceTo(contour.points[i + 1])
        }
        return length
    }

    fun closestPoint(
        path: VectorPath,
        query: Vec2,
        samplesPerCurve: Int = 32,
        iterations: Int = 18,
    ): ClosestPathPoint? {
        require(samplesPerCurve >= 4 && iterations >= 0)
        var current: Vec2? = null
        var subpathStart: Vec2? = null
        var best: ClosestPathPoint? = null
        fun consider(point: Vec2, commandIndex: Int, t: Float) {
            val distance = point.distanceTo(query)
            if (best == null || distance < best!!.distance) best = ClosestPathPoint(point, distance, commandIndex, t)
        }
        path.commands.forEachIndexed { index, command ->
            when (command) {
                is VectorPathCommand.MoveTo -> { current = command.point; subpathStart = command.point }
                is VectorPathCommand.LineTo -> {
                    val from = current ?: return@forEachIndexed
                    val delta = command.point - from
                    val squared = delta.dot(delta)
                    val t = if (squared <= 1e-12f) 0f else ((query - from).dot(delta) / squared).coerceIn(0f, 1f)
                    consider(from + delta * t, index, t)
                    current = command.point
                }
                is VectorPathCommand.QuadraticTo -> {
                    val from = current ?: return@forEachIndexed
                    val curve = CubicBezier(
                        from,
                        from + (command.control - from) * (2f / 3f),
                        command.end + (command.control - command.end) * (2f / 3f),
                        command.end,
                    )
                    closestOnCubic(curve, query, index, samplesPerCurve, iterations, ::consider)
                    current = command.end
                }
                is VectorPathCommand.CubicTo -> {
                    val from = current ?: return@forEachIndexed
                    closestOnCubic(CubicBezier(from, command.control1, command.control2, command.end), query, index, samplesPerCurve, iterations, ::consider)
                    current = command.end
                }
                VectorPathCommand.Close -> {
                    val from = current
                    val to = subpathStart
                    if (from != null && to != null) {
                        val delta = to - from
                        val squared = delta.dot(delta)
                        val t = if (squared <= 1e-12f) 0f else ((query - from).dot(delta) / squared).coerceIn(0f, 1f)
                        consider(from + delta * t, index, t)
                        current = to
                    }
                }
            }
        }
        return best
    }

    private fun flattenQuadratic(
        p0: Vec2, p1: Vec2, p2: Vec2, options: PathEngineOptions, depth: Int, append: (Vec2) -> Unit,
    ) {
        val curveMid = (p0 + p1 * 2f + p2) * 0.25f
        val chordMid = (p0 + p2) * 0.5f
        if (depth >= options.maxDepth || curveMid.distanceTo(chordMid) <= options.tolerance) {
            append(p2); return
        }
        val p01 = lerp(p0, p1, 0.5f)
        val p12 = lerp(p1, p2, 0.5f)
        val middle = lerp(p01, p12, 0.5f)
        flattenQuadratic(p0, p01, middle, options, depth + 1, append)
        flattenQuadratic(middle, p12, p2, options, depth + 1, append)
    }

    private fun flattenCubic(curve: CubicBezier, options: PathEngineOptions, depth: Int, append: (Vec2) -> Unit) {
        val flatness = max(distanceToLine(curve.p1, curve.p0, curve.p3), distanceToLine(curve.p2, curve.p0, curve.p3))
        if (depth >= options.maxDepth || flatness <= options.tolerance) { append(curve.p3); return }
        val halves = split(curve, 0.5f)
        flattenCubic(halves.left, options, depth + 1, append)
        flattenCubic(halves.right, options, depth + 1, append)
    }

    private fun closestOnCubic(
        curve: CubicBezier, query: Vec2, commandIndex: Int, samples: Int, iterations: Int,
        consider: (Vec2, Int, Float) -> Unit,
    ) {
        // Adaptive subdivision searches every plausible local minimum instead of trusting
        // a single sampled basin (which can miss loops and S-shaped curves).
        val scale = curve.conservativeBounds().let { max(it.width, it.height) }.coerceAtLeast(1f)
        val flatnessTolerance = max(1e-5f, scale / (samples.toFloat() * samples.toFloat() * 4f))
        var bestDistance = Float.POSITIVE_INFINITY

        fun distanceToBounds(point: Vec2, bounds: Rect2): Float {
            val dx = when {
                point.x < bounds.left -> bounds.left - point.x
                point.x > bounds.right -> point.x - bounds.right
                else -> 0f
            }
            val dy = when {
                point.y < bounds.top -> bounds.top - point.y
                point.y > bounds.bottom -> point.y - bounds.bottom
                else -> 0f
            }
            return sqrt(dx * dx + dy * dy)
        }

        fun secondDerivative(t: Float): Vec2 {
            val u = 1f - t
            return (curve.p2 - curve.p1 * 2f + curve.p0) * (6f * u) +
                (curve.p3 - curve.p2 * 2f + curve.p1) * (6f * t)
        }

        fun refine(seed: Float, low: Float, high: Float): Float {
            var t = seed.coerceIn(low, high)
            repeat(iterations.coerceAtMost(24)) {
                val point = curve.pointAt(t)
                val first = curve.tangentAt(t)
                val second = secondDerivative(t)
                val delta = point - query
                val numerator = delta.dot(first)
                val denominator = first.dot(first) + delta.dot(second)
                if (!denominator.isFinite() || abs(denominator) <= 1e-10f) return@repeat
                val next = (t - numerator / denominator).coerceIn(low, high)
                if (abs(next - t) <= 1e-7f) { t = next; return@repeat }
                t = next
            }
            return t
        }

        fun visit(segment: CubicBezier, t0: Float, t1: Float, depth: Int) {
            val bounds = segment.conservativeBounds()
            if (distanceToBounds(query, bounds) > bestDistance) return

            val flatness = max(
                distanceToLine(segment.p1, segment.p0, segment.p3),
                distanceToLine(segment.p2, segment.p0, segment.p3),
            )
            if (depth >= 20 || flatness <= flatnessTolerance) {
                val chord = segment.p3 - segment.p0
                val squared = chord.dot(chord)
                val localT = if (squared <= 1e-12f) 0f
                    else ((query - segment.p0).dot(chord) / squared).coerceIn(0f, 1f)
                val seed = t0 + (t1 - t0) * localT
                val refined = refine(seed, t0, t1)
                val candidates = floatArrayOf(t0, refined, t1)
                candidates.forEach { t ->
                    val point = curve.pointAt(t)
                    val distance = point.distanceTo(query)
                    if (distance < bestDistance) bestDistance = distance
                    consider(point, commandIndex, t)
                }
                return
            }

            val halves = split(segment, 0.5f)
            val middle = (t0 + t1) * 0.5f
            // Visit the nearer half first so the other half benefits from a tighter bound.
            val leftDistance = distanceToBounds(query, halves.left.conservativeBounds())
            val rightDistance = distanceToBounds(query, halves.right.conservativeBounds())
            if (leftDistance <= rightDistance) {
                visit(halves.left, t0, middle, depth + 1)
                visit(halves.right, middle, t1, depth + 1)
            } else {
                visit(halves.right, middle, t1, depth + 1)
                visit(halves.left, t0, middle, depth + 1)
            }
        }

        consider(curve.p0, commandIndex, 0f)
        consider(curve.p3, commandIndex, 1f)
        bestDistance = min(curve.p0.distanceTo(query), curve.p3.distanceTo(query))
        visit(curve, 0f, 1f, 0)
    }

    private fun distanceToLine(point: Vec2, a: Vec2, b: Vec2): Float {
        val delta = b - a
        val length = sqrt(delta.dot(delta))
        return if (length <= 1e-7f) point.distanceTo(a) else abs(delta.cross(point - a)) / length
    }
    private fun lerp(a: Vec2, b: Vec2, t: Float) = a + (b - a) * t
}
