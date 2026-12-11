package com.marlin.codelibrary.effectsrenderer

import com.marlin.codelibrary.effects.EffectBlendMode
import com.marlin.codelibrary.effects.EffectStack
import com.marlin.codelibrary.effects.EffectsEngine
import com.marlin.codelibrary.effects.MarlinEffect

enum class EffectPassKind { ISOLATE, BLUR, SHADOW, STROKE, COLOR_MATRIX, OPACITY, BLEND, COMPOSITE }

data class EffectRenderPass(
    val kind: EffectPassKind,
    val effect: MarlinEffect? = null,
    val blendMode: EffectBlendMode = EffectBlendMode.NORMAL,
    val requiresOffscreenLayer: Boolean = false,
)

data class EffectRenderPlan(
    val passes: List<EffectRenderPass>,
    val unsupportedEffects: List<String>,
    val requiresOffscreenLayer: Boolean,
)

sealed interface EffectRenderResult {
    data class Completed(val appliedPasses: Int) : EffectRenderResult
    data class Partial(val appliedPasses: Int, val unsupported: List<String>) : EffectRenderResult
    data class Failed(val message: String) : EffectRenderResult
}

/** Platform adapter executes the pass plan using Compose, Canvas or a GPU backend. */
fun interface EffectPassBackend {
    fun execute(pass: EffectRenderPass): Boolean
}

object EffectsRenderer {
    fun plan(stack: EffectStack): EffectRenderPlan {
        val passes = mutableListOf<EffectRenderPass>()
        val unsupported = mutableListOf<String>()
        val enabled = stack.enabledEffects()
        val needsIsolation = enabled.any {
            it is MarlinEffect.Blur || it is MarlinEffect.Shadow ||
                it.blendMode != EffectBlendMode.NORMAL
        }
        if (needsIsolation) passes += EffectRenderPass(EffectPassKind.ISOLATE, requiresOffscreenLayer = true)
        enabled.forEach { effect ->
            val kind = when (effect) {
                is MarlinEffect.Blur -> EffectPassKind.BLUR
                is MarlinEffect.Shadow -> EffectPassKind.SHADOW
                is MarlinEffect.Stroke -> EffectPassKind.STROKE
                is MarlinEffect.ColorMatrixEffect -> EffectPassKind.COLOR_MATRIX
                is MarlinEffect.Opacity -> EffectPassKind.OPACITY
            }
            if (effect is MarlinEffect.Blur || effect is MarlinEffect.Shadow || effect is MarlinEffect.Stroke) {
                unsupported += kind.name
            }
            passes += EffectRenderPass(
                kind, effect, effect.blendMode,
                requiresOffscreenLayer = effect.blendMode != EffectBlendMode.NORMAL ||
                    effect is MarlinEffect.Blur || effect is MarlinEffect.Shadow,
            )
        }
        if (needsIsolation) passes += EffectRenderPass(EffectPassKind.COMPOSITE)
        return EffectRenderPlan(passes, unsupported.distinct(), needsIsolation)
    }

    fun execute(stack: EffectStack, backend: EffectPassBackend): EffectRenderResult {
        val plan = plan(stack)
        var applied = 0
        for (pass in plan.passes) {
            val success = try { backend.execute(pass) } catch (failure: Exception) {
                return EffectRenderResult.Failed(failure.message?.take(240) ?: "Effect backend failed.")
            }
            if (!success) {
                val label = pass.kind.name
                return EffectRenderResult.Partial(applied, (plan.unsupportedEffects + label).distinct())
            }
            applied++
        }
        val modeledButNotBackendVerified = EffectsEngine.validateForCurrentRenderer(stack)
            .filterNot { it.rendererSupported }
            .map { it.effectType }
        return if (modeledButNotBackendVerified.isEmpty()) {
            EffectRenderResult.Completed(applied)
        } else {
            EffectRenderResult.Partial(applied, modeledButNotBackendVerified)
        }
    }
}
