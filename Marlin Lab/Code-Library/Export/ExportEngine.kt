package com.marlin.codelibrary.export

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import com.marlin.codelibrary.geometry.VectorPath
import com.marlin.codelibrary.geometry.VectorPathCommand
import com.marlin.codelibrary.rendering.VectorGeometry
import com.marlin.codelibrary.rendering.VectorObject
import com.marlin.codelibrary.rendering.VectorScene
import java.util.Locale

enum class ExportFormat { SVG, PNG, PDF }
enum class ExportScale(val multiplier: Int) { X1(1), X2(2), X3(3), X4(4) }
data class ExportOptions(val format: ExportFormat, val scale: ExportScale = ExportScale.X1, val transparentBackground: Boolean = false)
data class ExportBounds(val width: Float, val height: Float) {
    init { require(width.isFinite() && height.isFinite() && width > 0f && height > 0f) }
}
sealed interface ExportResult {
    data class Success(val bytes: ByteArray, val mimeType: String, val suggestedExtension: String) : ExportResult
    data class Failure(val reason: String) : ExportResult
}
interface RasterExportAdapter {
    suspend fun renderPng(scene: VectorScene, bounds: ExportBounds, scale: ExportScale, transparent: Boolean): ByteArray
}
interface PdfExportAdapter {
    suspend fun renderPdf(scene: VectorScene, bounds: ExportBounds): ByteArray
}

object ExportEngine {
    fun exportSvg(scene: VectorScene, bounds: ExportBounds, transparent: Boolean = false): ExportResult =
        try {
            val body = scene.objects.filter { it.isVisible }.joinToString("\n") { it.toSvgElement() }
            val background = if (transparent) "" else
                """<rect x="0" y="0" width="\${number(bounds.width)}" height="\${number(bounds.height)}" fill="#FFFFFF"/>"""
            val svg = """<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="\${number(bounds.width)}" height="\${number(bounds.height)}" viewBox="0 0 \${number(bounds.width)} \${number(bounds.height)}">
$background
$body
</svg>"""
            ExportResult.Success(svg.toByteArray(Charsets.UTF_8), "image/svg+xml", "svg")
        } catch (failure: Exception) {
            ExportResult.Failure(failure.message ?: "SVG export failed.")
        }

    suspend fun export(
        scene: VectorScene, bounds: ExportBounds, options: ExportOptions,
        raster: RasterExportAdapter? = null, pdf: PdfExportAdapter? = null,
    ): ExportResult {
        return when (options.format) {
            ExportFormat.SVG -> exportSvg(scene, bounds, options.transparentBackground)
            ExportFormat.PNG -> {
                val adapter = raster ?: return ExportResult.Failure("PNG export requires a host raster renderer.")
                try {
                    val bytes = adapter.renderPng(scene, bounds, options.scale, options.transparentBackground)
                    if (!hasPngSignature(bytes)) ExportResult.Failure("PNG adapter did not return a valid PNG signature.")
                    else ExportResult.Success(bytes, "image/png", "png")
                } catch (failure: Exception) { ExportResult.Failure(failure.message ?: "PNG export failed.") }
            }
            ExportFormat.PDF -> {
                val adapter = pdf ?: return ExportResult.Failure("PDF export requires a host PDF renderer.")
                try {
                    val bytes = adapter.renderPdf(scene, bounds)
                    if (!hasPdfSignature(bytes)) ExportResult.Failure("PDF adapter did not return a valid PDF signature.")
                    else ExportResult.Success(bytes, "application/pdf", "pdf")
                } catch (failure: Exception) { ExportResult.Failure(failure.message ?: "PDF export failed.") }
            }
        }
    }

