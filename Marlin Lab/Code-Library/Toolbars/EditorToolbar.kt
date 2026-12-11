package com.marlin.codelibrary.toolbars

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marlin.codelibrary.architecture.EditorAction
import com.marlin.codelibrary.architecture.EditorTool
import com.marlin.codelibrary.core.MarlinPalette
import com.marlin.codelibrary.core.MarlinIcon

@Composable
fun EditorToolbar(
    activeTool: EditorTool,
    icons: Map<MarlinIcon, ImageVector>,
    onAction: (EditorAction) -> Unit,
    modifier: Modifier = Modifier,
    palette: MarlinPalette = MarlinPalette(),
    canUndo: Boolean = false,
    canRedo: Boolean = false,
) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(18.dp))
            .background(palette.surface).border(1.dp, palette.outline, RoundedCornerShape(18.dp))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionItem(MarlinIcon.UNDO, "Undo", icons, palette, enabled = canUndo) { onAction(EditorAction.Undo) }
        ActionItem(MarlinIcon.REDO, "Redo", icons, palette, enabled = canRedo) { onAction(EditorAction.Redo) }
        ToolItem(EditorTool.SELECT, MarlinIcon.SELECT, "Select", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.NODE, MarlinIcon.NODE, "Nodes", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.PEN, MarlinIcon.PEN, "Pen", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.SHAPE, MarlinIcon.SHAPE, "Shapes", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.TEXT, MarlinIcon.TEXT, "Text", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.HAND, MarlinIcon.HAND, "Hand", activeTool, icons, palette, onAction)
        ActionItem(MarlinIcon.EXPORT, "Export", icons, palette, enabled = true) { onAction(EditorAction.Export) }
    }
}

@Composable
private fun ToolItem(
    tool: EditorTool,
    iconId: MarlinIcon,
    label: String,
    activeTool: EditorTool,
    icons: Map<MarlinIcon, ImageVector>,
    palette: MarlinPalette,
    onAction: (EditorAction) -> Unit,
) {
    val active = tool == activeTool
    ActionSurface(
        iconId = iconId,
        label = label,
        icons = icons,
        palette = palette,
        active = active,
        enabled = true,
        onClick = { onAction(EditorAction.ActivateTool(tool)) },
    )
}

@Composable
private fun ActionItem(
    iconId: MarlinIcon,
    label: String,
    icons: Map<MarlinIcon, ImageVector>,
    palette: MarlinPalette,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    ActionSurface(iconId, label, icons, palette, active = false, enabled = enabled, onClick = onClick)
}

@Composable
private fun ActionSurface(
    iconId: MarlinIcon,
    label: String,
    icons: Map<MarlinIcon, ImageVector>,
    palette: MarlinPalette,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (active) palette.accentSoft else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = icons[iconId]
        if (icon != null) {
            Image(
                imageVector = icon,
                contentDescription = label,
                colorFilter = ColorFilter.tint(
                    when {
                        !enabled -> palette.mutedForeground.copy(alpha = .35f)
                        active -> palette.accent
                        else -> palette.mutedForeground
                    }
                ),
                modifier = Modifier.size(21.dp)
            )
        } else {
            BasicText(
                label.take(1),
                style = TextStyle(
                    color = if (active) palette.accent else palette.mutedForeground,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
