package com.marlin.codelibrary.nodeeditor

import com.marlin.codelibrary.geometry.CubicBezier
import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.pentool.PenNode
import com.marlin.codelibrary.pentool.PenNodeKind
import com.marlin.codelibrary.pentool.PenPath

enum class NodeHandle { INCOMING, OUTGOING }
data class NodeEditResult(val path: PenPath, val changedNodeIds: Set<String>, val geometryMayChange: Boolean = false)
sealed interface NodeEditFailure {
    data object NodeNotFound : NodeEditFailure
    data object InvalidIndex : NodeEditFailure
    data object DuplicateId : NodeEditFailure
    data object InsufficientNodes : NodeEditFailure
    data object InvalidParameter : NodeEditFailure
}
sealed interface NodeEditOutcome {
    data class Success(val result: NodeEditResult) : NodeEditOutcome
    data class Failure(val reason: NodeEditFailure) : NodeEditOutcome
}

/** Immutable node editing operations. Selection, snapping, rendering and undo remain host responsibilities. */
object NodeEditorEngine {
    fun moveAnchor(path: PenPath, nodeId: String, position: Vec2): NodeEditOutcome {
        val i = path.nodes.indexOfFirst { it.id == nodeId }
        if (i < 0) return NodeEditOutcome.Failure(NodeEditFailure.NodeNotFound)
        val node = path.nodes[i]
        val delta = position - node.anchor
        return replace(path, i, node.copy(
            anchor = position,
            incomingHandle = node.incomingHandle?.plus(delta),
            outgoingHandle = node.outgoingHandle?.plus(delta),
        ))
    }

    fun moveHandle(
        path: PenPath,
        nodeId: String,
        handle: NodeHandle,
        position: Vec2,
        preserveOpposite: Boolean = true,
    ): NodeEditOutcome {
        val i = path.nodes.indexOfFirst { it.id == nodeId }
        if (i < 0) return NodeEditOutcome.Failure(NodeEditFailure.NodeNotFound)
        val node = path.nodes[i]
        val movedVector = position - node.anchor
        val movedLength = movedVector.length()
        val movedDirection = movedVector.normalized()
        fun oppositeHandle(): Vec2? {
            if (!preserveOpposite || node.kind == PenNodeKind.CORNER || movedLength <= 1e-7f) return null
            val existing = when (handle) {
                NodeHandle.INCOMING -> node.outgoingHandle
                NodeHandle.OUTGOING -> node.incomingHandle
            }
            val oppositeLength = when (node.kind) {
                PenNodeKind.SYMMETRIC -> movedLength
                PenNodeKind.SMOOTH -> existing?.distanceTo(node.anchor) ?: movedLength
                PenNodeKind.CORNER -> return null
            }
            return node.anchor - movedDirection * oppositeLength
        }
        val opposite = oppositeHandle()
        val changed = when (handle) {
            NodeHandle.INCOMING -> node.copy(incomingHandle = position, outgoingHandle = opposite ?: node.outgoingHandle)
            NodeHandle.OUTGOING -> node.copy(outgoingHandle = position, incomingHandle = opposite ?: node.incomingHandle)
        }
        return replace(path, i, changed)
    }

    fun setNodeKind(path: PenPath, nodeId: String, kind: PenNodeKind): NodeEditOutcome {
        val i = path.nodes.indexOfFirst { it.id == nodeId }
        if (i < 0) return NodeEditOutcome.Failure(NodeEditFailure.NodeNotFound)
        val node = path.nodes[i]
        val changed = when (kind) {
            PenNodeKind.CORNER -> node.copy(kind = kind)
            PenNodeKind.SMOOTH -> align(node, false).copy(kind = kind)
            PenNodeKind.SYMMETRIC -> align(node, true).copy(kind = kind)
        }
        return replace(path, i, changed)
    }

