package com.marlin.codelibrary.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarlinIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFF3F4F6),
    container: Color = Color.Transparent,
    enabled: Boolean = true,
    selected: Boolean = false,
    size: Dp = 48.dp,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .size(size)
            .clip(shape)
            .background(if (selected) Color(0xFF3A1C29) else container)
            .border(if (selected) 1.dp else 0.dp, if (selected) Color(0xFFE01A4F) else Color.Transparent, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            colorFilter = ColorFilter.tint(if (enabled) tint else tint.copy(alpha = 0.38f)),
        )
    }
}

@Composable
fun MarlinColorSwatch(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String = "Color swatch",
    size: Dp = 36.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF292D36))
            .border(if (selected) 3.dp else 1.dp, if (selected) Color(0xFFE01A4F) else Color(0xFF707887), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(size - 10.dp).clip(CircleShape)
                .background(color)
                .border(0.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
        )
    }
}

@Composable
fun MarlinSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelectionChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = Color(0xFFE01A4F),
    trackColor: Color = Color(0xFF242832),
) {
    require(labels.isNotEmpty() && selectedIndex in labels.indices)
    Row(
        modifier = modifier.clip(RoundedCornerShape(14.dp))
            .background(trackColor).padding(3.dp).selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier.weight(1f)
                    .defaultMinSize(minHeight = 42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (selected) selectedColor else Color.Transparent)
                    .selectable(selected = selected, role = Role.RadioButton) { onSelectionChanged(index) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = label,
                    style = TextStyle(
                        color = if (selected) Color.White else Color(0xFFB8C0CE),
                        fontSize = 14.sp,
                    ),
                )
            }
        }
    }
}
