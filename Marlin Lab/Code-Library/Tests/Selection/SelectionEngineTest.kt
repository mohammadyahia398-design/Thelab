package com.marlin.codelibrary.selection

import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.geometry.Vec2
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SelectionEngineTest {
    private fun candidate(
        id: String,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        z: Int = 0,
        visible: Boolean = true,
        selectable: Boolean = true,
    ) = SelectionCandidate(id, Rect2(left, top, right, bottom), z, visible, selectable)

    @Test
    fun hitTestChoosesTopmostVisibleSelectableCandidate() {
        val candidates = listOf(
            candidate("bottom", 0f, 0f, 20f, 20f, z = 1),
            candidate("top", 0f, 0f, 20f, 20f, z = 5),
            candidate("hidden", 0f, 0f, 20f, 20f, z = 9, visible = false),
            candidate("locked-out", 0f, 0f, 20f, 20f, z = 10, selectable = false),
        )
        assertEquals("top", SelectionEngine.hitTest(Vec2(10f, 10f), candidates))
    }

    @Test
    fun hitTestHonorsToleranceAndRejectsInvalidTolerance() {
        val candidates = listOf(candidate("shape", 0f, 0f, 10f, 10f))
        assertNull(SelectionEngine.hitTest(Vec2(11f, 5f), candidates))
        assertEquals("shape", SelectionEngine.hitTest(Vec2(11f, 5f), candidates, tolerance = 1f))
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            SelectionEngine.hitTest(Vec2.Zero, candidates, tolerance = Float.NaN)
        }
    }

    @Test
    fun marqueeSupportsIntersectionAndFullContainment() {
        val candidates = listOf(
            candidate("inside", 2f, 2f, 4f, 4f),
            candidate("crossing", 9f, 2f, 12f, 4f),
            candidate("outside", 20f, 20f, 22f, 22f),
        )
        val marquee = Rect2(0f, 0f, 10f, 10f)
        assertEquals(setOf("inside", "crossing"), SelectionEngine.marquee(marquee, candidates))
        assertEquals(setOf("inside"), SelectionEngine.marquee(marquee, candidates, fullyContained = true))
    }

    @Test
    fun selectionModesReplaceAddToggleAndSubtract() {
        val initial = SelectionState(setOf("a", "b"))
        assertEquals(setOf("c"), initial.apply(setOf("c"), SelectionMode.REPLACE).selectedIds)
        assertEquals(setOf("a", "b", "c"), initial.apply(setOf("c"), SelectionMode.ADD).selectedIds)
        assertEquals(setOf("b", "c"), initial.apply(setOf("a", "c"), SelectionMode.TOGGLE).selectedIds)
        assertEquals(setOf("b"), initial.apply(setOf("a"), SelectionMode.SUBTRACT).selectedIds)
    }

    @Test
    fun emptyHitClearsOnlyReplaceMode() {
        val initial = SelectionState(setOf("a"))
        assertTrue(SelectionEngine.applyHit(initial, null, SelectionMode.REPLACE).isEmpty)
        assertEquals(initial, SelectionEngine.applyHit(initial, null, SelectionMode.ADD))
        assertEquals(initial, SelectionEngine.applyHit(initial, null, SelectionMode.TOGGLE))
        assertEquals(initial, SelectionEngine.applyHit(initial, null, SelectionMode.SUBTRACT))
    }

    @Test
    fun handlesReturnEightStablePositions() {
        val handles = SelectionEngine.handles(Rect2(0f, 0f, 10f, 20f))
        assertEquals(8, handles.size)
        assertEquals(Vec2(0f, 0f), handles.first().position)
        assertEquals(Vec2(5f, 10f), handles.single { it.kind == HandleKind.RIGHT }.position)
        assertEquals(Vec2(0f, 20f), handles.last().position)
    }

    @Test
    fun selectionStateReportsSizeAndClear() {
        val state = SelectionState(setOf("one", "two"))
        assertEquals(2, state.size)
        assertFalse(state.isEmpty)
        assertTrue(state.clear().isEmpty)
    }
}
