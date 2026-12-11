package com.marlin.codelibrary.architecture

import androidx.compose.runtime.Immutable

@Immutable
data class DocumentSummary(
    val id: String,
    val title: String,
    val width: Float,
    val height: Float,
    val unit: DocumentUnit = DocumentUnit.PIXELS,
    val modifiedLabel: String? = null,
)

enum class DocumentUnit { PIXELS, MILLIMETERS, INCHES }

@Immutable
data class SelectionSummary(
    val selectedIds: Set<String> = emptySet(),
    val canGroup: Boolean = false,
    val canUngroup: Boolean = false,
) {
    val count: Int get() = selectedIds.size
    val hasSelection: Boolean get() = selectedIds.isNotEmpty()
}

enum class EditorTool {
    SELECT, NODE, PEN, SHAPE, TEXT, HAND, EYEDROPPER
}

@Immutable
data class ViewportSnapshot(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
) {
    init {
        require(scale.isFinite() && scale > 0f) { "Viewport scale must be finite and positive." }
        require(offsetX.isFinite() && offsetY.isFinite()) { "Viewport offsets must be finite." }
    }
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
