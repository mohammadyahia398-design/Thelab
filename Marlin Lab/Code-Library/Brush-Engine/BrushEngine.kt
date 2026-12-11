package com.marlin.codelibrary.brush

import com.marlin.codelibrary.geometry.Vec2
import kotlin.math.atan2
import kotlin.math.max

data class BrushSample(
    val position: Vec2,
    val pressure: Float = 1f,
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val timestampMillis: Long = 0L,
) {
    init {
        require(pressure.isFinite() && pressure in 0f..1f)
        require(tiltX.isFinite() && tiltY.isFinite())
        require(timestampMillis >= 0L)
    }
}

data class BrushPreset(
    val diameter: Float,
    val opacity: Float = 1f,
    val spacing: Float = 0.18f,
    val hardness: Float = 1f,
    val pressureAffectsSize: Boolean = true,
    val pressureAffectsOpacity: Boolean = true,
    val tiltAffectsAngle: Boolean = false,
    val minimumSizeRatio: Float = 0.05f,
) {
    init {
        require(diameter.isFinite() && diameter > 0f)
        require(opacity.isFinite() && opacity in 0f..1f)
        require(spacing.isFinite() && spacing in 0.01f..4f)
        require(hardness.isFinite() && hardness in 0f..1f)
        require(minimumSizeRatio.isFinite() && minimumSizeRatio in 0f..1f)
    }
}

data class BrushStamp(
    val center: Vec2,
    val diameter: Float,
    val opacity: Float,
    val hardness: Float,
    val angleRadians: Float,
    val sourcePressure: Float,
)

data class BrushEngineOptions(
    val maxStamps: Int = 100_000,
    val smoothPressure: Float = 0.35f,
) {
    init { require(maxStamps >= 1); require(smoothPressure.isFinite() && smoothPressure in 0f..1f) }
}

object BrushEngine {
    fun stamp(sample: BrushSample, preset: BrushPreset): BrushStamp =
        createStamp(sample, sample.position, preset, sample.pressure)

    fun renderStroke(
        samples: List<BrushSample>,
        preset: BrushPreset,
        options: BrushEngineOptions = BrushEngineOptions(),
    ): List<BrushStamp> {
        if (samples.isEmpty()) return emptyList()
        require(samples.zipWithNext().all { (a, b) -> b.timestampMillis >= a.timestampMillis }) {
            "Brush sample timestamps must be monotonic."
        }
        val output = ArrayList<BrushStamp>()
        var smoothedPressure = samples.first().pressure
        var previousSmoothedPressure = smoothedPressure
        var previous = samples.first()
        output += createStamp(previous, previous.position, preset, smoothedPressure)
        for (index in 1 until samples.size) {
            val current = samples[index]
            smoothedPressure += (current.pressure - smoothedPressure) * options.smoothPressure
            val distance = previous.position.distanceTo(current.position)
            val averageDiameter = preset.diameter * max(preset.minimumSizeRatio, smoothedPressure)
            val spacing = max(0.5f, averageDiameter * preset.spacing)
            val count = max(1, kotlin.math.ceil(distance / spacing).toInt())
            for (step in 1..count) {
                val t = step.toFloat() / count
                val point = previous.position + (current.position - previous.position) * t
                val pressure = previousSmoothedPressure + (smoothedPressure - previousSmoothedPressure) * t
                val tiltX = previous.tiltX + (current.tiltX - previous.tiltX) * t
                val tiltY = previous.tiltY + (current.tiltY - previous.tiltY) * t
                val timestamp = previous.timestampMillis + ((current.timestampMillis - previous.timestampMillis) * t).toLong()
                val interpolated = BrushSample(point, pressure, tiltX, tiltY, timestamp)
                output += createStamp(interpolated, point, preset, pressure)
                require(output.size <= options.maxStamps) { "Brush stroke exceeded maxStamps." }
            }
            previous = current
            previousSmoothedPressure = smoothedPressure
        }
        return output
    }

    private fun createStamp(sample: BrushSample, point: Vec2, preset: BrushPreset, pressure: Float): BrushStamp {
        val normalized = if (preset.pressureAffectsSize) max(preset.minimumSizeRatio, pressure) else 1f
        val opacity = preset.opacity * if (preset.pressureAffectsOpacity) pressure else 1f
        val angle = if (preset.tiltAffectsAngle && (sample.tiltX != 0f || sample.tiltY != 0f)) {
            atan2(sample.tiltY, sample.tiltX)
        } else 0f
        return BrushStamp(
            point, preset.diameter * normalized, opacity.coerceIn(0f, 1f),
            preset.hardness, angle, pressure,
        )
    }
}
