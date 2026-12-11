package com.marlin.codelibrary.advancedgeometry

import com.marlin.codelibrary.booleangeometry.BooleanGeometryEngine
import com.marlin.codelibrary.booleangeometry.BooleanGeometryFailure
import com.marlin.codelibrary.booleangeometry.BooleanGeometryInput
import com.marlin.codelibrary.booleangeometry.BooleanGeometryOutcome
import com.marlin.codelibrary.booleangeometry.BooleanOperation
import com.marlin.codelibrary.geometry.CubicBezier
import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.geometry.VectorPath
import com.marlin.codelibrary.geometry.VectorPathCommand
import com.marlin.codelibrary.nodeeditor.NodeEditOutcome
import com.marlin.codelibrary.nodeeditor.NodeEditorEngine
import com.marlin.codelibrary.pentool.PenInput
import com.marlin.codelibrary.pentool.PenNode
import com.marlin.codelibrary.pentool.PenNodeKind
import com.marlin.codelibrary.pentool.PenPath
import com.marlin.codelibrary.pentool.PenToolEngine
import com.marlin.codelibrary.pentool.PenToolState
import com.marlin.codelibrary.pathengine.PathEngine
import com.marlin.codelibrary.pathengine.PathEngineOptions
import com.marlin.codelibrary.shaperecognition.RecognizedShapeType
import com.marlin.codelibrary.shaperecognition.ShapeRecognitionEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AdvancedGeometryTest {
    private fun rectangle(id: String, left: Float, top: Float, right: Float, bottom: Float) =
        BooleanGeometryInput(id, listOf(listOf(
            Vec2(left, top), Vec2(right, top), Vec2(right, bottom), Vec2(left, bottom),
        )))

    private fun area(points: List<Vec2>): Float {
        var sum = 0f
        points.indices.forEach { i ->
            val a = points[i]
            val b = points[(i + 1) % points.size]
            sum += a.x * b.y - b.x * a.y
        }
        return abs(sum) * 0.5f
    }

    @Test
    fun booleanUnionOfOverlappingRectanglesHasExpectedArea() {
        val outcome = BooleanGeometryEngine.combine(
            listOf(rectangle("a", 0f, 0f, 2f, 2f), rectangle("b", 1f, 1f, 3f, 3f)),
            BooleanOperation.UNION,
        )
        val result = assertIs<BooleanGeometryOutcome.Success>(outcome).result
        assertEquals(7f, result.contours.sumOf { area(it).toDouble() }.toFloat(), 1e-3f)
        assertEquals(setOf("a", "b"), result.sourceIds)
    }

    @Test
    fun booleanIntersectionOfDisjointRectanglesIsEmpty() {
        val outcome = BooleanGeometryEngine.combine(
            listOf(rectangle("a", 0f, 0f, 1f, 1f), rectangle("b", 4f, 0f, 5f, 1f)),
            BooleanOperation.INTERSECTION,
        )
        assertTrue(assertIs<BooleanGeometryOutcome.Success>(outcome).result.contours.isEmpty())
    }

    @Test
    fun booleanInputBudgetReturnsTypedFailure() {
        val outcome = BooleanGeometryEngine.combine(
            listOf(rectangle("a", 0f, 0f, 1f, 1f), rectangle("b", 0f, 0f, 2f, 2f)),
            BooleanOperation.UNION,
            options = com.marlin.codelibrary.booleangeometry.BooleanGeometryOptions(maxInputVertices = 7),
        )
        assertIs<BooleanGeometryFailure.ComplexityLimit>(assertIs<BooleanGeometryOutcome.Failure>(outcome).reason)
    }

    @Test
    fun cubicSplitJoinsAtTheSamePointAndPreservesEndpoints() {
        val curve = CubicBezier(Vec2(0f, 0f), Vec2(0f, 5f), Vec2(5f, 5f), Vec2(5f, 0f))
        val split = PathEngine.split(curve, 0.4f)
        assertEquals(curve.p0, split.left.p0)
        assertEquals(curve.p3, split.right.p3)
        assertEquals(split.left.p3, split.right.p0)
        assertTrue(curve.pointAt(0.4f).distanceTo(split.point) < 1e-4f)
    }

    @Test
    fun pathFlatteningRespectsPointBudget() {
        val path = VectorPath(listOf(
            VectorPathCommand.MoveTo(Vec2.Zero),
            VectorPathCommand.CubicTo(Vec2(0f, 10f), Vec2(10f, 10f), Vec2(10f, 0f)),
        ))
        val flattened = PathEngine.flatten(path, PathEngineOptions(tolerance = 0.05f))
        assertEquals(1, flattened.size)
        assertTrue(flattened.single().points.size > 2)
        assertTrue(flattened.single().points.all { it.x.isFinite() && it.y.isFinite() })
    }

    @Test
    fun closestPointOnLineSegmentReturnsProjectedPoint() {
        val path = VectorPath(listOf(
            VectorPathCommand.MoveTo(Vec2(0f, 0f)),
            VectorPathCommand.LineTo(Vec2(10f, 0f)),
        ))
        val closest = assertNotNull(PathEngine.closestPoint(path, Vec2(4f, 3f)))
        assertEquals(Vec2(4f, 0f), closest.point)
        assertEquals(3f, closest.distance, 1e-5f)
    }

    @Test
    fun penReducerCreatesAndCommitsAnOpenPath() {
        var state = PenToolState()
        state = PenToolEngine.reduce(state, PenInput.Press(Vec2(0f, 0f), "a")).state
        state = PenToolEngine.reduce(state, PenInput.Press(Vec2(10f, 0f), "b")).state
        val committed = PenToolEngine.reduce(state, PenInput.Finish)
        assertIs<com.marlin.codelibrary.pentool.PenToolEffect.PathCommitted>(committed.effects.single())
        assertEquals(2, PenToolEngine.toVectorPath(committed.state.path!!).commands.size)
    }

    @Test
    fun nodeEditorMovesAnchorAndItsHandlesTogether() {
        val path = PenPath(listOf(
            PenNode("a", Vec2(1f, 1f), Vec2(0f, 1f), Vec2(2f, 1f), PenNodeKind.SMOOTH),
            PenNode("b", Vec2(8f, 1f)),
        ))
        val result = assertIs<NodeEditOutcome.Success>(NodeEditorEngine.moveAnchor(path, "a", Vec2(3f, 4f))).result.path.nodes.first()
        assertEquals(Vec2(3f, 4f), result.anchor)
        assertEquals(Vec2(2f, 4f), result.incomingHandle)
        assertEquals(Vec2(4f, 4f), result.outgoingHandle)
    }

    @Test
    fun nodeEditorSplitsCubicAndAddsExactlyOneNode() {
        val path = PenPath(listOf(
            PenNode("a", Vec2(0f, 0f), outgoingHandle = Vec2(0f, 5f)),
            PenNode("b", Vec2(10f, 0f), incomingHandle = Vec2(10f, 5f)),
        ))
        val result = assertIs<NodeEditOutcome.Success>(NodeEditorEngine.splitSegment(path, 0, 0.5f, "middle")).result
        assertEquals(3, result.path.nodes.size)
        assertEquals("middle", result.path.nodes[1].id)
        assertEquals(result.path.nodes[1].anchor, Vec2(5f, 3.75f))
    }

    @Test
    fun shapeRecognitionDetectsClosedEllipseSamples() {
        val samples = (0..64).map { index ->
            val angle = 2.0 * PI * index / 64.0
            Vec2(50f + 30f * cos(angle).toFloat(), 40f + 20f * sin(angle).toFloat())
        }
        val recognized = assertNotNull(ShapeRecognitionEngine.recognize(samples))
        assertEquals(RecognizedShapeType.ELLIPSE, recognized.type)
    }

    @Test
    fun shapeRecognitionDetectsClosedRectangleSamples() {
        val samples = listOf(
            Vec2(0f, 0f), Vec2(5f, 0f), Vec2(10f, 0f), Vec2(10f, 5f),
            Vec2(10f, 10f), Vec2(5f, 10f), Vec2(0f, 10f), Vec2(0f, 5f), Vec2(0f, 0f),
        )
        val recognized = assertNotNull(ShapeRecognitionEngine.recognize(samples))
        assertEquals(RecognizedShapeType.RECTANGLE, recognized.type)
    }

    @Test
    fun closestPointOnClosedPathIncludesClosingEdge() {
        val path = VectorPath(listOf(
            VectorPathCommand.MoveTo(Vec2(0f, 0f)),
            VectorPathCommand.LineTo(Vec2(10f, 0f)),
            VectorPathCommand.LineTo(Vec2(10f, 10f)),
            VectorPathCommand.Close,
        ))
        val closest = assertNotNull(PathEngine.closestPoint(path, Vec2(0f, 5f)))
        assertEquals(3, closest.commandIndex)
        assertTrue(closest.point.distanceTo(Vec2(2.5f, 2.5f)) < 1e-4f)
    }

    @Test
    fun penToolRejectsBlankNodeIdsWithoutThrowing() {
        val transition = PenToolEngine.reduce(PenToolState(), PenInput.Press(Vec2.Zero, " "))
        assertTrue(transition.effects.single() is com.marlin.codelibrary.pentool.PenToolEffect.Rejected)
        assertEquals(null, transition.state.path)
    }

    @Test
    fun penToolDoesNotContinueHandleDragAfterPointerRelease() {
        var state = PenToolEngine.reduce(PenToolState(), PenInput.Press(Vec2(0f, 0f), "a")).state
        state = PenToolEngine.reduce(state, PenInput.Release).state
        state = PenToolEngine.reduce(state, PenInput.Drag(Vec2(5f, 0f))).state
        assertEquals(null, state.path!!.nodes.single().outgoingHandle)
        assertEquals(null, state.activeNodeId)
    }

    @Test
    fun smoothHandlePreservesOppositeLengthWhileSymmetricMatchesLengths() {
        val smooth = PenPath(listOf(
            PenNode("a", Vec2(0f, 0f), incomingHandle = Vec2(-2f, 0f), outgoingHandle = Vec2(5f, 0f), kind = PenNodeKind.SMOOTH),
            PenNode("b", Vec2(10f, 0f)),
        ))
        val smoothResult = assertIs<NodeEditOutcome.Success>(
            NodeEditorEngine.moveHandle(smooth, "a", com.marlin.codelibrary.nodeeditor.NodeHandle.OUTGOING, Vec2(0f, 7f)),
        ).result.path.nodes.first()
        assertTrue(kotlin.math.abs(smoothResult.incomingHandle!!.distanceTo(Vec2.Zero) - 2f) < 1e-4f)

        val symmetric = smooth.copy(nodes = smooth.nodes.mapIndexed { index, node ->
            if (index == 0) node.copy(kind = PenNodeKind.SYMMETRIC) else node
        })
        val symmetricResult = assertIs<NodeEditOutcome.Success>(
            NodeEditorEngine.moveHandle(symmetric, "a", com.marlin.codelibrary.nodeeditor.NodeHandle.OUTGOING, Vec2(0f, 7f)),
        ).result.path.nodes.first()
        assertTrue(kotlin.math.abs(symmetricResult.incomingHandle!!.distanceTo(Vec2.Zero) - 7f) < 1e-4f)
    }


    @Test
    fun booleanSubtractionOfOverlappingRectanglesHasExpectedArea() {
        val outcome = BooleanGeometryEngine.combine(
            listOf(rectangle("a", 0f, 0f, 2f, 2f), rectangle("b", 1f, 1f, 3f, 3f)),
            BooleanOperation.SUBTRACT,
        )
        val result = assertIs<BooleanGeometryOutcome.Success>(outcome).result
        assertEquals(3f, result.contours.sumOf { area(it).toDouble() }.toFloat(), 1e-3f)
    }

    @Test
    fun booleanXorOfOverlappingRectanglesExcludesTheirIntersection() {
        val outcome = BooleanGeometryEngine.combine(
            listOf(rectangle("a", 0f, 0f, 2f, 2f), rectangle("b", 1f, 1f, 3f, 3f)),
            BooleanOperation.XOR,
        )
        val result = assertIs<BooleanGeometryOutcome.Success>(outcome).result
        assertEquals(6f, result.contours.sumOf { area(it).toDouble() }.toFloat(), 1e-3f)
    }

    @Test
    fun booleanIntersectionOfOverlappingRectanglesHasExpectedArea() {
        val outcome = BooleanGeometryEngine.combine(
            listOf(rectangle("a", 0f, 0f, 2f, 2f), rectangle("b", 1f, 1f, 3f, 3f)),
            BooleanOperation.INTERSECTION,
        )
        val result = assertIs<BooleanGeometryOutcome.Success>(outcome).result
        assertEquals(1f, result.contours.sumOf { area(it).toDouble() }.toFloat(), 1e-3f)
    }

    @Test
    fun booleanRejectsAnEmptyOperandListWithTypedFailure() {
        val outcome = BooleanGeometryEngine.combine(emptyList(), BooleanOperation.UNION)
        assertIs<BooleanGeometryFailure.NoOperands>(assertIs<BooleanGeometryOutcome.Failure>(outcome).reason)
    }

    @Test
    fun booleanRejectsContoursWithFewerThanThreeVertices() {
        val input = BooleanGeometryInput("bad", listOf(listOf(Vec2.Zero, Vec2(1f, 1f))))
        val outcome = BooleanGeometryEngine.combine(listOf(input), BooleanOperation.UNION)
        val failure = assertIs<BooleanGeometryOutcome.Failure>(outcome).reason
        assertIs<BooleanGeometryFailure.InvalidInput>(failure)
    }

}
