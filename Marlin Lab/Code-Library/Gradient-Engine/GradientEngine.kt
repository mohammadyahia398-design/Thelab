package com.marlin.codelibrary.gradient

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import kotlin.math.pow

enum class GradientKind { LINEAR, RADIAL, SWEEP }
enum class GradientInterpolation { SRGB, LINEAR_RGB, OKLAB }
enum class GradientSpread { CLAMP, REPEAT, MIRROR }

data class GradientColor(val red: Float, val green: Float, val blue: Float, val alpha: Float = 1f) {
    init {
        require(listOf(red, green, blue, alpha).all(Float::isFinite))
        require(red in 0f..1f && green in 0f..1f && blue in 0f..1f && alpha in 0f..1f)
    }
    fun toComposeColor() = Color(red, green, blue, alpha)
    companion object {
        val Black = GradientColor(0f, 0f, 0f)
        val White = GradientColor(1f, 1f, 1f)
        val Red = GradientColor(1f, 0f, 0f)
        val Blue = GradientColor(0f, 0f, 1f)
    }
}

data class GradientStop(val position: Float, val color: GradientColor) {
    init { require(position.isFinite() && position in 0f..1f) }
}

data class GradientPoint(val x: Float, val y: Float) {
    init { require(x.isFinite() && y.isFinite()) }
    fun toOffset() = Offset(x, y)
}

sealed interface GradientGeometry {
    data class Linear(val start: GradientPoint, val end: GradientPoint) : GradientGeometry
    data class Radial(val center: GradientPoint, val radius: Float) : GradientGeometry {
        init { require(radius.isFinite() && radius > 0f) }
    }
    data class Sweep(val center: GradientPoint, val startAngleDegrees: Float = 0f) : GradientGeometry {
        init { require(startAngleDegrees.isFinite()) }
    }
}

data class GradientSpec(
    val geometry: GradientGeometry,
    val stops: List<GradientStop>,
    val interpolation: GradientInterpolation = GradientInterpolation.SRGB,
    val spread: GradientSpread = GradientSpread.CLAMP,
) {
    init {
        require(stops.size >= 2)
        require(stops.zipWithNext().all { (a, b) -> a.position <= b.position })
        require(stops.first().position == 0f && stops.last().position == 1f)
    }
}

object GradientEngine {
    fun sample(spec: GradientSpec, position: Float): GradientColor {
        val p = tile(position, spec.spread)
        val upper = spec.stops.indexOfFirst { it.position >= p }.let { if (it < 0) spec.stops.lastIndex else it }
        if (upper == 0) return spec.stops.first().color
        val a = spec.stops[upper - 1]
        val b = spec.stops[upper]
        val t = if (b.position == a.position) 0f else (p - a.position) / (b.position - a.position)
        return interpolate(a.color, b.color, t, spec.interpolation)
    }

    fun toComposeBrush(spec: GradientSpec): Brush {
        val stops = spec.stops.map { it.position to it.color.toComposeColor() }.toTypedArray()
        val tileMode = when (spec.spread) {
            GradientSpread.CLAMP -> TileMode.Clamp
            GradientSpread.REPEAT -> TileMode.Repeated
            GradientSpread.MIRROR -> TileMode.Mirror
        }
        return when (val geometry = spec.geometry) {
            is GradientGeometry.Linear -> Brush.linearGradient(*stops, start = geometry.start.toOffset(), end = geometry.end.toOffset(), tileMode = tileMode)
            is GradientGeometry.Radial -> Brush.radialGradient(*stops, center = geometry.center.toOffset(), radius = geometry.radius, tileMode = tileMode)
            is GradientGeometry.Sweep -> Brush.sweepGradient(*rotateSweepStops(spec, geometry.startAngleDegrees), center = geometry.center.toOffset())
        }
    }

    private fun rotateSweepStops(spec: GradientSpec, startAngleDegrees: Float): Array<Pair<Float, Color>> {
        val shift = ((startAngleDegrees / 360f) % 1f + 1f) % 1f
        if (shift == 0f) return spec.stops.map { it.position to it.color.toComposeColor() }.toTypedArray()
        val clamped = spec.copy(spread = GradientSpread.CLAMP)
        val rotated = spec.stops.mapNotNull { stop ->
            val position = ((stop.position - shift) % 1f + 1f) % 1f
            if (position <= 1e-6f || position >= 1f - 1e-6f) null
            else position to stop.color.toComposeColor()
        }.sortedBy { it.first }.toMutableList()
        val seamColor = sample(clamped, shift).toComposeColor()
        rotated.add(0, 0f to seamColor)
        rotated.add(1f to seamColor)
        return rotated.toTypedArray()
    }

