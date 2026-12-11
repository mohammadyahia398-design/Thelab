package com.marlin.codelibrary.effects

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix

enum class EffectBlendMode { NORMAL, MULTIPLY, SCREEN, OVERLAY, DARKEN, LIGHTEN, ADD, DIFFERENCE }

enum class StrokeAlignment { INSIDE, CENTER, OUTSIDE }

sealed interface MarlinEffect {
    val enabled: Boolean
    val opacity: Float
    val blendMode: EffectBlendMode

    data class Blur(
        val radius: Float,
        override val enabled: Boolean = true,
        override val opacity: Float = 1f,
        override val blendMode: EffectBlendMode = EffectBlendMode.NORMAL,
    ) : MarlinEffect {
        init { require(radius.isFinite() && radius >= 0f); validateOpacity(opacity) }
    }

    data class Shadow(
        val color: Color,
        val offsetX: Float,
        val offsetY: Float,
        val blurRadius: Float,
        val spread: Float = 0f,
        override val enabled: Boolean = true,
        override val opacity: Float = 1f,
        override val blendMode: EffectBlendMode = EffectBlendMode.NORMAL,
    ) : MarlinEffect {
        init {
            require(listOf(offsetX, offsetY, blurRadius, spread).all { it.isFinite() })
            require(blurRadius >= 0f)
            validateOpacity(opacity)
        }
    }

    data class Stroke(
        val color: Color,
        val width: Float,
        val alignment: StrokeAlignment = StrokeAlignment.CENTER,
        override val enabled: Boolean = true,
        override val opacity: Float = 1f,
        override val blendMode: EffectBlendMode = EffectBlendMode.NORMAL,
    ) : MarlinEffect {
        init { require(width.isFinite() && width > 0f); validateOpacity(opacity) }
    }

    data class ColorMatrixEffect(
        val values: List<Float>,
        override val enabled: Boolean = true,
        override val opacity: Float = 1f,
        override val blendMode: EffectBlendMode = EffectBlendMode.NORMAL,
    ) : MarlinEffect {
        init { require(values.size == 20 && values.all { it.isFinite() }); validateOpacity(opacity) }
    }

    data class Opacity(
        val amount: Float,
        override val enabled: Boolean = true,
        override val opacity: Float = 1f,
        override val blendMode: EffectBlendMode = EffectBlendMode.NORMAL,
    ) : MarlinEffect {
        init { validateOpacity(amount); validateOpacity(opacity) }
    }
}

private fun validateOpacity(value: Float) {
    require(value.isFinite() && value in 0f..1f)
}

@Immutable
data class EffectStack(val effects: List<MarlinEffect> = emptyList()) {
    init { require(effects.size <= 64) { "An effect stack is limited to 64 entries." } }

    fun enabledEffects(): List<MarlinEffect> = effects.filter { it.enabled && it.opacity > 0f }
    fun add(effect: MarlinEffect): EffectStack = copy(effects = effects + effect)
    fun replace(index: Int, effect: MarlinEffect): EffectStack =
        copy(effects = effects.toMutableList().also { it[index] = effect })
    fun remove(index: Int): EffectStack =
        copy(effects = effects.toMutableList().also { it.removeAt(index) })
    fun move(from: Int, to: Int): EffectStack {
        require(from in effects.indices && to in effects.indices)
        val next = effects.toMutableList()
        val item = next.removeAt(from)
        next.add(to, item)
        return copy(effects = next)
    }
}

data class EffectCapability(
    val effectType: String,
    val modelSupported: Boolean,
    val rendererSupported: Boolean,
    val note: String? = null,
)

object EffectsEngine {
    fun colorFilter(effect: MarlinEffect.ColorMatrixEffect): ColorFilter =
        ColorFilter.colorMatrix(ColorMatrix(effect.values.toFloatArray()))

    fun effectiveOpacity(stack: EffectStack): Float =
        stack.enabledEffects().filterIsInstance<MarlinEffect.Opacity>()
            .fold(1f) { value, effect -> value * effect.amount * effect.opacity }

    /** Current renderer support is explicit; modeled does not mean rendered. */
    fun validateForCurrentRenderer(stack: EffectStack): List<EffectCapability> =
        stack.enabledEffects().map { effect ->
            when (effect) {
                is MarlinEffect.Opacity -> EffectCapability("Opacity", true, true)
                is MarlinEffect.ColorMatrixEffect -> EffectCapability("Color matrix", true, true)
                is MarlinEffect.Blur -> EffectCapability("Blur", true, false, "Needs an offscreen render-effect pass.")
                is MarlinEffect.Shadow -> EffectCapability("Shadow", true, false, "Needs shape-aware shadow and spread rendering.")
                is MarlinEffect.Stroke -> EffectCapability("Stroke", true, false, "Needs geometry-aware inside/center/outside expansion.")
            }
        }
}
