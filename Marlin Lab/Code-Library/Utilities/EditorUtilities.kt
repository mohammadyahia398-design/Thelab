package com.marlin.codelibrary.utilities

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marlin.codelibrary.architecture.DocumentUnit
import java.util.UUID
import kotlin.math.min

data class PixelSize(val width: Int, val height: Int) {
    init { require(width > 0 && height > 0) }
}
data class FitScale(val scale: Float, val offsetX: Float, val offsetY: Float) {
    init { require(scale.isFinite() && scale > 0f && offsetX.isFinite() && offsetY.isFinite()) }
}

object EditorUtilities {
    fun newDocumentId(): String = UUID.randomUUID().toString()

    fun safeFileStem(input: String, fallback: String = "marlin-artwork"): String {
        val invalid = setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')
        val cleaned = input.trim().map { char ->
            if (char in invalid || char.code < 32) '-' else char
        }.joinToString("")
            .replace(Regex("\\s+"), "-")
            .trim('.', '-', '_')
            .take(80)
        return cleaned.ifBlank { fallback }
    }

    fun fitInside(sourceWidth: Float, sourceHeight: Float, targetWidth: Float, targetHeight: Float): FitScale {
        require(listOf(sourceWidth, sourceHeight, targetWidth, targetHeight).all { it.isFinite() && it > 0f })
        val scale = min(targetWidth / sourceWidth, targetHeight / sourceHeight)
        return FitScale(scale, (targetWidth - sourceWidth * scale) / 2f, (targetHeight - sourceHeight * scale) / 2f)
    }

    fun pixelSize(width: Float, height: Float, scale: Int = 1, maxDimension: Int = 16384): PixelSize {
        require(width.isFinite() && height.isFinite() && width > 0f && height > 0f)
        require(scale in 1..8 && maxDimension > 0)
        val w = (width * scale).toLong()
        val h = (height * scale).toLong()
        require(w in 1..maxDimension.toLong() && h in 1..maxDimension.toLong()) {
            "Requested pixel dimensions exceed the configured limit."
        }
        return PixelSize(w.toInt(), h.toInt())
    }

    fun documentLengthToMillimeters(value: Float, unit: DocumentUnit, dpi: Float = 96f): Float {
        require(value.isFinite() && dpi.isFinite() && dpi > 0f)
        return when (unit) {
            DocumentUnit.PIXELS -> value * 25.4f / dpi
            DocumentUnit.MILLIMETERS -> value
            DocumentUnit.INCHES -> value * 25.4f
        }
    }

    fun millimetersToDocumentLength(valueMm: Float, unit: DocumentUnit, dpi: Float = 96f): Float {
        require(valueMm.isFinite() && dpi.isFinite() && dpi > 0f)
        return when (unit) {
            DocumentUnit.PIXELS -> valueMm * dpi / 25.4f
            DocumentUnit.MILLIMETERS -> valueMm
            DocumentUnit.INCHES -> valueMm / 25.4f
        }
    }

    fun Dp.toPixels(density: Density): Float = with(density) { this@toPixels.toPx() }

    fun pixelsToDp(pixels: Float, density: Density): Dp {
        require(pixels.isFinite() && pixels >= 0f)
        return with(density) { pixels.toDp() }
    }
}
