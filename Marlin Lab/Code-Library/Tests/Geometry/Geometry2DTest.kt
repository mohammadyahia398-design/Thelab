package com.marlin.codelibrary.geometry

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Geometry2DTest {
    @Test
    fun vectorArithmeticAndNormalizationAreStable() {
        val a = Vec2(3f, 4f)
        val b = Vec2(1f, 2f)

        assertEquals(Vec2(4f, 6f), a + b)
        assertEquals(Vec2(2f, 2f), a - b)
        assertEquals(11f, a.dot(b), 1e-5f)
        assertEquals(2f, a.cross(b), 1e-5f)
        assertEquals(5f, a.length(), 1e-5f)
        assertEquals(1f, a.normalized().length(), 1e-5f)
        assertEquals(Vec2.Zero, Vec2.Zero.normalized())
    }

    @Test
    fun vectorRejectsNonFiniteCoordinatesAndInvalidDivisors() {
        assertFailsWith<IllegalArgumentException> { Vec2(Float.NaN, 0f) }
        assertFailsWith<IllegalArgumentException> { Vec2(0f, Float.POSITIVE_INFINITY) }
        assertFailsWith<IllegalArgumentException> { Vec2(1f, 2f) / 0f }
        assertFailsWith<IllegalArgumentException> { Vec2(1f, 2f) * Float.NaN }
    }

    @Test
    fun rectangleNormalizesCornersAndHandlesTouchingEdges() {
        val rect = Rect2.fromCorners(Vec2(8f, 9f), Vec2(2f, 3f))
        assertEquals(Rect2(2f, 3f, 8f, 9f), rect)
        assertTrue(rect.contains(Vec2(2f, 3f)))
        assertTrue(rect.intersects(Rect2(8f, 4f, 10f, 6f)))
        assertFalse(rect.isEmpty)
        assertEquals(Vec2(5f, 6f), rect.center)
        assertEquals(2f, rect.inflate(1f).left, 1e-5f)
    }

    @Test
    fun rectangleFromPointsReturnsNullOnlyForEmptyInput() {
        assertNull(Rect2.fromPoints(emptyList()))
        val bounds = Rect2.fromPoints(listOf(Vec2(-2f, 5f), Vec2(4f, -1f), Vec2(1f, 3f)))
        assertNotNull(bounds)
        assertEquals(Rect2(-2f, -1f, 4f, 5f), bounds)
    }

    @Test
    fun cubicBezierPreservesEndpointsAndConservativeBounds() {
        val curve = CubicBezier(
            Vec2(0f, 0f), Vec2(0f, 10f), Vec2(10f, 10f), Vec2(10f, 0f),
        )
        assertEquals(curve.p0, curve.pointAt(0f))
        assertEquals(curve.p3, curve.pointAt(1f))
        assertEquals(curve.p0, curve.pointAt(-2f))
        assertEquals(curve.p3, curve.pointAt(2f))
        val bounds = curve.conservativeBounds()
        assertTrue(bounds.contains(curve.pointAt(0.5f)))
        assertTrue(curve.approximateLength() > curve.p0.distanceTo(curve.p3))
        assertFailsWith<IllegalArgumentException> { curve.approximateLength(1) }
    }

    @Test
    fun segmentAndPolylineDistanceHandleDegenerateInputs() {
        assertEquals(2f, distanceToSegment(Vec2(1f, 2f), Vec2(0f, 0f), Vec2(2f, 0f)), 1e-5f)
        assertEquals(5f, distanceToSegment(Vec2(3f, 4f), Vec2.Zero, Vec2.Zero), 1e-5f)
        assertEquals(Float.POSITIVE_INFINITY, distanceToPolyline(Vec2.Zero, emptyList()))
        assertEquals(5f, distanceToPolyline(Vec2(3f, 4f), listOf(Vec2.Zero)), 1e-5f)
    }

    @Test
    fun vectorPathRequiresMoveToAsItsFirstCommand() {
        assertFailsWith<IllegalArgumentException> {
            VectorPath(listOf(VectorPathCommand.LineTo(Vec2(1f, 1f))))
        }
        assertFailsWith<IllegalArgumentException> { VectorPath(emptyList()) }
        assertEquals(
            2,
            VectorPath(
                listOf(VectorPathCommand.MoveTo(Vec2.Zero), VectorPathCommand.LineTo(Vec2(1f, 1f))),
            ).commands.size,
        )
    }
}
