package com.marlin.codelibrary.architecture

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset

@Immutable
data class DocumentSummary(
    val id: String,
    val title: String,
    val width: Float,
    val height: Float,
    val unit: DocumentUnit = DocumentUnit.PIXELS,
    val modifiedLabel: String? = null,
) {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank())
        require(width.isFinite() && width > 0f)
        require(height.isFinite() && height > 0f)
    }
}

enum class DocumentUnit { PIXELS, MILLIMETERS, INCHES }

enum class EditorTool {
    SELECT, NODE, PEN, SHAPE, TEXT, HAND, EYEDROPPER
}

@Immutable
data class SelectionSummary(
    val selectedIds: Set<String> = emptySet(),
) {
    val count: Int get() = selectedIds.size
    val hasSelection: Boolean get() = selectedIds.isNotEmpty()
}

@Immutable
data class ViewportSnapshot(
    val offset: Offset = Offset.Zero,
    val scale: Float = 1f,
) {
    init {
        require(scale.isFinite() && scale > 0f)
        require(offset.x.isFinite() && offset.y.isFinite())
    }
}

@Immutable
data class EditorUiState(
    val activeTool: EditorTool = EditorTool.SELECT,
    val selection: SelectionSummary = SelectionSummary(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isSaving: Boolean = false,
    val documentTitle: String = "",
)

sealed interface EditorIntent {
    data class ActivateTool(val tool: EditorTool) : EditorIntent
    data class SetSelection(val ids: Set<String>) : EditorIntent
    data class SetHistoryAvailability(val canUndo: Boolean, val canRedo: Boolean) : EditorIntent
    data class SetSaving(val saving: Boolean) : EditorIntent
    data class RenameDocument(val title: String) : EditorIntent
}

sealed interface EditorAction {
    data object Undo : EditorAction
    data object Redo : EditorAction
    data object Save : EditorAction
    data object Export : EditorAction
    data object Group : EditorAction
    data object Ungroup : EditorAction
    data object DeleteSelection : EditorAction
    data class ActivateTool(val tool: EditorTool) : EditorAction
}

/** Pure reducer: same state + same intent always produces the same next state. */
fun reduceEditorState(state: EditorUiState, intent: EditorIntent): EditorUiState =
    when (intent) {
        is EditorIntent.ActivateTool -> state.copy(activeTool = intent.tool)
        is EditorIntent.SetSelection -> state.copy(selection = SelectionSummary(intent.ids))
        is EditorIntent.SetHistoryAvailability ->
            state.copy(canUndo = intent.canUndo, canRedo = intent.canRedo)
        is EditorIntent.SetSaving -> state.copy(isSaving = intent.saving)
        is EditorIntent.RenameDocument -> state.copy(documentTitle = intent.title.trim())
    }
