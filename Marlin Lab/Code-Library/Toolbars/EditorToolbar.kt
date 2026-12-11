package com.marlin.codelibrary.toolbars

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.marlin.codelibrary.architecture.EditorAction
import com.marlin.codelibrary.architecture.EditorTool
import com.marlin.codelibrary.core.MarlinIcon
import com.marlin.codelibrary.core.MarlinIconRegistry
import com.marlin.codelibrary.core.MarlinPalette
import com.marlin.codelibrary.core.requireIcon

private data class ToolSpec(
    val tool: EditorTool,
    val icon: MarlinIcon,
    val label: String,
)

private val defaultTools = listOf(
    ToolSpec(EditorTool.SELECT, MarlinIcon.SELECT, "Select"),
    ToolSpec(EditorTool.NODE, MarlinIcon.NODE, "Edit nodes"),
    ToolSpec(EditorTool.PEN, MarlinIcon.PEN, "Pen"),
    ToolSpec(EditorTool.SHAPE, MarlinIcon.SHAPE, "Shapes"),
    ToolSpec(EditorTool.TEXT, MarlinIcon.TEXT, "Text"),
    ToolSpec(EditorTool.HAND, MarlinIcon.HAND, "Pan"),
    ToolSpec(EditorTool.EYEDROPPER, MarlinIcon.EYEDROPPER, "Eyedropper"),
)

@Composable
fun EditorToolbar(
    activeTool: EditorTool,
    icons: MarlinIconRegistry,
    onAction: (EditorAction) -> Unit,
    modifier: Modifier = Modifier,
    palette: MarlinPalette = MarlinPalette(),
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    tools: List<EditorTool> = defaultTools.map { it.tool },
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.outline, RoundedCornerShape(18.dp))
            .horizontalScroll(rememberScrollState())
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToolbarIcon(
            icon = icons.requireIcon(MarlinIcon.UNDO),
            label = "Undo",
            enabled = canUndo,
            palette = palette,
            onClick = { onAction(EditorAction.Undo) },
        )
        ToolbarIcon(
            icon = icons.requireIcon(MarlinIcon.REDO),
            label = "Redo",
            enabled = canRedo,
            palette = palette,
            onClick = { onAction(EditorAction.Redo) },
        )
        tools.distinct().forEach { tool ->
            val spec = defaultTools.firstOrNull { it.tool == tool } ?: return@forEach
            ToolbarIcon(
                icon = icons.requireIcon(spec.icon),
                label = spec.label,
                selected = activeTool == tool,
                palette = palette,
                onClick = { onAction(EditorAction.ActivateTool(tool)) },
            )
        }
        ToolbarIcon(
            icon = icons.requireIcon(MarlinIcon.EXPORT),
            label = "Export",
            palette = palette,
            onClick = { onAction(EditorAction.Export) },
        )
    }
}

@Composable
private fun ToolbarIcon(
    icon: ImageVector,
    label: String,
    palette: MarlinPalette,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) palette.accentContainer else Color.Transparent)
            .semantics {
                contentDescription = label
                this.selected = selected
                if (!enabled) disabled()
            }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(
                when {
                    !enabled -> palette.foregroundMuted.copy(alpha = 0.35f)
                    selected -> palette.accent
                    else -> palette.foregroundMuted
                }
            ),
            modifier = Modifier.size(22.dp),
        )
    }
}
