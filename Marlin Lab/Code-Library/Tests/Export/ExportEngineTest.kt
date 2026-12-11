package com.marlin.codelibrary.export

import androidx.compose.ui.graphics.Color
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.rendering.VectorGeometry
import com.marlin.codelibrary.rendering.VectorObject
import com.marlin.codelibrary.rendering.VectorScene
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ExportEngineTest {
    private val bounds = ExportBounds(320f, 240f)
    private fun rectangle(id: String, visible: Boolean = true) = VectorObject(
        id = id,
        geometry = VectorGeometry.Rectangle(Rect2(1f, 2f, 31f, 42f)),
        fill = Color.Red,
        isVisible = visible,
    )

    @Test fun exportBoundsRejectNonFiniteAndNonPositiveDimensions() {
        kotlin.test.assertFailsWith<IllegalArgumentException> { ExportBounds(0f, 10f) }
        kotlin.test.assertFailsWith<IllegalArgumentException> { ExportBounds(Float.NaN, 10f) }
        kotlin.test.assertFailsWith<IllegalArgumentException> { ExportBounds(10f, Float.POSITIVE_INFINITY) }
    }

    @Test fun svgExportReturnsSvgMimeTypeAndUtf8Document() {
        val result = assertIs<ExportResult.Success>(
            ExportEngine.exportSvg(VectorScene(listOf(rectangle("shape"))), bounds),
        )
        assertEquals("image/svg+xml", result.mimeType)
        assertEquals("svg", result.suggestedExtension)
        assertTrue(result.bytes.toString(Charsets.UTF_8).contains("<svg"))
    }

    @Test fun invisibleObjectsAreOmittedFromSvg() {
        val svg = assertIs<ExportResult.Success>(
            ExportEngine.exportSvg(VectorScene(listOf(rectangle("visible"), rectangle("hidden", false))), bounds),
        ).bytes.toString(Charsets.UTF_8)
        assertTrue(svg.contains("visible"))
        assertTrue(!svg.contains("hidden"))
    }

    @Test fun transparentOptionOmitsWhiteBackgroundRect() {
        val opaque = assertIs<ExportResult.Success>(ExportEngine.exportSvg(VectorScene(), bounds))
            .bytes.toString(Charsets.UTF_8)
        val transparent = assertIs<ExportResult.Success>(ExportEngine.exportSvg(VectorScene(), bounds, true))
            .bytes.toString(Charsets.UTF_8)
        assertTrue(opaque.contains("#FFFFFF"))
        assertTrue(!transparent.contains("#FFFFFF"))
    }

    @Test fun xmlSpecialCharactersInObjectIdsAreEscaped() {
        val svg = assertIs<ExportResult.Success>(
            ExportEngine.exportSvg(VectorScene(listOf(rectangle("brand<&>\""))), bounds),
        ).bytes.toString(Charsets.UTF_8)
        assertTrue(svg.contains("brand&lt;&amp;&gt;&quot;"))
    }

    @Test fun pngAndPdfRequireHostAdapters() = runBlocking {
        assertIs<ExportResult.Failure>(
            ExportEngine.export(VectorScene(), bounds, ExportOptions(ExportFormat.PNG)),
        )
        assertIs<ExportResult.Failure>(
            ExportEngine.export(VectorScene(), bounds, ExportOptions(ExportFormat.PDF)),
        )
    }

    @Test fun pngAdapterMustReturnValidSignature() = runBlocking {
        val bad = object : RasterExportAdapter {
            override suspend fun renderPng(scene: VectorScene, bounds: ExportBounds, scale: ExportScale, transparent: Boolean) =
                byteArrayOf(1, 2, 3)
        }
        assertIs<ExportResult.Failure>(
            ExportEngine.export(VectorScene(), bounds, ExportOptions(ExportFormat.PNG), raster = bad),
        )
        val good = object : RasterExportAdapter {
            override suspend fun renderPng(scene: VectorScene, bounds: ExportBounds, scale: ExportScale, transparent: Boolean) =
                byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10)
        }
        assertIs<ExportResult.Success>(
            ExportEngine.export(VectorScene(), bounds, ExportOptions(ExportFormat.PNG), raster = good),
        )
    }

    @Test fun pdfAdapterMustReturnValidSignature() = runBlocking {
        val bad = object : PdfExportAdapter {
            override suspend fun renderPdf(scene: VectorScene, bounds: ExportBounds) = "not pdf".toByteArray()
        }
        assertIs<ExportResult.Failure>(
            ExportEngine.export(VectorScene(), bounds, ExportOptions(ExportFormat.PDF), pdf = bad),
        )
        val good = object : PdfExportAdapter {
            override suspend fun renderPdf(scene: VectorScene, bounds: ExportBounds) = "%PDF-1.7".toByteArray()
        }
        assertIs<ExportResult.Success>(
            ExportEngine.export(VectorScene(), bounds, ExportOptions(ExportFormat.PDF), pdf = good),
        )
    }

    @Test fun pngScaleIsForwardedToHostAdapter() = runBlocking {
        var received: ExportScale? = null
        val adapter = object : RasterExportAdapter {
            override suspend fun renderPng(scene: VectorScene, bounds: ExportBounds, scale: ExportScale, transparent: Boolean): ByteArray {
                received = scale
                return byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10)
            }
        }
        ExportEngine.export(VectorScene(), bounds, ExportOptions(ExportFormat.PNG, ExportScale.X4), raster = adapter)
        assertEquals(ExportScale.X4, received)
    }
}
