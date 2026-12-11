package com.marlin.codelibrary.integration

import androidx.compose.ui.graphics.Color
import com.marlin.codelibrary.document.DocumentCanvas
import com.marlin.codelibrary.document.DocumentEdit
import com.marlin.codelibrary.document.DocumentEditResult
import com.marlin.codelibrary.document.DocumentEngine
import com.marlin.codelibrary.document.MarlinDocument
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.layers.LayerEntry
import com.marlin.codelibrary.layers.LayerKind
import com.marlin.codelibrary.layers.LayerStack
import com.marlin.codelibrary.rendering.VectorGeometry
import com.marlin.codelibrary.rendering.VectorObject
import com.marlin.codelibrary.rendering.VectorScene
import com.marlin.codelibrary.selection.SelectionCandidate
import com.marlin.codelibrary.selection.SelectionEngine
import com.marlin.codelibrary.selection.SelectionMode
import com.marlin.codelibrary.selection.SelectionState
import com.marlin.codelibrary.undoredo.DocumentCommand
import com.marlin.codelibrary.undoredo.HistoryEngine
import com.marlin.codelibrary.undoredo.HistoryResult
import com.marlin.codelibrary.undoredo.HistoryState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class EditorPipelineIntegrationTest {
    private fun shape(id: String) = VectorObject(
        id = id,
        geometry = VectorGeometry.Rectangle(Rect2(10f, 10f, 50f, 40f)),
        fill = Color(0.2f, 0.4f, 0.8f),
    )

    private data class SnapshotCommand(
        val before: MarlinDocument,
        val after: MarlinDocument,
    ) : DocumentCommand<MarlinDocument> {
        override val label: String = "Add canvas object"
        override fun apply(document: MarlinDocument): MarlinDocument {
            require(document == before) { "Unexpected document snapshot." }
            return after
        }
        override fun revert(document: MarlinDocument): MarlinDocument {
            require(document == after) { "Unexpected document snapshot." }
            return before
        }
    }

    @Test
    fun documentEditHistorySelectionAndLayerVisibilityStayConsistent() {
        val initial = MarlinDocument(
            id = "integration-doc",
            title = "Integration",
            canvas = DocumentCanvas(200f, 120f),
            scene = VectorScene(),
            createdAtEpochMillis = 1_000L,
        )
        val edited = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(initial, DocumentEdit.AddObject(shape("mark")), 1_010L),
        ).document
        val executed = assertIs<HistoryResult.Success<MarlinDocument>>(
            HistoryEngine.execute(HistoryState(initial), SnapshotCommand(initial, edited)),
        ).state

        assertEquals(listOf("mark"), executed.document.scene.objects.map { it.id })
        val selection = SelectionEngine.hitTest(
            point = Vec2(20f, 20f),
            candidates = listOf(
                SelectionCandidate("mark", Rect2(10f, 10f, 50f, 40f), zIndex = 1),
            ),
        )
        val selected = SelectionState().apply(setOfNotNull(selection), SelectionMode.REPLACE)
        assertEquals(setOf("mark"), selected.selectedIds)

        val layers = LayerStack.create(
            listOf(
                LayerEntry("group", "Artwork", kind = LayerKind.GROUP),
                LayerEntry("mark-layer", "Mark", parentId = "group", order = 0),
            ),
        )
        assertTrue(layers.isEffectivelyVisible("mark-layer"))
        assertTrue(layers.canEdit("mark-layer"))

        val hidden = layers.setVisibility("group", false)
        assertTrue(!hidden.isEffectivelyVisible("mark-layer"))
        assertTrue(hidden.renderOrder().isEmpty())

        val undone = assertIs<HistoryResult.Success<MarlinDocument>>(HistoryEngine.undo(executed)).state
        assertTrue(undone.document.scene.objects.isEmpty())
        val redone = assertIs<HistoryResult.Success<MarlinDocument>>(HistoryEngine.redo(undone)).state
        assertEquals(edited, redone.document)
    }
}
