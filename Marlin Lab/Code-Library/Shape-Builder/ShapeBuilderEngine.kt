package com.marlin.codelibrary.shapebuilder

import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.geometry.VectorPath
import com.marlin.codelibrary.geometry.VectorPathCommand
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

enum class ShapeBooleanOperation { UNION, INTERSECTION, SUBTRACT, EXCLUDE }

data class ShapeOperand(val id: String, val contours: List<List<Vec2>>) {
    init { require(id.isNotBlank()); require(contours.isNotEmpty()); require(contours.all { it.size >= 3 }) }
}

data class ShapeBuilderOptions(
    val flattenTolerance: Float = 0.35f,
    val intersectionEpsilon: Float = 1e-5f,
    val stitchTolerance: Float = 1e-3f,
    val maxSegments: Int = 20_000,
) {
    init {
        require(flattenTolerance.isFinite() && flattenTolerance > 0f)
        require(intersectionEpsilon.isFinite() && intersectionEpsilon > 0f)
        require(stitchTolerance.isFinite() && stitchTolerance > 0f)
        require(maxSegments >= 16)
    }
}

data class ShapeBuilderResult(
    val contours: List<List<Vec2>>,
    val operation: ShapeBooleanOperation,
    val sourceIds: Set<String>,
    val diagnostics: List<String> = emptyList(),
) {
    val isEmpty get() = contours.isEmpty()
    val vertexCount get() = contours.sumOf { it.size }
}

sealed interface ShapeBuilderError {
    data object NoOperands : ShapeBuilderError
    data class TooComplex(val segmentCount: Int, val limit: Int) : ShapeBuilderError
    data class InvalidOperand(val id: String, val reason: String) : ShapeBuilderError
}

sealed interface ShapeBuilderOutcome {
    data class Success(val result: ShapeBuilderResult) : ShapeBuilderOutcome
    data class Failure(val error: ShapeBuilderError) : ShapeBuilderOutcome
}

private data class Segment(val a: Vec2, val b: Vec2, val operand: Int, val cuts: MutableList<Float> = mutableListOf(0f, 1f))
private data class DirectedEdge(val a: Vec2, val b: Vec2, var used: Boolean = false)
private data class Intersection(val t: Float, val u: Float)

object ShapeBuilderEngine {
    /** Converts a closed vector path to a polygon operand using this engine's flattening tolerance. */
    fun operandFromPath(
        id: String,
        path: VectorPath,
        options: ShapeBuilderOptions = ShapeBuilderOptions(),
    ): ShapeOperand {
        val contours = flattenPath(path, options.flattenTolerance)
        require(contours.isNotEmpty()) { "The path contains no closed contour with at least three points." }
        return ShapeOperand(id, contours)
    }