    fun splitSegment(path: PenPath, startIndex: Int, t: Float, newNodeId: String): NodeEditOutcome {
        if (startIndex !in path.nodes.indices) return NodeEditOutcome.Failure(NodeEditFailure.InvalidIndex)
        if (!t.isFinite() || t <= 0f || t >= 1f) return NodeEditOutcome.Failure(NodeEditFailure.InvalidParameter)
        if (newNodeId.isBlank() || path.nodes.any { it.id == newNodeId }) return NodeEditOutcome.Failure(NodeEditFailure.DuplicateId)
        val endIndex = if (startIndex == path.nodes.lastIndex) {
            if (!path.closed) return NodeEditOutcome.Failure(NodeEditFailure.InvalidIndex)
            0
        } else startIndex + 1
        val start = path.nodes[startIndex]
        val end = path.nodes[endIndex]
        val curve = CubicBezier(start.anchor, start.outgoingHandle ?: start.anchor, end.incomingHandle ?: end.anchor, end.anchor)
        val (left, right) = split(curve, t.coerceIn(0f, 1f))
        val changedStart = start.copy(outgoingHandle = left.p1)
        val changedEnd = end.copy(incomingHandle = right.p2)
        val middle = PenNode(newNodeId, left.p3, left.p2, right.p1, PenNodeKind.SMOOTH)
        val nodes = path.nodes.toMutableList()
        nodes[startIndex] = changedStart
        nodes[endIndex] = changedEnd
        nodes.add(if (endIndex == 0) nodes.size else endIndex, middle)
        return NodeEditOutcome.Success(NodeEditResult(path.copy(nodes = nodes), setOf(start.id, end.id, middle.id)))
    }

    /** Deleting an anchor reconnects its neighbours; this topology edit can alter curve shape. */
    fun deleteNode(path: PenPath, nodeId: String): NodeEditOutcome {
        val i = path.nodes.indexOfFirst { it.id == nodeId }
        if (i < 0) return NodeEditOutcome.Failure(NodeEditFailure.NodeNotFound)
        val minimum = if (path.closed) 3 else 2
        if (path.nodes.size <= minimum) return NodeEditOutcome.Failure(NodeEditFailure.InsufficientNodes)
        val previous = path.nodes[if (i == 0) path.nodes.lastIndex else i - 1]
        val next = path.nodes[if (i == path.nodes.lastIndex) 0 else i + 1]
        val nodes = path.nodes.toMutableList().also { it.removeAt(i) }
        return NodeEditOutcome.Success(NodeEditResult(path.copy(nodes = nodes), setOf(previous.id, next.id), true))
    }

    private fun replace(path: PenPath, index: Int, node: PenNode): NodeEditOutcome {
        val nodes = path.nodes.toMutableList()
        nodes[index] = node
        return NodeEditOutcome.Success(NodeEditResult(path.copy(nodes = nodes), setOf(node.id)))
    }

    private fun align(node: PenNode, symmetric: Boolean): PenNode {
        val incomingVector = node.incomingHandle?.let { node.anchor - it }
        val outgoingVector = node.outgoingHandle?.let { it - node.anchor }
        val direction = when {
            outgoingVector != null && outgoingVector.length() > 1e-7f -> outgoingVector.normalized()
            incomingVector != null && incomingVector.length() > 1e-7f -> incomingVector.normalized()
            else -> return node
        }
        val outgoingLength = outgoingVector?.length()?.takeIf { it > 1e-7f }
            ?: incomingVector?.length()
            ?: return node
        val incomingLength = if (symmetric) outgoingLength
            else incomingVector?.length()?.takeIf { it > 1e-7f } ?: outgoingLength
        return node.copy(
            incomingHandle = node.anchor - direction * incomingLength,
            outgoingHandle = node.anchor + direction * outgoingLength,
        )
    }

    private fun split(curve: CubicBezier, parameter: Float): Pair<CubicBezier, CubicBezier> {
        fun lerp(a: Vec2, b: Vec2) = a + (b - a) * parameter
        val p01 = lerp(curve.p0, curve.p1)
        val p12 = lerp(curve.p1, curve.p2)
        val p23 = lerp(curve.p2, curve.p3)
        val p012 = lerp(p01, p12)
        val p123 = lerp(p12, p23)
        val middle = lerp(p012, p123)
        return CubicBezier(curve.p0, p01, p012, middle) to CubicBezier(middle, p123, p23, curve.p3)
    }
}
