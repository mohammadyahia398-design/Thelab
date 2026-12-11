package com.marlin.codelibrary.toolbars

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
import androidx.compose.ui.graphics.ImageBitmap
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
        ToolItem(EditorTool.SELECT, MarlinIcon.SELECT, "Select", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.NODE, MarlinIcon.NODE, "Nodes", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.PEN, MarlinIcon.PEN, "Pen", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.SHAPE, MarlinIcon.SHAPE, "Shapes", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.TEXT, MarlinIcon.TEXT, "Text", activeTool, icons, palette, onAction)
        ToolItem(EditorTool.HAND, MarlinIcon.HAND, "Hand", activeTool, icons, palette, onAction)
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
    Row(
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (active) palette.accentSoft else Color.Transparent)
            .clickable { onAction(EditorAction.ActivateTool(tool)) },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = icons[iconId]
        if (icon != null) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) palette.accent else palette.mutedForeground,
                modifier = Modifier.size(21.dp)
            )
        } else {
            BasicText(label.take(1), style = TextStyle(color = if (active) palette.accent else palette.mutedForeground, fontSize = 13.sp, fontWeight = FontWeight.Bold))
        }
    }
}
