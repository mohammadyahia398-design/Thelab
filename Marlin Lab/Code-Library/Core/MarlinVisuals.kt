package com.marlin.codelibrary.core

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

@Immutable
data class MarlinPalette(
    val background: Color = Color(0xFF111318),
    val surface: Color = Color(0xFF1A1D24),
    val elevatedSurface: Color = Color(0xFF232833),
    val foreground: Color = Color(0xFFF3F4F6),
    val mutedForeground: Color = Color(0xFF9AA3B2),
    val outline: Color = Color(0xFF343B48),
    val accent: Color = Color(0xFFE01A4F),
    val accentSoft: Color = Color(0xFF3A1C29),
    val secondaryAccent: Color = Color(0xFF4C8DF1),
)

object MarlinSpace {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val section = 32.dp
}

object MarlinShapes {
    val compact: Shape = RoundedCornerShape(8.dp)
    val control: Shape = RoundedCornerShape(12.dp)
    val card: Shape = RoundedCornerShape(18.dp)
    val sheet: Shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val pill: Shape = RoundedCornerShape(100.dp)
}

/** Stable IDs; resolve each one to a Lucide ImageVector in the host app. */
enum class MarlinIcon(val lucideName: String) {
    GRID("grid-2x2"),
    PLUS("plus"),
    SEARCH("search"),
    FOLDER("folder"),
    IMAGE("image"),
    MORE("ellipsis"),
    SETTINGS("settings-2"),
    CLOCK("clock-3"),
    LAYERS("layers-3"),
    UNDO("undo-2"),
    REDO("redo-2"),
    EXPORT("download"),
    SELECT("mouse-pointer-2"),
    NODE("pen-tool"),
    PEN("pen"),
    SHAPE("shapes"),
    TEXT("type"),
    HAND("hand"),
    EYEDROPPER("pipette"),
    ZOOM_IN("zoom-in"),
    ZOOM_OUT("zoom-out"),
}
