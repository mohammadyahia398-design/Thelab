package com.marlin.codelibrary.pentool

import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.geometry.VectorPath
import com.marlin.codelibrary.geometry.VectorPathCommand

enum class PenNodeKind { CORNER, SMOOTH, SYMMETRIC }
data class PenNode(
    val id: String,
    val anchor: Vec2,
    val incomingHandle: Vec2? = null,
    val outgoingHandle: Vec2? = null,
    val kind: PenNodeKind = PenNodeKind.CORNER,
) { init { require(id.isNotBlank()) } }
data class PenPath(val nodes: List<PenNode>, val closed: Boolean = false) {
    init { require(nodes.map { it.id }.distinct().size == nodes.size); require(!closed || nodes.size >= 3) }
}
sealed interface PenInput {
    data class Press(val point: Vec2, val nodeId: String) : PenInput
    data class Drag(val point: Vec2) : PenInput
    data object Release : PenInput
    data object Finish : PenInput
    data object Cancel : PenInput
}
data class PenToolState(
    val path: PenPath? = null,
    val previewPoint: Vec2? = null,
    val activeNodeId: String? = null,
    val isDraggingHandle: Boolean = false,
    val isFinished: Boolean = false,
)
sealed interface PenToolEffect {
    data class PreviewChanged(val state: PenToolState) : PenToolEffect
    data class PathCommitted(val path: PenPath) : PenToolEffect
    data object Cancelled : PenToolEffect
    data class Rejected(val reason: String) : PenToolEffect
}
data class PenToolTransition(val state: PenToolState, val effects: List<PenToolEffect>)

/** Deterministic pen-session reducer. Pointer routing and document history belong to the host. */
object PenToolEngine {
    fun reduce(state: PenToolState, input: PenInput): PenToolTransition {
        if (state.isFinished && input !is PenInput.Press && input !is PenInput.Cancel) {
            return PenToolTransition(state, listOf(PenToolEffect.Rejected("The current path is already finished.")))
        }
        return when (input) {
            is PenInput.Press -> {
                if (input.nodeId.isBlank()) return rejected(state, "Node ID must not be blank.")
                val old = if (state.isFinished) null else state.path
                if (old == null) {
                    val path = PenPath(listOf(PenNode(input.nodeId, input.point)))
                    val next = PenToolState(path, input.point, input.nodeId)
                    PenToolTransition(next, listOf(PenToolEffect.PreviewChanged(next)))
                } else if (old.nodes.any { it.id == input.nodeId }) {
                    PenToolTransition(state, listOf(PenToolEffect.Rejected("Node ID already exists.")))
                } else {
                    val path = old.copy(nodes = old.nodes + PenNode(input.nodeId, input.point))
                    val next = state.copy(path = path, previewPoint = input.point, activeNodeId = input.nodeId, isDraggingHandle = false)
                    PenToolTransition(next, listOf(PenToolEffect.PreviewChanged(next)))
                }
            }
            is PenInput.Drag -> {
                val path = state.path ?: return rejected(state, "Place an anchor before dragging.")
                val id = state.activeNodeId ?: return PenToolTransition(state, emptyList())
                val index = path.nodes.indexOfFirst { it.id == id }
                if (index < 0) return rejected(state, "The active anchor no longer exists.")
                val node = path.nodes[index]
                val vector = input.point - node.anchor
                val changed = node.copy(incomingHandle = node.anchor - vector, outgoingHandle = input.point, kind = PenNodeKind.SMOOTH)
                val nodes = path.nodes.toMutableList().also { it[index] = changed }
                val next = state.copy(path = path.copy(nodes = nodes), previewPoint = input.point, isDraggingHandle = true)
                PenToolTransition(next, listOf(PenToolEffect.PreviewChanged(next)))
            }
            PenInput.Release -> {
                val next = state.copy(activeNodeId = null, isDraggingHandle = false)
                PenToolTransition(next, listOf(PenToolEffect.PreviewChanged(next)))
            }
            PenInput.Finish -> {
                val path = state.path
                if (path == null || path.nodes.size < 2) rejected(state, "A path needs at least two anchors.")
                else {
                    val next = state.copy(previewPoint = null, activeNodeId = null, isDraggingHandle = false, isFinished = true)
                    PenToolTransition(next, listOf(PenToolEffect.PathCommitted(path)))
                }
            }
            PenInput.Cancel -> PenToolTransition(PenToolState(), listOf(PenToolEffect.Cancelled))
        }
    }

    fun closePath(state: PenToolState): PenToolTransition {
        val path = state.path ?: return rejected(state, "There is no active path.")
        if (path.nodes.size < 3) return rejected(state, "A closed path needs at least three anchors.")
        val closed = path.copy(closed = true)
        val next = state.copy(path = closed, previewPoint = null, activeNodeId = null, isDraggingHandle = false, isFinished = true)
        return PenToolTransition(next, listOf(PenToolEffect.PathCommitted(closed)))
    }

    fun toVectorPath(path: PenPath): VectorPath {
        require(path.nodes.isNotEmpty())
        val commands = mutableListOf<VectorPathCommand>(VectorPathCommand.MoveTo(path.nodes.first().anchor))
        val segmentCount = if (path.closed) path.nodes.size else path.nodes.lastIndex
        for (index in 0 until segmentCount) {
            val from = path.nodes[index]
            val to = path.nodes[(index + 1) % path.nodes.size]
            val outgoing = from.outgoingHandle
            val incoming = to.incomingHandle
            if (outgoing != null || incoming != null) {
                commands += VectorPathCommand.CubicTo(
                    outgoing ?: from.anchor,
                    incoming ?: to.anchor,
                    to.anchor,
                )
            } else {
                commands += VectorPathCommand.LineTo(to.anchor)
            }
        }
        if (path.closed) commands += VectorPathCommand.Close
        return VectorPath(commands)
    }

    private fun rejected(state: PenToolState, reason: String) =
        PenToolTransition(state, listOf(PenToolEffect.Rejected(reason)))
}
