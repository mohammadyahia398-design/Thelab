package com.marlin.codelibrary.effects

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class EffectsEngineTest {
    @Test
    fun effectParametersRejectInvalidValues() {
        assertFailsWith<IllegalArgumentException> { MarlinEffect.Blur(radius = -1f) }
        assertFailsWith<IllegalArgumentException> { MarlinEffect.Stroke(color = Color.Black, width = 0f) }
        assertFailsWith<IllegalArgumentException> {
            MarlinEffect.Opacity(amount = 1.1f)
        }
        assertFailsWith<IllegalArgumentException> {
            MarlinEffect.ColorMatrixEffect(values = List(19) { 0f })
        }
        assertFailsWith<IllegalArgumentException> {
            MarlinEffect.Shadow(Color.Black, 0f, Float.NaN, 4f)
        }
    }

    @Test
    fun effectStackOperationsReturnNewStacksAndPreserveOrder() {
        val blur = MarlinEffect.Blur(radius = 8f)
        val stroke = MarlinEffect.Stroke(Color.Black, width = 2f)
        val original = EffectStack().add(blur).add(stroke)

        val moved = original.move(1, 0)
        val replaced = original.replace(0, MarlinEffect.Blur(radius = 3f))
        val removed = original.remove(0)

        assertEquals(listOf(blur, stroke), original.effects)
        assertEquals(listOf(stroke, blur), moved.effects)
        assertEquals(3f, (replaced.effects.first() as MarlinEffect.Blur).radius)
        assertEquals(listOf(stroke), removed.effects)
        assertFailsWith<IllegalArgumentException> { original.move(-1, 0) }
    }

    @Test
    fun effectStackEnforcesMaximumEntryCount() {
        val full = EffectStack(List(64) { MarlinEffect.Blur(radius = it.toFloat()) })
        assertEquals(64, full.effects.size)
        assertFailsWith<IllegalArgumentException> {
            full.add(MarlinEffect.Blur(radius = 1f))
        }
    }

    @Test
    fun disabledAndZeroOpacityEffectsAreExcludedFromActiveStack() {
        val stack = EffectStack(
            listOf(
                MarlinEffect.Blur(radius = 2f, enabled = false),
                MarlinEffect.Shadow(Color.Black, 0f, 0f, 2f, opacity = 0f),
                MarlinEffect.Stroke(Color.Black, 1f),
            ),
        )
        assertEquals(1, stack.enabledEffects().size)
        assertIs<MarlinEffect.Stroke>(stack.enabledEffects().single())
    }

    @Test
    fun effectiveOpacityMultipliesEnabledOpacityEffects() {
        val stack = EffectStack(
            listOf(
                MarlinEffect.Opacity(amount = 0.5f),
                MarlinEffect.Opacity(amount = 0.8f, opacity = 0.5f),
                MarlinEffect.Opacity(amount = 0.1f, enabled = false),
            ),
        )
        assertEquals(0.2f, EffectsEngine.effectiveOpacity(stack), 1e-5f)
        assertEquals(1f, EffectsEngine.effectiveOpacity(EffectStack()))
    }

    @Test
    fun rendererCapabilitiesDoNotClaimUnsupportedEffectsAreRendered() {
        val stack = EffectStack(
            listOf(
                MarlinEffect.Opacity(amount = 0.5f),
                MarlinEffect.ColorMatrixEffect(List(20) { 0f }),
                MarlinEffect.Blur(radius = 4f),
                MarlinEffect.Shadow(Color.Black, 1f, 1f, 3f),
                MarlinEffect.Stroke(Color.Black, 2f),
            ),
        )
        val capabilities = EffectsEngine.validateForCurrentRenderer(stack)

        assertEquals(5, capabilities.size)
        assertTrue(capabilities.filter { it.effectType == "Opacity" || it.effectType == "Color matrix" }
            .all { it.modelSupported && it.rendererSupported })
        assertFalse(capabilities.filter { it.effectType in setOf("Blur", "Shadow", "Stroke") }
            .any { it.rendererSupported })
        assertTrue(capabilities.filter { !it.rendererSupported }.all { !it.note.isNullOrBlank() })
    }

    @Test
    fun stackMoveRequiresBothIndicesToBeValid() {
        val stack = EffectStack(listOf(MarlinEffect.Blur(1f), MarlinEffect.Blur(2f)))
        assertFailsWith<IllegalArgumentException> { stack.move(0, 2) }
        assertFailsWith<IllegalArgumentException> { stack.move(2, 0) }
    }
}
