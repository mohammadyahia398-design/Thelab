package com.marlin.codelibrary.document

import androidx.compose.ui.graphics.Color
import com.marlin.codelibrary.architecture.DocumentUnit
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.rendering.VectorGeometry
import com.marlin.codelibrary.rendering.VectorObject
import com.marlin.codelibrary.rendering.VectorScene
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DocumentEngineTest {
    private fun document(
        objects: List<VectorObject> = emptyList(),
        updatedAt: Long = 100L,
        revision: Long = 0L,
    ) = MarlinDocument(
        id = "doc-1",
        title = "Untitled",
        canvas = DocumentCanvas(100f, 80f, DocumentUnit.PIXELS),
        scene = VectorScene(objects),
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = updatedAt,
        revision = revision,
    )

    private fun rectangle(id: String, left: Float = 0f) = VectorObject(
        id = id,
        geometry = VectorGeometry.Rectangle(Rect2(left, 0f, left + 10f, 10f)),
        fill = Color.Red,
    )

    @Test
    fun addingObjectUpdatesSceneTimestampAndRevision() {
        val result = DocumentEngine.apply(document(), DocumentEdit.AddObject(rectangle("shape")), 120L)
        val updated = assertIs<DocumentEditResult.Success>(result).document

        assertEquals(listOf("shape"), updated.scene.objects.map { it.id })
        assertEquals(120L, updated.updatedAtEpochMillis)
        assertEquals(1L, updated.revision)
    }

    @Test
    fun addRejectsDuplicateIdsAndOutOfRangeInsertionIndexes() {
        val existing = document(listOf(rectangle("shape")))
        val duplicate = DocumentEngine.apply(existing, DocumentEdit.AddObject(rectangle("shape")), 110L)
        assertIs<DocumentEditResult.Rejected>(duplicate)

        val invalidIndex = DocumentEngine.apply(
            existing,
            DocumentEdit.AddObject(rectangle("other"), index = 3),
            110L,
        )
        assertIs<DocumentEditResult.Rejected>(invalidIndex)
        assertEquals(listOf("shape"), existing.scene.objects.map { it.id })
    }

    @Test
    fun replaceRemoveAndReorderOperateByStableObjectId() {
        val original = document(listOf(rectangle("a"), rectangle("b"), rectangle("c")))
        val replaced = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(original, DocumentEdit.ReplaceObject(rectangle("b", left = 25f)), 110L),
        ).document
        assertEquals(25f, (replaced.scene.objects[1].geometry as VectorGeometry.Rectangle).bounds.left)

        val reordered = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(replaced, DocumentEdit.ReorderObject("c", 0), 120L),
        ).document
        assertEquals(listOf("c", "a", "b"), reordered.scene.objects.map { it.id })

        val removed = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(reordered, DocumentEdit.RemoveObjects(setOf("a", "c")), 130L),
        ).document
        assertEquals(listOf("b"), removed.scene.objects.map { it.id })
    }

    @Test
    fun renameTrimsTitleAndRejectsBlankTitle() {
        val renamed = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(document(), DocumentEdit.Rename("  Brand mark  "), 110L),
        ).document
        assertEquals("Brand mark", renamed.title)

        assertIs<DocumentEditResult.Rejected>(
            DocumentEngine.apply(document(), DocumentEdit.Rename("   "), 110L),
        )
    }

    @Test
    fun canvasResizeAndBackgroundChangePreserveDocumentIdentity() {
        val original = document()
        val resized = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(
                original,
                DocumentEdit.ResizeCanvas(DocumentCanvas(500f, 300f, DocumentUnit.MILLIMETERS)),
                110L,
            ),
        ).document
        assertEquals(500f, resized.canvas.width)
        assertEquals(DocumentUnit.MILLIMETERS, resized.canvas.unit)
        assertEquals(original.id, resized.id)

        val colored = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(resized, DocumentEdit.ChangeBackground(Color.Black), 120L),
        ).document
        assertEquals(Color.Black, colored.canvas.background)
    }

    @Test
    fun timestampsCannotMoveBackwardsAndRevisionsIncreaseOncePerEdit() {
        val first = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(document(), DocumentEdit.Rename("First"), 110L),
        ).document
        val second = assertIs<DocumentEditResult.Success>(
            DocumentEngine.apply(first, DocumentEdit.Rename("Second"), 120L),
        ).document

        assertEquals(2L, second.revision)
        assertIs<DocumentEditResult.Rejected>(
            DocumentEngine.apply(second, DocumentEdit.Rename("Old time"), 119L),
        )
        assertEquals("Second", second.title)
    }

    @Test
    fun invalidRemovalAndReorderRequestsAreRejectedWithoutMutation() {
        val original = document(listOf(rectangle("a"), rectangle("b")))
        assertIs<DocumentEditResult.Rejected>(
            DocumentEngine.apply(original, DocumentEdit.RemoveObjects(emptySet()), 110L),
        )
        assertIs<DocumentEditResult.Rejected>(
            DocumentEngine.apply(original, DocumentEdit.RemoveObjects(setOf("missing")), 110L),
        )
        assertIs<DocumentEditResult.Rejected>(
            DocumentEngine.apply(original, DocumentEdit.ReorderObject("missing", 0), 110L),
        )
        assertEquals(listOf("a", "b"), original.scene.objects.map { it.id })
    }

    @Test
    fun validationDetectsDuplicateObjectIds() {
        val invalid = document(listOf(rectangle("duplicate"), rectangle("duplicate")))
        val errors = DocumentEngine.validate(invalid)
        assertTrue(errors.any { it.contains("unique") })
    }

    @Test
    fun constructorsRejectInvalidCanvasAndDocumentMetadata() {
        kotlin.test.assertFailsWith<IllegalArgumentException> { DocumentCanvas(0f, 10f) }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            MarlinDocument(" ", "Title", DocumentCanvas(10f, 10f), createdAtEpochMillis = 0L)
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            MarlinDocument("id", "Title", DocumentCanvas(10f, 10f), createdAtEpochMillis = 10L, updatedAtEpochMillis = 9L)
        }
    }
}
