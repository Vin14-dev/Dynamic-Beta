package com.dynamicbeta.app.core.animation

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.dynamicbeta.app.domain.entity.Elasticity
import com.dynamicbeta.app.domain.entity.EqualizerRate
import com.dynamicbeta.app.domain.entity.ExpandStyle
import com.dynamicbeta.app.domain.entity.IslandSettings

data class AnimationConfig(
    val reducedMotion: Boolean,
    val speedMultiplier: Float,
    val intensity: Float,
    val expandStyle: ExpandStyle,
    val elasticity: Elasticity,
    val showDurationMs: Int,
    val expandDurationMs: Int,
    val collapseDurationMs: Int,
    val hideDurationMs: Int,
    val contentTransitionMs: Int,
    val multiPillRepositionMs: Int,
    val iconTransitionMs: Int
)

object UniversalAnimationController {

    const val DEFAULT_SHOW_MS = 380
    const val DEFAULT_EXPAND_MS = 340
    const val DEFAULT_COLLAPSE_MS = 290
    const val DEFAULT_HIDE_MS = 280
    const val DEFAULT_CONTENT_TRANSITION_MS = 210
    const val DEFAULT_MULTI_PILL_REPOSITION_MS = 340
    const val DEFAULT_ICON_TRANSITION_MS = 195

    val FluidOutEasing: Easing = CubicBezierEasing(0.20f, 0.88f, 0.24f, 1.0f)
    val SmoothCollapseEasing: Easing = CubicBezierEasing(0.32f, 0.0f, 0.20f, 1.0f)
    val StandardEasing: Easing = FastOutSlowInEasing

