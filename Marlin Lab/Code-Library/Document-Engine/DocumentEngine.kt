package com.marlin.codelibrary.document
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.marlin.codelibrary.architecture.DocumentUnit
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.rendering.VectorGeometry
import com.marlin.codelibrary.rendering.VectorObject
import com.marlin.codelibrary.rendering.VectorScene

@Immutable
data class DocumentCanvas(val width: Float, val height: Float, val unit: DocumentUnit = DocumentUnit.PIXELS, val background: Color = Color.White) {
    init { require(width.isFinite() && height.isFinite() && width > 0f && height > 0f) }
    val bounds: Rect2 get() = Rect2(0f, 0f, width, height)
}

@Immutable
data class MarlinDocument(
    val id: String, val title: String, val canvas: DocumentCanvas,
    val scene: VectorScene = VectorScene(), val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = createdAtEpochMillis, val revision: Long = 0L,
) {
    init {
        require(id.isNotBlank() && title.isNotBlank())
        require(createdAtEpochMillis >= 0L && updatedAtEpochMillis >= createdAtEpochMillis)
        require(revision >= 0L)
    }
}

sealed interface DocumentEdit {
    data class AddObject(val value: VectorObject, val index: Int? = null) : DocumentEdit
    data class ReplaceObject(val value: VectorObject) : DocumentEdit
    data class RemoveObjects(val ids: Set<String>) : DocumentEdit
    data class ReorderObject(val id: String, val targetIndex: Int) : DocumentEdit
    data class Rename(val title: String) : DocumentEdit
    data class ResizeCanvas(val canvas: DocumentCanvas) : DocumentEdit
    data class ChangeBackground(val color: Color) : DocumentEdit
}
sealed interface DocumentEditResult {
    data class Success(val document: MarlinDocument) : DocumentEditResult
    data class Rejected(val reason: String) : DocumentEditResult
}

object DocumentEngine {
    fun validate(document: MarlinDocument): List<String> = buildList {
        val ids = document.scene.objects.map { it.id }
        if (ids.size != ids.toSet().size) add("Object IDs must be unique.")
        if (ids.any { it.isBlank() }) add("Object IDs must not be blank.")
        document.scene.objects.forEach { item ->
            when (val geometry = item.geometry) {
                is VectorGeometry.Rectangle -> if (geometry.bounds.isEmpty) add("Object \${item.id} has empty rectangle geometry.")
                is VectorGeometry.Ellipse -> if (geometry.bounds.isEmpty) add("Object \${item.id} has empty ellipse geometry.")
                is VectorGeometry.Polygon -> if (geometry.points.size < (if (geometry.closed) 3 else 2)) add("Object \${item.id} has too few points.")
                is VectorGeometry.Line -> Unit
                is VectorGeometry.PathData -> Unit
            }
        }
    }

    fun apply(document: MarlinDocument, edit: DocumentEdit, nowEpochMillis: Long): DocumentEditResult {
        if (nowEpochMillis < document.updatedAtEpochMillis) return DocumentEditResult.Rejected("Edit timestamp cannot move backwards.")
        val objects = document.scene.objects.toMutableList()
        val next = when (edit) {
            is DocumentEdit.AddObject -> {
                if (objects.any { it.id == edit.value.id }) return DocumentEditResult.Rejected("An object with this ID already exists.")
                val index = edit.index ?: objects.size
                if (index !in 0..objects.size) return DocumentEditResult.Rejected("Insertion index is outside the scene.")
                objects.add(index, edit.value)
                document.copy(scene = VectorScene(objects))
            }
            is DocumentEdit.ReplaceObject -> {
                val index = objects.indexOfFirst { it.id == edit.value.id }
                if (index < 0) return DocumentEditResult.Rejected("The object to replace was not found.")
                objects[index] = edit.value
                document.copy(scene = VectorScene(objects))
            }
            is DocumentEdit.RemoveObjects -> {
                if (edit.ids.isEmpty()) return DocumentEditResult.Rejected("Select at least one object.")
                val before = objects.size
                objects.removeAll { it.id in edit.ids }
                if (before == objects.size) return DocumentEditResult.Rejected("None of the requested objects exist.")
                document.copy(scene = VectorScene(objects))
            }
            is DocumentEdit.ReorderObject -> {
                val from = objects.indexOfFirst { it.id == edit.id }
                if (from < 0) return DocumentEditResult.Rejected("The object to move was not found.")
                if (edit.targetIndex !in objects.indices) return DocumentEditResult.Rejected("Target index is outside the scene.")
                val value = objects.removeAt(from)
                objects.add(edit.targetIndex, value)
                document.copy(scene = VectorScene(objects))
            }
            is DocumentEdit.Rename -> {
                val title = edit.title.trim()
                if (title.isBlank()) return DocumentEditResult.Rejected("Document title cannot be empty.")
                document.copy(title = title)
            }
            is DocumentEdit.ResizeCanvas -> document.copy(canvas = edit.canvas)
            is DocumentEdit.ChangeBackground -> document.copy(canvas = document.canvas.copy(background = edit.color))
        }.copy(updatedAtEpochMillis = nowEpochMillis, revision = document.revision + 1)
        val errors = validate(next)
        return if (errors.isEmpty()) DocumentEditResult.Success(next) else DocumentEditResult.Rejected(errors.joinToString(" "))
    }
}