    /**
     * Planar boundary extraction for polygonal contours. Pair scanning is O(n²);
     * the segment ceiling is intentional protection for mobile workloads.
     */
    fun combine(
        operands: List<ShapeOperand>,
        operation: ShapeBooleanOperation,
        options: ShapeBuilderOptions = ShapeBuilderOptions(),
    ): ShapeBuilderOutcome {
        if (operands.isEmpty()) return ShapeBuilderOutcome.Failure(ShapeBuilderError.NoOperands)
        if (operands.size == 1) {
            val only = operands.single()
            val result = when (operation) {
                ShapeBooleanOperation.UNION, ShapeBooleanOperation.INTERSECTION -> only.contours
                ShapeBooleanOperation.SUBTRACT, ShapeBooleanOperation.EXCLUDE -> emptyList()
            }
            return ShapeBuilderOutcome.Success(ShapeBuilderResult(result, operation, setOf(only.id)))
        }
        operands.forEach { operand ->
            if (operand.contours.any { it.size < 3 || it.any { p -> !p.x.isFinite() || !p.y.isFinite() } }) {
                return ShapeBuilderOutcome.Failure(ShapeBuilderError.InvalidOperand(operand.id, "Contours must contain at least three finite points."))
            }
        }
        val segments = buildList {
            operands.forEachIndexed { owner, operand ->
                operand.contours.forEach { contour ->
                    contour.indices.forEach { i ->
                        val a = contour[i]
                        val b = contour[(i + 1) % contour.size]
                        if (a.distanceTo(b) > options.intersectionEpsilon) add(Segment(a, b, owner))
                    }
                }
            }
        }
        if (segments.size > options.maxSegments) {
            return ShapeBuilderOutcome.Failure(ShapeBuilderError.TooComplex(segments.size, options.maxSegments))
        }

        for (i in segments.indices) {
            val a = segments[i]
            for (j in i + 1 until segments.size) {
                val b = segments[j]
                if (a.operand == b.operand) continue
                intersect(a.a, a.b, b.a, b.b, options.intersectionEpsilon)?.let {
                    a.cuts += it.t.coerceIn(0f, 1f)
                    b.cuts += it.u.coerceIn(0f, 1f)
                }
            }
        }

        val scale = segments.flatMap { listOf(it.a, it.b) }
            .maxOfOrNull { max(kotlin.math.abs(it.x), kotlin.math.abs(it.y)) }?.coerceAtLeast(1f) ?: 1f
        val probe = max(options.intersectionEpsilon * 8f, scale * 1e-5f)
        val boundary = mutableListOf<DirectedEdge>()
        segments.forEach { segment ->
            val cuts = segment.cuts.sorted().fold(mutableListOf<Float>()) { acc, t ->
                if (acc.isEmpty() || abs(acc.last() - t) > options.intersectionEpsilon) acc += t
                acc
            }
            for (i in 0 until cuts.lastIndex) {
                if (cuts[i + 1] - cuts[i] <= options.intersectionEpsilon) continue
                val delta = segment.b - segment.a
                val a = segment.a + delta * cuts[i]
                val b = segment.a + delta * cuts[i + 1]
                val direction = (b - a).normalized()
                if (direction == Vec2.Zero) continue
                val middle = (a + b) * 0.5f
                val normal = Vec2(-direction.y, direction.x)
                val left = evaluate(middle + normal * probe, operands, operation)
                val right = evaluate(middle - normal * probe, operands, operation)
                if (left != right) boundary += if (left) DirectedEdge(a, b) else DirectedEdge(b, a)
            }
        }
        val contours = stitch(boundary, options.stitchTolerance).filter { it.size >= 3 }
        val diagnostics = if (boundary.isNotEmpty() && contours.isEmpty()) {
            listOf("Boundary reconstruction failed; preserve the source objects and inspect coincident or degenerate edges.")
        } else if (segments.size > 2_000) {
            listOf("High segment count: boolean processing is quadratic.")
        } else emptyList()
        return ShapeBuilderOutcome.Success(
            ShapeBuilderResult(contours, operation, operands.map { it.id }.toSet(), diagnostics),
        )
    }

    private fun evaluate(point: Vec2, operands: List<ShapeOperand>, operation: ShapeBooleanOperation): Boolean {
        val inside = operands.map { operand ->
            operand.contours.count { pointInContour(point, it) % 2 == 1 } % 2 == 1
        }
        return when (operation) {
            ShapeBooleanOperation.UNION -> inside.any { it }
            ShapeBooleanOperation.INTERSECTION -> inside.all { it }
            ShapeBooleanOperation.SUBTRACT -> inside.first() && inside.drop(1).none { it }
            ShapeBooleanOperation.EXCLUDE -> inside.count { it } % 2 == 1
        }
    }

    private fun pointInContour(point: Vec2, contour: List<Vec2>): Int {
        var crossings = 0
        for (i in contour.indices) {
            val a = contour[i]
            val b = contour[(i + 1) % contour.size]
            if ((a.y > point.y) != (b.y > point.y)) {
                val x = a.x + (point.y - a.y) * (b.x - a.x) / (b.y - a.y)
                if (x > point.x) crossings++
            }
        }
        return crossings
    }

    private fun intersect(a: Vec2, b: Vec2, c: Vec2, d: Vec2, epsilon: Float): Intersection? {
        val r = b - a
        val s = d - c
        val denominator = r.cross(s)
        if (abs(denominator) <= epsilon) return null
        val q = c - a
        val t = q.cross(s) / denominator
        val u = q.cross(r) / denominator
        return if (t >= -epsilon && t <= 1f + epsilon && u >= -epsilon && u <= 1f + epsilon) Intersection(t, u) else null
    }

