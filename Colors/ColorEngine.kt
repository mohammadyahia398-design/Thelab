package com.marlin.codelibrary.colors

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Immutable
data class HslColor(val hue: Float, val saturation: Float, val lightness: Float, val alpha: Float = 1f) {
    init {
        require(hue.isFinite() && saturation.isFinite() && lightness.isFinite() && alpha.isFinite())
        require(hue in 0f..360f && saturation in 0f..1f && lightness in 0f..1f && alpha in 0f..1f)
    }
}

@Immutable
data class ColorStop(val position: Float, val color: Color) {
    init { require(position.isFinite() && position in 0f..1f) }
}

@Immutable
data class MarlinGradient(val stops: List<ColorStop>, val angleDegrees: Float = 0f) {
    init {
        require(stops.size >= 2 && angleDegrees.isFinite())
        require(stops.zipWithNext().all { (a, b) -> a.position <= b.position })
        require(stops.first().position == 0f && stops.last().position == 1f)
    }
}

object ColorEngine {
    /** Accepts #RGB, #ARGB, #RRGGBB and #AARRGGBB. Alpha-first for 4/8 digit forms. */
    fun parseHex(input: String): Color? {
        val raw = input.trim().removePrefix("#")
        val expanded = when (raw.length) {
            3, 4 -> raw.map { "$it$it" }.joinToString("")
            6, 8 -> raw
            else -> return null
        }
        val value = expanded.toLongOrNull(16) ?: return null
        fun channel(shift: Int) = ((value shr shift) and 0xFF).toFloat() / 255f
        return when (expanded.length) {
            6 -> Color(channel(16), channel(8), channel(0), 1f)
            8 -> Color(channel(16), channel(8), channel(0), channel(24))
            else -> null
        }
    }

    fun toHex(color: Color, includeAlpha: Boolean = false): String {
        fun channel(value: Float) = (value.coerceIn(0f, 1f) * 255f).toInt().toString(16).padStart(2, '0')
        return buildString {
            append('#')
            if (includeAlpha) append(channel(color.alpha))
            append(channel(color.red)); append(channel(color.green)); append(channel(color.blue))
        }.uppercase()
    }

    fun toHsl(color: Color): HslColor {
        val r = color.red; val g = color.green; val b = color.blue
        val high = max(r, max(g, b))
        val low = min(r, min(g, b))
        val delta = high - low
        val lightness = (high + low) / 2f
        val saturation = if (delta == 0f) 0f else delta / (1f - abs(2f * lightness - 1f))
        val hue = when {
            delta == 0f -> 0f
            high == r -> 60f * (((g - b) / delta) % 6f)
            high == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { (it + 360f) % 360f }
        return HslColor(hue, saturation.coerceIn(0f, 1f), lightness, color.alpha)
    }

    fun fromHsl(hsl: HslColor): Color {
        val chroma = (1f - abs(2f * hsl.lightness - 1f)) * hsl.saturation
        val x = chroma * (1f - abs((hsl.hue / 60f) % 2f - 1f))
        val m = hsl.lightness - chroma / 2f
        val channels = when (hsl.hue) {
            in 0f..<60f -> Triple(chroma, x, 0f)
            in 60f..<120f -> Triple(x, chroma, 0f)
            in 120f..<180f -> Triple(0f, chroma, x)
            in 180f..<240f -> Triple(0f, x, chroma)
            in 240f..<300f -> Triple(x, 0f, chroma)
            else -> Triple(chroma, 0f, x)
        }
        return Color(
            (channels.first + m).coerceIn(0f, 1f),
            (channels.second + m).coerceIn(0f, 1f),
            (channels.third + m).coerceIn(0f, 1f),
            hsl.alpha,
        )
    }

    /** WCAG relative luminance for opaque sRGB channels. */
    fun relativeLuminance(color: Color): Float {
        fun linear(c: Float): Float = if (c <= 0.04045f) c / 12.92f
        else ((c + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
        return 0.2126f * linear(color.red) + 0.7152f * linear(color.green) + 0.0722f * linear(color.blue)
    }

    fun contrastRatio(first: Color, second: Color): Float {
        val a = relativeLuminance(first)
        val b = relativeLuminance(second)
        return (max(a, b) + 0.05f) / (min(a, b) + 0.05f)
    }

    fun meetsWcagAa(foreground: Color, background: Color, largeText: Boolean = false): Boolean =
        contrastRatio(foreground, background) >= if (largeText) 3f else 4.5f

    fun sampleGradient(gradient: MarlinGradient, position: Float): Color {
        val p = position.coerceIn(0f, 1f)
        val upper = gradient.stops.indexOfFirst { it.position >= p }.let { if (it < 0) gradient.stops.lastIndex else it }
        if (upper == 0) return gradient.stops.first().color
        val a = gradient.stops[upper - 1]
        val b = gradient.stops[upper]
        val t = if (b.position == a.position) 0f else (p - a.position) / (b.position - a.position)
        return Color(
            lerp(a.color.red, b.color.red, t),
            lerp(a.color.green, b.color.green, t),
            lerp(a.color.blue, b.color.blue, t),
            lerp(a.color.alpha, b.color.alpha, t),
        )
    }

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
}
