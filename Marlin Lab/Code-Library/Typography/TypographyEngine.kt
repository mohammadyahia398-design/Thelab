package com.marlin.codelibrary.typography

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

@Immutable
data class MarlinTextStyle(
    val fontFamily: FontFamily = FontFamily.SansSerif,
    val fontWeight: FontWeight = FontWeight.Normal,
    val fontStyle: FontStyle = FontStyle.Normal,
    val fontSize: TextUnit = 16.sp,
    val lineHeight: TextUnit = 22.sp,
    val letterSpacing: TextUnit = 0.sp,
    val allCaps: Boolean = false,
) {
    init {
        require(fontSize.type == TextUnitType.Sp && fontSize.value > 0f)
        require(lineHeight.type == TextUnitType.Sp && lineHeight.value > 0f)
        require(letterSpacing.type == TextUnitType.Sp)
    }
}

enum class TextAlignment { START, CENTER, END, JUSTIFY }
enum class TextOverflowPolicy { CLIP, ELLIPSIS, SHRINK_TO_FIT }

@Immutable
data class TextBoxSpec(
    val width: Float,
    val height: Float,
    val paddingStart: Float = 0f,
    val paddingTop: Float = 0f,
    val paddingEnd: Float = 0f,
    val paddingBottom: Float = 0f,
    val alignment: TextAlignment = TextAlignment.START,
    val overflow: TextOverflowPolicy = TextOverflowPolicy.CLIP,
) {
    init {
        require(width.isFinite() && width > 0f && height.isFinite() && height > 0f)
        require(listOf(paddingStart, paddingTop, paddingEnd, paddingBottom).all { it.isFinite() && it >= 0f })
        require(paddingStart + paddingEnd < width && paddingTop + paddingBottom < height)
    }
    val contentWidth get() = width - paddingStart - paddingEnd
    val contentHeight get() = height - paddingTop - paddingBottom
}

data class FontSizeRange(val minSp: Float, val maxSp: Float) {
    init { require(minSp > 0f && maxSp >= minSp && minSp.isFinite() && maxSp.isFinite()) }
}

object TypographyEngine {
    fun normalizeForStyle(text: String, style: MarlinTextStyle): String =
        if (style.allCaps) text.uppercase() else text

    /** Binary search requires the host to supply real glyph/paragraph measurement. */
    fun shrinkFontSizeToFit(
        initialSp: Float,
        range: FontSizeRange,
        fits: (fontSizeSp: Float) -> Boolean,
        iterations: Int = 16,
    ): Float {
        require(initialSp.isFinite() && iterations in 1..32)
        var low = range.minSp
        var high = min(initialSp, range.maxSp)
        if (fits(high)) return high
        if (!fits(low)) return low
        repeat(iterations) {
            val middle = (low + high) / 2f
            if (fits(middle)) low = middle else high = middle
        }
        return low
    }

    /** Approximation for UI hints only; never use this instead of actual text layout. */
    fun estimateLineCount(text: String, maxCharactersPerLine: Int): Int {
        require(maxCharactersPerLine > 0)
        if (text.isEmpty()) return 0
        return text.split('\n').sumOf { line -> max(1, (line.length + maxCharactersPerLine - 1) / maxCharactersPerLine) }
    }

    fun trackingInDocumentUnits(fontSizeSp: Float, trackingEm: Float): Float {
        require(fontSizeSp > 0f && fontSizeSp.isFinite() && trackingEm.isFinite())
        return fontSizeSp * trackingEm
    }
}