    private fun stitch(edges: List<DirectedEdge>, tolerance: Float): List<List<Vec2>> {
        val output = mutableListOf<List<Vec2>>()
        edges.forEach { seed ->
            if (seed.used) return@forEach
            val points = mutableListOf(seed.a)
            seed.used = true
            var current = seed.b
            var closed = current.distanceTo(seed.a) <= tolerance
            var guard = 0
            while (!closed && guard++ <= edges.size) {
                points += current
                val next = edges.asSequence().filter { !it.used && it.a.distanceTo(current) <= tolerance }
                    .minByOrNull { it.a.distanceTo(current) } ?: break
                next.used = true
                current = next.b
                closed = current.distanceTo(seed.a) <= tolerance
            }
            if (closed && points.size >= 3) output += points
        }
        return output
    }

    /** Adaptive flattening for quadratic/cubic path commands; open contours are ignored. */
    fun flattenPath(path: VectorPath, tolerance: Float = 0.35f, maxDepth: Int = 12): List<List<Vec2>> {
        require(tolerance.isFinite() && tolerance > 0f)
        require(maxDepth in 1..20)
        val result = mutableListOf<List<Vec2>>()
        var points = mutableListOf<Vec2>()
        var current = Vec2.Zero
        var start = Vec2.Zero
        fun finish(closed: Boolean) {
            if (closed && points.size >= 3) {
                if (points.last().distanceTo(points.first()) <= tolerance * 0.25f) points.removeAt(points.lastIndex)
                if (points.size >= 3) result += points.toList()
            }
            points = mutableListOf()
        }
        path.commands.forEach { command ->
            when (command) {
                is VectorPathCommand.MoveTo -> { finish(false); current = command.point; start = current; points += current }
                is VectorPathCommand.LineTo -> { current = command.point; points += current }
                is VectorPathCommand.QuadraticTo -> {
                    flattenQuadratic(current, command.control, command.end, tolerance, maxDepth, points)
                    current = command.end
                }
                is VectorPathCommand.CubicTo -> {
                    flattenCubic(current, command.control1, command.control2, command.end, tolerance, maxDepth, points)
                    current = command.end
                }
                VectorPathCommand.Close -> {
                    if (points.isNotEmpty() && points.last().distanceTo(start) > tolerance * 0.25f) points += start
                    finish(true)
                    current = start
                }
            }
        }
        finish(false)
        return result
    }

    private fun flattenQuadratic(p0: Vec2, p1: Vec2, p2: Vec2, tolerance: Float, depth: Int, out: MutableList<Vec2>) {
        val curveMid = (p0 + p1 * 2f + p2) * 0.25f
        val chordMid = (p0 + p2) * 0.5f
        if (depth == 0 || curveMid.distanceTo(chordMid) <= tolerance) out += p2
        else {
            val p01 = (p0 + p1) * 0.5f
            val p12 = (p1 + p2) * 0.5f
            val mid = (p01 + p12) * 0.5f
            flattenQuadratic(p0, p01, mid, tolerance, depth - 1, out)
            flattenQuadratic(mid, p12, p2, tolerance, depth - 1, out)
        }
    }

    private fun flattenCubic(p0: Vec2, p1: Vec2, p2: Vec2, p3: Vec2, tolerance: Float, depth: Int, out: MutableList<Vec2>) {
        val flatness = max(distanceToLine(p1, p0, p3), distanceToLine(p2, p0, p3))
        if (depth == 0 || flatness <= tolerance) out += p3
        else {
            val p01 = (p0 + p1) * 0.5f
            val p12 = (p1 + p2) * 0.5f
            val p23 = (p2 + p3) * 0.5f
            val p012 = (p01 + p12) * 0.5f
            val p123 = (p12 + p23) * 0.5f
            val mid = (p012 + p123) * 0.5f
            flattenCubic(p0, p01, p012, mid, tolerance, depth - 1, out)
            flattenCubic(mid, p123, p23, p3, tolerance, depth - 1, out)
        }
    }

    private fun distanceToLine(p: Vec2, a: Vec2, b: Vec2): Float {
        val ab = b - a
        val length = sqrt(ab.dot(ab))
        return if (length <= 1e-7f) p.distanceTo(a) else abs(ab.cross(p - a)) / length
    }
}