    private fun tile(value: Float, spread: GradientSpread): Float {
        require(value.isFinite())
        return when (spread) {
            GradientSpread.CLAMP -> value.coerceIn(0f, 1f)
            GradientSpread.REPEAT -> ((value % 1f) + 1f) % 1f
            GradientSpread.MIRROR -> {
                val phase = ((value % 2f) + 2f) % 2f
                if (phase <= 1f) phase else 2f - phase
            }
        }
    }

    private fun interpolate(a: GradientColor, b: GradientColor, t: Float, mode: GradientInterpolation): GradientColor {
        val rgb = when (mode) {
            GradientInterpolation.SRGB -> floatArrayOf(lerp(a.red, b.red, t), lerp(a.green, b.green, t), lerp(a.blue, b.blue, t))
            GradientInterpolation.LINEAR_RGB -> {
                val av = floatArrayOf(toLinear(a.red), toLinear(a.green), toLinear(a.blue))
                val bv = floatArrayOf(toLinear(b.red), toLinear(b.green), toLinear(b.blue))
                floatArrayOf(toSrgb(lerp(av[0], bv[0], t)), toSrgb(lerp(av[1], bv[1], t)), toSrgb(lerp(av[2], bv[2], t)))
            }
            GradientInterpolation.OKLAB -> interpolateOklab(a, b, t)
        }
        return GradientColor(rgb[0].coerceIn(0f, 1f), rgb[1].coerceIn(0f, 1f), rgb[2].coerceIn(0f, 1f), lerp(a.alpha, b.alpha, t))
    }

    private fun interpolateOklab(a: GradientColor, b: GradientColor, t: Float): FloatArray {
        fun toLab(c: GradientColor): DoubleArray {
            val r = toLinear(c.red).toDouble(); val g = toLinear(c.green).toDouble(); val bl = toLinear(c.blue).toDouble()
            val l = (0.4122214708*r + 0.5363325363*g + 0.0514459929*bl).coerceAtLeast(0.0).pow(1.0/3.0)
            val m = (0.2119034982*r + 0.6806995451*g + 0.1073969566*bl).coerceAtLeast(0.0).pow(1.0/3.0)
            val s = (0.0883024619*r + 0.2817188376*g + 0.6299787005*bl).coerceAtLeast(0.0).pow(1.0/3.0)
            return doubleArrayOf(
                0.2104542553*l + 0.7936177850*m - 0.0040720468*s,
                1.9779984951*l - 2.4285922050*m + 0.4505937099*s,
                0.0259040371*l + 0.7827717662*m - 0.8086757660*s,
            )
        }
        val x = toLab(a); val y = toLab(b)
        val l = lerp(x[0], y[0], t.toDouble())
        val aa = lerp(x[1], y[1], t.toDouble())
        val bb = lerp(x[2], y[2], t.toDouble())
        val ll = (l + 0.3963377774*aa + 0.2158037573*bb).pow(3.0)
        val mm = (l - 0.1055613458*aa - 0.0638541728*bb).pow(3.0)
        val ss = (l - 0.0894841775*aa - 1.2914855480*bb).pow(3.0)
        val r = 4.0767416621*ll - 3.3077115913*mm + 0.2309699292*ss
        val g = -1.2684380046*ll + 2.6097574011*mm - 0.3413193965*ss
        val bl = -0.0041960863*ll - 0.7034186147*mm + 1.7076147010*ss
        return floatArrayOf(toSrgb(r.toFloat()), toSrgb(g.toFloat()), toSrgb(bl.toFloat()))
    }

    private fun toLinear(value: Float) = if (value <= 0.04045f) value / 12.92f else ((value + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
    private fun toSrgb(value: Float) = if (value <= 0.0031308f) value * 12.92f else (1.055 * value.coerceAtLeast(0f).toDouble().pow(1.0/2.4) - 0.055).toFloat()
    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
    private fun lerp(a: Double, b: Double, t: Double) = a + (b - a) * t
}
