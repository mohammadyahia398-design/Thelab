package com.marlin.codelibrary.designsystems

import com.marlin.codelibrary.brush.BrushEngine
import com.marlin.codelibrary.brush.BrushEngineOptions
import com.marlin.codelibrary.brush.BrushPreset
import com.marlin.codelibrary.brush.BrushSample
import com.marlin.codelibrary.colormanagement.ColorManagement
import com.marlin.codelibrary.colormanagement.ColorProfile
import com.marlin.codelibrary.colormanagement.GamutPolicy
import com.marlin.codelibrary.colormanagement.ManagedColor
import com.marlin.codelibrary.geometry.Rect2
import com.marlin.codelibrary.geometry.Vec2
import com.marlin.codelibrary.gradient.GradientEngine
import com.marlin.codelibrary.gradient.GradientColor
import com.marlin.codelibrary.gradient.GradientGeometry
import com.marlin.codelibrary.gradient.GradientInterpolation
import com.marlin.codelibrary.gradient.GradientPoint
import com.marlin.codelibrary.gradient.GradientSpec
import com.marlin.codelibrary.gradient.GradientSpread
import com.marlin.codelibrary.gradient.GradientStop
import com.marlin.codelibrary.effects.EffectStack
import com.marlin.codelibrary.effects.MarlinEffect
import com.marlin.codelibrary.effectsrenderer.EffectPassBackend
import com.marlin.codelibrary.effectsrenderer.EffectRenderResult
import com.marlin.codelibrary.effectsrenderer.EffectPassKind
import com.marlin.codelibrary.effectsrenderer.EffectsRenderer
import com.marlin.codelibrary.pattern.PatternAxis
import com.marlin.codelibrary.pattern.PatternEngine
import com.marlin.codelibrary.pattern.PatternRepeat
import com.marlin.codelibrary.pattern.PatternTile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DesignSystemsEngineTest {
    @Test
    fun srgbToLinearAndBackPreservesColor() {
        val original = ManagedColor(0.25, 0.5, 0.75, 0.8, ColorProfile.SRGB)
        val linear = ColorManagement.convert(original, ColorProfile.LINEAR_SRGB)
        val restored = ColorManagement.convert(linear, ColorProfile.SRGB)
        assertEquals(original.red, restored.red, 1e-9)
        assertEquals(original.green, restored.green, 1e-9)
        assertEquals(original.blue, restored.blue, 1e-9)
        assertEquals(original.alpha, restored.alpha, 1e-12)
    }

    @Test
    fun displayP3RoundTripRetainsExtendedProfileValues() {
        val original = ManagedColor(0.9, 0.2, 0.7, profile = ColorProfile.DISPLAY_P3)
        val restored = ColorManagement.convert(
            ColorManagement.convert(original, ColorProfile.SRGB, GamutPolicy.PRESERVE),
            ColorProfile.DISPLAY_P3,
            GamutPolicy.PRESERVE,
        )
        assertEquals(original.red, restored.red, 1e-6)
        assertEquals(original.green, restored.green, 1e-6)
        assertEquals(original.blue, restored.blue, 1e-6)
    }

    @Test
    fun gamutClippingIsExplicit() {
        val p3 = ManagedColor(1.0, 0.0, 0.0, profile = ColorProfile.DISPLAY_P3)
        val preserved = ColorManagement.convert(p3, ColorProfile.SRGB, GamutPolicy.PRESERVE)
        val clipped = ColorManagement.convert(p3, ColorProfile.SRGB, GamutPolicy.CLIP)
        assertTrue(preserved.red.isFinite() && preserved.green.isFinite() && preserved.blue.isFinite())
        assertTrue(clipped.red in 0.0..1.0 && clipped.green in 0.0..1.0 && clipped.blue in 0.0..1.0)
    }

    @Test
    fun brushPressureControlsStampDiameterAndOpacity() {
        val preset = BrushPreset(diameter = 20f, opacity = 0.8f, spacing = 0.5f)
        val stamps = BrushEngine.renderStroke(
            listOf(
                BrushSample(Vec2(0f, 0f), pressure = 0.25f, timestampMillis = 1),
                BrushSample(Vec2(20f, 0f), pressure = 1f, timestampMillis = 20),
            ),
            preset,
            BrushEngineOptions(smoothPressure = 1f),
        )
        assertEquals(5f, stamps.first().diameter)
        assertEquals(20f, stamps.last().diameter)
        assertEquals(0.2f, stamps.first().opacity, 1e-5f)
        assertEquals(0.8f, stamps.last().opacity, 1e-5f)
    }

    @Test
    fun brushStrokeHonorsStampBudget() {
        assertFailsWith<IllegalArgumentException> {
            BrushEngine.renderStroke(
                listOf(BrushSample(Vec2.Zero), BrushSample(Vec2(100f, 0f))),
                BrushPreset(diameter = 1f, spacing = 0.01f),
                BrushEngineOptions(maxStamps = 2),
            )
        }
    }

    @Test
    fun brushRejectsNonMonotonicSampleTimes() {
        assertFailsWith<IllegalArgumentException> {
            BrushEngine.renderStroke(
                listOf(BrushSample(Vec2.Zero, timestampMillis = 10), BrushSample(Vec2(1f, 0f), timestampMillis = 9)),
                BrushPreset(diameter = 5f),
            )
        }
    }

    @Test
    fun gridPatternReturnsVisibleTilePlacements() {
        val instances = PatternEngine.instances(
            PatternTile(Rect2(0f, 0f, 10f, 10f)),
            Rect2(1f, 1f, 9f, 9f),
        )
        assertEquals(1, instances.size)
        assertEquals(0, instances.single().column)
        assertEquals(0, instances.single().row)
    }

    @Test
    fun brickPatternOffsetsAlternateRows() {
        val instances = PatternEngine.instances(
            PatternTile(
                Rect2(0f, 0f, 10f, 10f),
                repeat = PatternRepeat.BRICK,
                brickAxis = PatternAxis.HORIZONTAL,
                brickOffset = 0.5f,
            ),
            Rect2(0.1f, 0.1f, 20f, 20f),
        )
        val oddRow = instances.first { it.row == 1 && it.column == 0 }
        assertEquals(5f, oddRow.offsetX)
    }

    @Test
    fun mirrorPatternMarksOddRowsAndColumns() {
        val instances = PatternEngine.instances(
            PatternTile(Rect2(0f, 0f, 10f, 10f), repeat = PatternRepeat.MIRROR),
            Rect2(-10.1f, -10.1f, 9.9f, 9.9f),
        )
        assertTrue(instances.any { it.mirrorX })
        assertTrue(instances.any { it.mirrorY })
    }

    @Test
    fun gradientRepeatAndMirrorSpreadAreDeterministic() {
        val spec = GradientSpec(
            GradientGeometry.Linear(GradientPoint(0f, 0f), GradientPoint(100f, 0f)),
            listOf(GradientStop(0f, GradientColor.Black), GradientStop(1f, GradientColor.White)),
            spread = GradientSpread.REPEAT,
        )
        val repeated = GradientEngine.sample(spec, 1.25f)
        assertEquals(0.25f, repeated.red, 1e-4f)
        val mirrored = GradientEngine.sample(spec.copy(spread = GradientSpread.MIRROR), 1.25f)
        assertEquals(0.75f, mirrored.red, 1e-4f)
    }

    @Test
    fun gradientLinearRgbAndOklabReturnFiniteColors() {
        val spec = GradientSpec(
            GradientGeometry.Radial(GradientPoint(0f, 0f), 100f),
            listOf(GradientStop(0f, GradientColor.Red), GradientStop(1f, GradientColor.Blue)),
        )
        val linear = GradientEngine.sample(spec.copy(interpolation = GradientInterpolation.LINEAR_RGB), 0.5f)
        val perceptual = GradientEngine.sample(spec.copy(interpolation = GradientInterpolation.OKLAB), 0.5f)
        assertTrue(listOf(linear.red, linear.green, linear.blue, perceptual.red, perceptual.green, perceptual.blue).all { it.isFinite() })
    }

    @Test
    fun effectsRendererPlansIsolationAndOrderedPasses() {
        val stack = EffectStack(
            listOf(
                MarlinEffect.Blur(radius = 8f),
                MarlinEffect.Opacity(amount = 0.5f),
            ),
        )
        val plan = EffectsRenderer.plan(stack)
        assertEquals(EffectPassKind.ISOLATE, plan.passes.first().kind)
        assertEquals(EffectPassKind.BLUR, plan.passes[1].kind)
        assertEquals(EffectPassKind.OPACITY, plan.passes[2].kind)
        assertEquals(EffectPassKind.COMPOSITE, plan.passes.last().kind)
        assertTrue(plan.requiresOffscreenLayer)
    }

    @Test
    fun effectsRendererReportsBackendFailureAsPartial() {
        val stack = EffectStack(listOf(MarlinEffect.Opacity(amount = 0.5f)))
        val result = EffectsRenderer.execute(stack, EffectPassBackend { false })
        assertTrue(result is EffectRenderResult.Partial)
    }

    @Test
    fun effectsRendererReportsCompletedOnlyWhenBackendAcceptsAllPasses() {
        val stack = EffectStack(listOf(MarlinEffect.Opacity(amount = 0.5f)))
        val result = EffectsRenderer.execute(stack, EffectPassBackend { true })
        assertTrue(result is EffectRenderResult.Completed)
    }


    @Test
    fun singleBrushStampUsesSamplePressure() {
        val stamp = BrushEngine.stamp(
            BrushSample(Vec2.Zero, pressure = 0.4f),
            BrushPreset(diameter = 10f, opacity = 0.5f),
        )
        assertEquals(4f, stamp.diameter)
        assertEquals(0.2f, stamp.opacity, 1e-5f)
    }

}
