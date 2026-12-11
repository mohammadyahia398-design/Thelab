package com.marlin.codelibrary.core

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Immutable
data class MarlinPalette(
    val background: Color = Color(0xFF111318),
    val surface: Color = Color(0xFF1A1D24),
    val surfaceRaised: Color = Color(0xFF232833),
    val foreground: Color = Color(0xFFF3F4F6),
    val foregroundMuted: Color = Color(0xFF9AA3B2),
    val outline: Color = Color(0xFF343B48),
    val accent: Color = Color(0xFFE01A4F),
    val accentContainer: Color = Color(0xFF3A1C29),
    val secondaryAccent: Color = Color(0xFF4C8DF1),
    val danger: Color = Color(0xFFFF5B68),
)

object MarlinSpace {
    val hairline = 1.dp
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val section = 32.dp
    val page = 24.dp
}

object MarlinShapes {
    val control: Shape = RoundedCornerShape(10.dp)
    val card: Shape = RoundedCornerShape(16.dp)
    val featureCard: Shape = RoundedCornerShape(22.dp)
    val sheet: Shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val pill: Shape = RoundedCornerShape(100.dp)
}

/** Stable semantic IDs. The application must resolve every ID from Lucide. */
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

/** Inject the real Lucide vectors from the host app; no fallback icon family. */
typealias MarlinIconRegistry = Map<MarlinIcon, ImageVector>

fun MarlinIconRegistry.requireIcon(id: MarlinIcon): ImageVector =
    requireNotNull(this[id]) { "Lucide icon mapping missing: ${id.lucideName}" }
