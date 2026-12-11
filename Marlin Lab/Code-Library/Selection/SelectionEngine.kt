package com.marlin.codelibrary.selection

import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.geometry.Vec2

enum class SelectionMode { REPLACE, ADD, TOGGLE, SUBTRACT }

data class SelectionCandidate(
    val id: String,
    val bounds: Rect2,
    val zIndex: Int = 0,
    val visible: Boolean = true,
    val selectable: Boolean = true,
)

data class SelectionState(val selectedIds: Set<String> = emptySet()) {
    val isEmpty: Boolean get() = selectedIds.isEmpty()
    val size: Int get() = selectedIds.size

    fun apply(ids: Set<String>, mode: SelectionMode): SelectionState = when (mode) {
        SelectionMode.REPLACE -> SelectionState(ids)
        SelectionMode.ADD -> SelectionState(selectedIds + ids)
        SelectionMode.TOGGLE -> SelectionState(
            selectedIds.toMutableSet().apply {
                ids.forEach { if (!add(it)) remove(it) }
            }
        )
        SelectionMode.SUBTRACT -> SelectionState(selectedIds - ids)
    }

    fun clear() = SelectionState()
}

object SelectionEngine {
    /** Topmost visible candidate under a point wins. Locked objects may remain selectable. */
    fun hitTest(
        point: Vec2,
        candidates: List<SelectionCandidate>,
        tolerance: Float = 0f,
    ): String? {
        require(tolerance.isFinite() && tolerance >= 0f)
        return candidates.asSequence()
            .filter { it.visible && it.selectable && it.bounds.inflate(tolerance).contains(point) }
            .sortedByDescending { it.zIndex }
            .firstOrNull()
            ?.id
    }

    /** Returns every selectable object intersecting a normalized marquee rectangle. */
    fun marquee(
        rectangle: Rect2,
        candidates: List<SelectionCandidate>,
        fullyContained: Boolean = false,
    ): Set<String> = candidates.asSequence()
        .filter { it.visible && it.selectable }
        .filter {
            if (fullyContained) {
                rectangle.contains(Vec2(it.bounds.left, it.bounds.top)) &&
                    rectangle.contains(Vec2(it.bounds.right, it.bounds.bottom))
            } else rectangle.intersects(it.bounds)
        }
        .map { it.id }
        .toSet()

    fun applyHit(
        state: SelectionState,
        hitId: String?,
        mode: SelectionMode,
    ): SelectionState = when {
        hitId == null && mode == SelectionMode.REPLACE -> state.clear()
        hitId == null -> state
        else -> state.apply(setOf(hitId), mode)
    }

    fun handles(bounds: Rect2): List<SelectionHandle> {
        val cx = bounds.center.x
        val cy = bounds.center.y
        return listOf(
            SelectionHandle(HandleKind.TOP_LEFT, Vec2(bounds.left, bounds.top)),
            SelectionHandle(HandleKind.TOP, Vec2(cx, bounds.top)),
            SelectionHandle(HandleKind.TOP_RIGHT, Vec2(bounds.right, bounds.top)),
            SelectionHandle(HandleKind.RIGHT, Vec2(bounds.right, cy)),
            SelectionHandle(HandleKind.BOTTOM_RIGHT, Vec2(bounds.right, bounds.bottom)),
            SelectionHandle(HandleKind.BOTTOM, Vec2(cx, bounds.bottom)),
            SelectionHandle(HandleKind.BOTTOM_LEFT, Vec2(bounds.left, bounds.bottom)),
            SelectionHandle(HandleKind.LEFT, Vec2(bounds.left, cy)),
        )
    }
}

enum class HandleKind {
    TOP_LEFT, TOP, TOP_RIGHT, RIGHT, BOTTOM_RIGHT, BOTTOM, BOTTOM_LEFT, LEFT
}

data class SelectionHandle(val kind: HandleKind, val position: Vec2)