    private fun VectorObject.toSvgElement(): String {
        val common = """id="\${escapeXml(id)}" opacity="\${number(opacity)}" """
        val fillAttributes = fill?.let { """fill="\${it.toSvgHex()}" fill-opacity="\${number(it.alpha)}" """ } ?: """fill="none" """
        val strokeAttributes = stroke?.let {
            """stroke="\${it.color.toSvgHex()}" stroke-opacity="\${number(it.color.alpha)}" stroke-width="\${number(it.width)}" stroke-linecap="\${it.cap.toSvgName()}" stroke-linejoin="\${it.join.toSvgName()}" """
        } ?: """stroke="none" """
        val style = common + fillAttributes + strokeAttributes
        return when (val shape = geometry) {
            is VectorGeometry.Rectangle ->
                """<rect $style x="\${number(shape.bounds.left)}" y="\${number(shape.bounds.top)}" width="\${number(shape.bounds.width)}" height="\${number(shape.bounds.height)}" rx="\${number(shape.cornerRadius)}"/>"""
            is VectorGeometry.Ellipse ->
                """<ellipse $style cx="\${number(shape.bounds.center.x)}" cy="\${number(shape.bounds.center.y)}" rx="\${number(shape.bounds.width / 2f)}" ry="\${number(shape.bounds.height / 2f)}"/>"""
            is VectorGeometry.Line ->
                """<line $common fill="none" stroke="\${stroke?.color?.toSvgHex() ?: fill?.toSvgHex() ?: "none"}" stroke-opacity="\${number(stroke?.color?.alpha ?: fill?.alpha ?: 1f)}" stroke-width="\${number(stroke?.width ?: 1f)}" x1="\${number(shape.start.x)}" y1="\${number(shape.start.y)}" x2="\${number(shape.end.x)}" y2="\${number(shape.end.y)}"/>"""
            is VectorGeometry.Polygon -> {
                val points = shape.points.joinToString(" ") { "\${number(it.x)},\${number(it.y)}" }
                val tag = if (shape.closed) "polygon" else "polyline"
                """<$tag $style points="$points"/>"""
            }
            is VectorGeometry.PathData -> """<path $style d="\${shape.path.toSvgPath()}"/>"""
        }
    }

    private fun VectorPath.toSvgPath(): String = commands.joinToString(" ") { command ->
        when (command) {
            is VectorPathCommand.MoveTo -> "M \${number(command.point.x)} \${number(command.point.y)}"
            is VectorPathCommand.LineTo -> "L \${number(command.point.x)} \${number(command.point.y)}"
            is VectorPathCommand.QuadraticTo -> "Q \${number(command.control.x)} \${number(command.control.y)} \${number(command.end.x)} \${number(command.end.y)}"
            is VectorPathCommand.CubicTo -> "C \${number(command.control1.x)} \${number(command.control1.y)} \${number(command.control2.x)} \${number(command.control2.y)} \${number(command.end.x)} \${number(command.end.y)}"
            VectorPathCommand.Close -> "Z"
        }
    }
    private fun Color.toSvgHex(): String {
        fun channel(value: Float) = (value.coerceIn(0f, 1f) * 255f).toInt().toString(16).padStart(2, '0')
        return "#" + channel(red) + channel(green) + channel(blue)
    }
    private fun StrokeCap.toSvgName(): String = when (this) {
        StrokeCap.Butt -> "butt"
        StrokeCap.Round -> "round"
        else -> "square"
    }
    private fun StrokeJoin.toSvgName(): String = when (this) {
        StrokeJoin.Miter -> "miter"
        StrokeJoin.Round -> "round"
        else -> "bevel"
    }
    private fun number(value: Float): String {
        require(value.isFinite())
        return String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.').ifEmpty { "0" }
    }
    private fun escapeXml(value: String): String = value.replace("&", "&amp;").replace("\"", "&quot;")
        .replace("<", "&lt;").replace(">", "&gt;").replace("'", "&apos;")
    private fun hasPngSignature(bytes: ByteArray): Boolean =
        bytes.size >= 8 && bytes.take(8).map { it.toInt() and 0xFF } == listOf(137, 80, 78, 71, 13, 10, 26, 10)
    private fun hasPdfSignature(bytes: ByteArray): Boolean =
        bytes.size >= 5 && bytes.copyOfRange(0, 5).toString(Charsets.US_ASCII) == "%PDF-"
}
