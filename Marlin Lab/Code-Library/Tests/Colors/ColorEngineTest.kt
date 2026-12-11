package com.marlin.codelibrary.colors

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ColorEngineTest {
    @Test
    fun parsesShortAndLongRgbHex() {
        assertEquals(Color.Red, ColorEngine.parseHex("#F00"))
        assertEquals(Color.Red, ColorEngine.parseHex("#FF0000"))
        assertEquals(Color.Blue, ColorEngine.parseHex("0000FF"))
    }

    @Test
    fun parsesAlphaFirstArgbForms() {
        val short = ColorEngine.parseHex("#8F00")
        val long = ColorEngine.parseHex("#80FF0000")

        assertNotNull(short)
        assertEquals(136f / 255f, short.alpha, 1e-5f)
        assertEquals(1f, short.red, 1e-5f)
        assertEquals(0f, short.green, 1e-5f)
        assertNotNull(long)
        assertEquals(128f / 255f, long.alpha, 1e-5f)
        assertEquals(1f, long.red, 1e-5f)
    }

    @Test
    fun malformedHexReturnsNullInsteadOfThrowing() {
        listOf("", "#", "#12", "#GGG", "#12345", "#123456789").forEach {
            assertNull(ColorEngine.parseHex(it), "Unexpected parse result for $it")
        }
    }

    @Test
    fun formatsRgbAndAlphaFirstArgbDeterministically() {
        assertEquals("#FF0000", ColorEngine.toHex(Color.Red))
        assertEquals("#FFFF0000", ColorEngine.toHex(Color.Red, includeAlpha = true))
        assertEquals("#000000", ColorEngine.toHex(Color.Black))
    }

    @Test
    fun hslRoundTripPreservesRgbAndAlphaWithinFloatTolerance() {
        val samples = listOf(
            Color.Red,
            Color.Green,
            Color.Blue,
            Color(0.17f, 0.42f, 0.83f, 0.37f),
            Color(0.5f, 0.5f, 0.5f, 1f),
        )
        samples.forEach { original ->
            val roundTrip = ColorEngine.fromHsl(ColorEngine.toHsl(original))
            assertEquals(original.red, roundTrip.red, 1e-4f)
            assertEquals(original.green, roundTrip.green, 1e-4f)
            assertEquals(original.blue, roundTrip.blue, 1e-4f)
            assertEquals(original.alpha, roundTrip.alpha, 1e-5f)
        }
    }

    @Test
    fun wcagContrastUsesKnownBlackAndWhiteReference() {
        assertEquals(21f, ColorEngine.contrastRatio(Color.Black, Color.White), 1e-3f)
        assertTrue(ColorEngine.meetsWcagAa(Color.Black, Color.White))
        assertFalse(ColorEngine.meetsWcagAa(Color(0.5f, 0.5f, 0.5f), Color.White))
        assertTrue(ColorEngine.meetsWcagAa(Color(0.5f, 0.5f, 0.5f), Color.White, largeText = true))
    }

    @Test
    fun gradientSamplingClampsAndInterpolatesEndpoints() {
        val gradient = MarlinGradient(
            listOf(ColorStop(0f, Color.Red), ColorStop(1f, Color.Blue)),
        )
        assertEquals(Color.Red, ColorEngine.sampleGradient(gradient, -1f))
        assertEquals(Color.Blue, ColorEngine.sampleGradient(gradient, 2f))
        val middle = ColorEngine.sampleGradient(gradient, 0.5f)
        assertEquals(0.5f, middle.red, 1e-5f)
        assertEquals(0.5f, middle.blue, 1e-5f)
        assertEquals(0f, middle.green, 1e-5f)
    }

    @Test
    fun gradientRejectsMissingEndpointsAndUnsortedStops() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            MarlinGradient(listOf(ColorStop(0.2f, Color.Red), ColorStop(1f, Color.Blue)))
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            MarlinGradient(listOf(ColorStop(0f, Color.Red), ColorStop(0.8f, Color.Blue), ColorStop(0.7f, Color.Black), ColorStop(1f, Color.White)))
        }
    }
}