    fun systemAnimatorScale(context: Context): Float {
        return runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            )
        }.getOrDefault(1.0f)
    }

    fun isReducedMotion(context: Context, settings: IslandSettings): Boolean {
        if (!settings.animationEnabled) return true
        if (settings.reduceEffects) return true
        if (settings.expandStyle == ExpandStyle.NONE) return true
        if (systemAnimatorScale(context) <= 0.05f) return true
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        return pm?.isPowerSaveMode == true
    }

    fun effectiveSpeed(userSpeed: Float, systemScale: Float): Float {
        if (systemScale <= 0.05f) return 4.0f
        return (userSpeed / systemScale).coerceIn(0.45f, 3.5f)
    }

    fun resolveConfig(
        context: Context,
        settings: IslandSettings
    ): AnimationConfig {
        val sysScale = systemAnimatorScale(context)
        val reduced = isReducedMotion(context, settings)
        val speed = effectiveSpeed(settings.animationSpeed, sysScale)
        return resolveConfigFromValues(
            reducedMotion = reduced,
            speed = speed,
            intensity = settings.animationIntensity.coerceIn(0.4f, 1.5f),
            expandStyle = settings.expandStyle,
            elasticity = settings.elasticity
        )
    }

    fun resolveConfigFromValues(
        reducedMotion: Boolean,
        speed: Float = 1.0f,
        intensity: Float = 1.0f,
        expandStyle: ExpandStyle = ExpandStyle.SPRING,
        elasticity: Elasticity = Elasticity.MEDIUM
    ): AnimationConfig {
        if (reducedMotion || expandStyle == ExpandStyle.NONE) {
            return AnimationConfig(
                reducedMotion = true,
                speedMultiplier = speed,
                intensity = intensity,
                expandStyle = expandStyle,
                elasticity = elasticity,
                showDurationMs = 1,
                expandDurationMs = 1,
                collapseDurationMs = 1,
                hideDurationMs = 1,
                contentTransitionMs = 1,
                multiPillRepositionMs = 1,
                iconTransitionMs = 1
            )
        }
        val safeSpeed = speed.coerceIn(0.45f, 3.5f)
        return AnimationConfig(
            reducedMotion = false,
            speedMultiplier = safeSpeed,
            intensity = intensity.coerceIn(0.4f, 1.5f),
            expandStyle = expandStyle,
            elasticity = elasticity,
            showDurationMs = (DEFAULT_SHOW_MS / safeSpeed).toInt().coerceIn(160, 560),
            expandDurationMs = (DEFAULT_EXPAND_MS / safeSpeed).toInt().coerceIn(140, 520),
            collapseDurationMs = (DEFAULT_COLLAPSE_MS / safeSpeed).toInt().coerceIn(120, 440),
            hideDurationMs = (DEFAULT_HIDE_MS / safeSpeed).toInt().coerceIn(120, 420),
            contentTransitionMs = (DEFAULT_CONTENT_TRANSITION_MS / safeSpeed).toInt().coerceIn(90, 320),
            multiPillRepositionMs = (DEFAULT_MULTI_PILL_REPOSITION_MS / safeSpeed).toInt().coerceIn(140, 500),
            iconTransitionMs = (DEFAULT_ICON_TRANSITION_MS / safeSpeed).toInt().coerceIn(85, 300)
        )
    }

    fun capsuleMorphDpSpec(
        config: AnimationConfig,
        isExpanding: Boolean
    ): AnimationSpec<Dp> {
        if (config.reducedMotion) return tween(durationMillis = 1)
        if (config.expandStyle == ExpandStyle.SMOOTH) {
            return if (isExpanding) {
                tween(durationMillis = config.expandDurationMs, easing = FluidOutEasing)
            } else {
                tween(durationMillis = config.collapseDurationMs, easing = SmoothCollapseEasing)
            }
        }
        val baseDamping = when (config.elasticity) {
            Elasticity.NONE -> Spring.DampingRatioNoBouncy
            Elasticity.LIGHT -> 0.88f
            Elasticity.MEDIUM -> 0.82f
            Elasticity.STRONG -> 0.74f
        }
        val damping = if (isExpanding) {
            (baseDamping - ((config.intensity - 1f) * 0.08f)).coerceIn(0.68f, 1.0f)
        } else {
            (baseDamping + 0.08f).coerceIn(0.84f, 1.0f)
        }
        val baseStiffness = if (isExpanding) 390f else 480f
        return spring(
            dampingRatio = damping,
            stiffness = (baseStiffness * config.speedMultiplier).coerceIn(180f, 1500f)
        )
    }

    fun multiPillRepositionDpSpec(config: AnimationConfig): AnimationSpec<Dp> {
        if (config.reducedMotion) return tween(durationMillis = 1)
        if (config.expandStyle == ExpandStyle.SMOOTH) {
            return tween(durationMillis = config.multiPillRepositionMs, easing = FluidOutEasing)
        }
        return spring(
            dampingRatio = 0.85f,
            stiffness = (410f * config.speedMultiplier).coerceIn(200f, 1400f)
        )
    }

    fun controlledSpringFloatSpec(
        config: AnimationConfig,
        isEntering: Boolean = true
    ): AnimationSpec<Float> {
        if (config.reducedMotion) return tween(durationMillis = 1)
        return spring(
            dampingRatio = if (isEntering) 0.82f else 0.90f,
            stiffness = (420f * config.speedMultiplier).coerceIn(200f, 1400f)
        )
    }

    fun progressFloatSpec(config: AnimationConfig): AnimationSpec<Float> {
        if (config.reducedMotion) return tween(durationMillis = 1)
        return tween(durationMillis = config.contentTransitionMs, easing = StandardEasing)
    }

    fun mainActivityContentTransform(config: AnimationConfig): ContentTransform {
        if (config.reducedMotion) {
            return fadeIn(tween(1)).togetherWith(fadeOut(tween(1)))
        }
        val enterFade = fadeIn(animationSpec = tween(durationMillis = config.contentTransitionMs, easing = FluidOutEasing))
        val enterScale = scaleIn(
            initialScale = 0.93f,
            animationSpec = tween(durationMillis = config.expandDurationMs, easing = FluidOutEasing)
        )
        val exitMs = (config.contentTransitionMs * 0.78f).toInt().coerceAtLeast(70)
        val exitFade = fadeOut(animationSpec = tween(durationMillis = exitMs, easing = SmoothCollapseEasing))
        val exitScale = scaleOut(
            targetScale = 0.95f,
            animationSpec = tween(durationMillis = config.collapseDurationMs, easing = SmoothCollapseEasing)
        )
        return ContentTransform(
            targetContentEnter = enterFade + enterScale,
            initialContentExit = exitFade + exitScale,
            sizeTransform = SizeTransform(clip = false)
        )
    }

    fun pillPromotionTransform(config: AnimationConfig): ContentTransform {
        if (config.reducedMotion) {
            return fadeIn(tween(1)).togetherWith(fadeOut(tween(1)))
        }
        val enter = fadeIn(tween(config.contentTransitionMs, easing = FluidOutEasing)) +
            scaleIn(initialScale = 0.80f, animationSpec = tween(config.multiPillRepositionMs, easing = FluidOutEasing))
        val exit = fadeOut(tween((config.hideDurationMs * 0.75f).toInt().coerceAtLeast(65), easing = SmoothCollapseEasing)) +
            scaleOut(targetScale = 0.82f, animationSpec = tween(config.hideDurationMs, easing = SmoothCollapseEasing))
        return enter.togetherWith(exit)
    }

    fun iconTransitionTransform(config: AnimationConfig): ContentTransform {
        if (config.reducedMotion) {
            return fadeIn(tween(1)).togetherWith(fadeOut(tween(1)))
        }
        val enter = fadeIn(tween(config.iconTransitionMs, easing = FluidOutEasing)) +
            scaleIn(initialScale = 0.84f, animationSpec = tween(config.iconTransitionMs, easing = FluidOutEasing))
        val exit = fadeOut(tween((config.iconTransitionMs * 0.8f).toInt().coerceAtLeast(60), easing = SmoothCollapseEasing)) +
            scaleOut(targetScale = 0.86f, animationSpec = tween(config.iconTransitionMs, easing = SmoothCollapseEasing))
        return enter.togetherWith(exit)
    }

    fun artworkCrossfadeTransform(config: AnimationConfig): ContentTransform {
        if (config.reducedMotion) {
            return fadeIn(tween(1)).togetherWith(fadeOut(tween(1)))
        }
        val enter = fadeIn(tween(config.contentTransitionMs, easing = FluidOutEasing)) +
            scaleIn(initialScale = 0.94f, animationSpec = tween(config.contentTransitionMs, easing = FluidOutEasing))
        val exit = fadeOut(tween((config.contentTransitionMs * 0.75f).toInt().coerceAtLeast(60), easing = SmoothCollapseEasing))
        return enter.togetherWith(exit)
    }

    fun leftPillEnter(config: AnimationConfig, pillAnimationEnabled: Boolean): EnterTransition {
        if (config.reducedMotion || !pillAnimationEnabled) return fadeIn(tween(1))
        val slideSpec = tween<IntOffset>(durationMillis = config.showDurationMs, easing = FluidOutEasing)
        return slideInHorizontally(animationSpec = slideSpec) { fullWidth -> (fullWidth * 0.65f).toInt() } +
            fadeIn(tween(durationMillis = config.contentTransitionMs, easing = FluidOutEasing)) +
            scaleIn(initialScale = 0.74f, animationSpec = tween(durationMillis = config.showDurationMs, easing = FluidOutEasing))
    }

    fun leftPillExit(config: AnimationConfig, pillAnimationEnabled: Boolean): ExitTransition {
        if (config.reducedMotion || !pillAnimationEnabled) return fadeOut(tween(1))
        val slideSpec = tween<IntOffset>(durationMillis = config.hideDurationMs, easing = SmoothCollapseEasing)
        return slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> (fullWidth * 0.55f).toInt() } +
            fadeOut(tween(durationMillis = config.hideDurationMs, easing = SmoothCollapseEasing)) +
            scaleOut(targetScale = 0.74f, animationSpec = tween(durationMillis = config.hideDurationMs, easing = SmoothCollapseEasing))
    }

    fun rightPillEnter(config: AnimationConfig, pillAnimationEnabled: Boolean): EnterTransition {
        if (config.reducedMotion || !pillAnimationEnabled) return fadeIn(tween(1))
        val slideSpec = tween<IntOffset>(durationMillis = config.showDurationMs, easing = FluidOutEasing)
        return slideInHorizontally(animationSpec = slideSpec) { fullWidth -> -(fullWidth * 0.65f).toInt() } +
            fadeIn(tween(durationMillis = config.contentTransitionMs, easing = FluidOutEasing)) +
            scaleIn(initialScale = 0.74f, animationSpec = tween(durationMillis = config.showDurationMs, easing = FluidOutEasing))
    }

    fun rightPillExit(config: AnimationConfig, pillAnimationEnabled: Boolean): ExitTransition {
        if (config.reducedMotion || !pillAnimationEnabled) return fadeOut(tween(1))
        val slideSpec = tween<IntOffset>(durationMillis = config.hideDurationMs, easing = SmoothCollapseEasing)
        return slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> -(fullWidth * 0.55f).toInt() } +
            fadeOut(tween(durationMillis = config.hideDurationMs, easing = SmoothCollapseEasing)) +
            scaleOut(targetScale = 0.74f, animationSpec = tween(durationMillis = config.hideDurationMs, easing = SmoothCollapseEasing))
    }

    fun equalizerCycleMillis(rate: EqualizerRate): Int {
        return when (rate) {
            EqualizerRate.FPS_30 -> 680
            EqualizerRate.FPS_60 -> 480
            EqualizerRate.SCREEN_RATE -> 380
        }
    }
}