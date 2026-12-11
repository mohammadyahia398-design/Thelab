package com.marlin.codelibrary.colormanagement

import kotlin.math.pow

enum class ColorProfile { SRGB, LINEAR_SRGB, DISPLAY_P3 }
enum class GamutPolicy { CLIP, PRESERVE }

data class ColorProfileMetadata(
    val profile: ColorProfile,
    val iccProfileName: String? = null,
    val sourceDescription: String? = null,
) {
    init {
        require(iccProfileName == null || iccProfileName.isNotBlank())
        require(sourceDescription == null || sourceDescription.isNotBlank())
    }
}

/** Extended-range RGB values are allowed; alpha remains normalized. */
data class ManagedColor(
    val red: Double,
    val green: Double,
    val blue: Double,
    val alpha: Double = 1.0,
    val profile: ColorProfile = ColorProfile.SRGB,
) {
    init {
        require(listOf(red, green, blue, alpha).all(Double::isFinite))
        require(alpha in 0.0..1.0)
    }
}

object ColorManagement {
    private val p3ToXyz = arrayOf(
        doubleArrayOf(0.4865709486, 0.2656676932, 0.1982172852),
        doubleArrayOf(0.2289745641, 0.6917385218, 0.0792869141),
        doubleArrayOf(0.0000000000, 0.0451133819, 1.0439443689),
    )
    private val xyzToSrgb = arrayOf(
        doubleArrayOf(3.2409699419, -1.5373831776, -0.4986107603),
        doubleArrayOf(-0.9692436363, 1.8759675015, 0.0415550574),
        doubleArrayOf(0.0556300797, -0.2039769589, 1.0569715142),
    )
    private val srgbToXyz = arrayOf(
        doubleArrayOf(0.4123907993, 0.3575843394, 0.1804807884),
        doubleArrayOf(0.2126390059, 0.7151686788, 0.0721923154),
        doubleArrayOf(0.0193308187, 0.1191947798, 0.9505321522),
    )
    private val xyzToP3 = arrayOf(
        doubleArrayOf(2.4934969119, -0.9313836179, -0.4027107845),
        doubleArrayOf(-0.8294889696, 1.7626640603, 0.0236246858),
        doubleArrayOf(0.0358458302, -0.0761723893, 0.9568845240),
    )

    fun convert(color: ManagedColor, target: ColorProfile, gamut: GamutPolicy = GamutPolicy.PRESERVE): ManagedColor {
        if (color.profile == target) return applyGamut(color.copy(profile = target), gamut)
        val linear = when (color.profile) {
            ColorProfile.SRGB -> doubleArrayOf(decode(color.red), decode(color.green), decode(color.blue))
            ColorProfile.LINEAR_SRGB -> doubleArrayOf(color.red, color.green, color.blue)
            ColorProfile.DISPLAY_P3 -> multiply(p3ToXyz, doubleArrayOf(decode(color.red), decode(color.green), decode(color.blue)))
                .let { multiply(xyzToSrgb, it) }
        }
        val targetLinear = when (target) {
            ColorProfile.SRGB, ColorProfile.LINEAR_SRGB -> linear
            ColorProfile.DISPLAY_P3 -> multiply(xyzToP3, multiply(srgbToXyz, linear))
        }
        val encoded = when (target) {
            ColorProfile.SRGB, ColorProfile.DISPLAY_P3 -> targetLinear.map(::encode)
            ColorProfile.LINEAR_SRGB -> targetLinear.toList()
        }
        return applyGamut(
            ManagedColor(encoded[0], encoded[1], encoded[2], color.alpha, target),
            gamut,
        )
    }

    fun isInSrgbGamut(color: ManagedColor): Boolean {
        val srgb = convert(color, ColorProfile.SRGB, GamutPolicy.PRESERVE)
        return srgb.red in 0.0..1.0 && srgb.green in 0.0..1.0 && srgb.blue in 0.0..1.0
    }

    private fun applyGamut(color: ManagedColor, policy: GamutPolicy) =
        if (policy == GamutPolicy.PRESERVE) color else color.copy(
            red = color.red.coerceIn(0.0, 1.0),
            green = color.green.coerceIn(0.0, 1.0),
            blue = color.blue.coerceIn(0.0, 1.0),
        )

    private fun multiply(matrix: Array<DoubleArray>, vector: DoubleArray) = DoubleArray(3) { row ->
        matrix[row][0] * vector[0] + matrix[row][1] * vector[1] + matrix[row][2] * vector[2]
    }

    private fun decode(value: Double) =
        if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)

    private fun encode(value: Double) =
        if (value <= 0.0031308) value * 12.92 else 1.055 * value.coerceAtLeast(0.0).pow(1.0 / 2.4) - 0.055
}
