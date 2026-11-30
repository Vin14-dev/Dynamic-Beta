package com.dynamicbeta.app.core.animation

import android.content.Context
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.ui.unit.Dp
import com.dynamicbeta.app.domain.entity.EqualizerRate
import com.dynamicbeta.app.domain.entity.IslandSettings

object IslandAnimationSpecs {

    fun systemAnimatorScale(context: Context): Float =
        UniversalAnimationController.systemAnimatorScale(context)

    fun isReducedEffects(context: Context, settings: IslandSettings): Boolean =
        UniversalAnimationController.isReducedMotion(context, settings)

    fun effectiveSpeed(userSpeed: Float, systemScale: Float): Float =
        UniversalAnimationController.effectiveSpeed(userSpeed, systemScale)

    fun capsuleDpSpec(
        settings: IslandSettings,
        speed: Float,
        reducedMotion: Boolean,
        isExpanding: Boolean = true
    ): AnimationSpec<Dp> {
        val config = UniversalAnimationController.resolveConfigFromValues(
            reducedMotion = reducedMotion || !settings.animationEnabled,
            speed = speed,
            intensity = settings.animationIntensity,
            expandStyle = settings.expandStyle,
            elasticity = settings.elasticity
        )
        return UniversalAnimationController.capsuleMorphDpSpec(config, isExpanding)
    }

    fun pillSlideMillis(speed: Float, reducedMotion: Boolean): Int =
        UniversalAnimationController.resolveConfigFromValues(reducedMotion, speed).showDurationMs

    fun iconCrossfadeMillis(speed: Float, reducedMotion: Boolean): Int =
        UniversalAnimationController.resolveConfigFromValues(reducedMotion, speed).iconTransitionMs

    fun progressSpec(reducedMotion: Boolean): AnimationSpec<Float> =
        UniversalAnimationController.progressFloatSpec(
            UniversalAnimationController.resolveConfigFromValues(reducedMotion)
        )

    fun fadeMillis(speed: Float, reducedMotion: Boolean): Int =
        UniversalAnimationController.resolveConfigFromValues(reducedMotion, speed).contentTransitionMs

    fun equalizerCycleMillis(rate: EqualizerRate): Int =
        UniversalAnimationController.equalizerCycleMillis(rate)
}