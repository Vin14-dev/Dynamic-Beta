package com.dynamicbeta.app.presentation.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import com.dynamicbeta.app.core.animation.UniversalAnimationController
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val OpeningBackground = Color(0xFF000000)
private val OpeningPillSurface = Color(0xFF151519)
private val OpeningWhite = Color(0xFFFFFFFF)

@Composable
fun OpeningAnimationOverlay(
    visible: Boolean,
    reducedMotion: Boolean,
    onAnimationComplete: () -> Unit
) {
    var contentVisible by remember { mutableStateOf(visible) }

    val dotScale = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val pillExpand = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val outlineAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val logoElements = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val settleScale = remember { Animatable(1f) }
    val textAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val textOffsetY = remember { Animatable(if (reducedMotion) 0f else 12f) }

    LaunchedEffect(visible, reducedMotion) {
        if (!visible) return@LaunchedEffect
        contentVisible = true

        if (reducedMotion) {
            dotScale.snapTo(1f)
            pillExpand.snapTo(1f)
            outlineAlpha.snapTo(1f)
            logoElements.snapTo(1f)
            settleScale.snapTo(1f)
            textAlpha.snapTo(1f)
            textOffsetY.snapTo(0f)
            delay(360L)
            contentVisible = false
            delay(180L)
            onAnimationComplete()
            return@LaunchedEffect
        }

        dotScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = UniversalAnimationController.DEFAULT_COLLAPSE_MS,
                easing = UniversalAnimationController.FluidOutEasing
            )
        )

        val phase2Expand = launch {
            pillExpand.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = UniversalAnimationController.DEFAULT_SHOW_MS,
                    easing = UniversalAnimationController.FluidOutEasing
                )
            )
        }
        val phase2Outline = launch {
            outlineAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = UniversalAnimationController.DEFAULT_SHOW_MS,
                    easing = UniversalAnimationController.FluidOutEasing
                )
            )
        }
        phase2Expand.join()
        phase2Outline.join()

        logoElements.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = UniversalAnimationController.DEFAULT_EXPAND_MS,
                easing = UniversalAnimationController.FluidOutEasing
            )
        )

        val phase4Spring = launch {
            settleScale.snapTo(0.96f)
            settleScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        val phase4TextAlpha = launch {
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = UniversalAnimationController.DEFAULT_SHOW_MS,
                    easing = UniversalAnimationController.StandardEasing
                )
            )
        }
        val phase4TextSlide = launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        phase4Spring.join()
        phase4TextAlpha.join()
        phase4TextSlide.join()

        delay(120L)
        contentVisible = false
        delay(UniversalAnimationController.DEFAULT_HIDE_MS.toLong())
        onAnimationComplete()
    }

    AnimatedVisibility(
        visible = contentVisible && visible,
        exit = fadeOut(
            animationSpec = tween(
                durationMillis = UniversalAnimationController.DEFAULT_HIDE_MS,
                easing = UniversalAnimationController.SmoothCollapseEasing
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OpeningBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                DynamicBetaAnimatedMark(
                    width = 212.dp,
                    height = 60.dp,
                    dotScale = dotScale.value,
                    pillExpand = pillExpand.value,
                    outlineAlpha = outlineAlpha.value,
                    logoElements = logoElements.value,
                    modifier = Modifier.graphicsLayer {
                        scaleX = settleScale.value
                        scaleY = settleScale.value
                    }
                )
                Spacer(modifier = Modifier.height(26.dp))
                Text(
                    text = "DYNAMIC BETA",
                    color = OpeningWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 4.2.sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = textAlpha.value
                        translationY = textOffsetY.value
                    }
                )
            }
        }
    }
}

@Composable
fun DynamicBetaLogo(
    width: Dp = 152.dp,
    height: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    DynamicBetaAnimatedMark(
        width = width,
        height = height,
        dotScale = 1f,
        pillExpand = 1f,
        outlineAlpha = 1f,
        logoElements = 1f,
        modifier = modifier
    )
}

@Composable
private fun DynamicBetaAnimatedMark(
    width: Dp,
    height: Dp,
    dotScale: Float,
    pillExpand: Float,
    outlineAlpha: Float,
    logoElements: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val strokePx = (size.height * 0.055f).coerceIn(2.dp.toPx(), 4.dp.toPx())
        val pillHeight = size.height - strokePx
        val finalRightCircleDia = pillHeight
        val finalGap = size.height * 0.20f
        val finalMainPillWidth = (size.width - finalRightCircleDia - finalGap - strokePx).coerceAtLeast(pillHeight * 2.1f)
        val totalFinalWidth = finalMainPillWidth + finalGap + finalRightCircleDia
        val finalStartX = (size.width - totalFinalWidth) / 2f
        val centerY = size.height / 2f
        val centerX = size.width / 2f

        val dotDia = pillHeight * 0.34f * dotScale.coerceIn(0f, 1f)
        val currentPillWidth = lerpFloat(dotDia, finalMainPillWidth, pillExpand.coerceIn(0f, 1f))
        val currentPillHeight = lerpFloat(dotDia, pillHeight, pillExpand.coerceIn(0f, 1f))

        val pillCenterX = lerpFloat(centerX, finalStartX + (finalMainPillWidth / 2f), logoElements.coerceIn(0f, 1f))
        val pillLeft = pillCenterX - (currentPillWidth / 2f)
        val pillTop = centerY - (currentPillHeight / 2f)
        val corner = currentPillHeight / 2f

        if (dotScale > 0.01f) {
            val fillBlend = pillExpand.coerceIn(0f, 1f)
            val fillColor = Color(
                red = lerpFloat(1f, OpeningPillSurface.red, fillBlend),
                green = lerpFloat(1f, OpeningPillSurface.green, fillBlend),
                blue = lerpFloat(1f, OpeningPillSurface.blue, fillBlend),
                alpha = 1f
            )
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(pillLeft, pillTop),
                size = Size(currentPillWidth, currentPillHeight),
                cornerRadius = CornerRadius(corner, corner)
            )
        }

        if (outlineAlpha > 0.01f) {
            drawRoundRect(
                color = OpeningWhite.copy(alpha = outlineAlpha.coerceIn(0f, 1f)),
                topLeft = Offset(pillLeft, pillTop),
                size = Size(currentPillWidth, currentPillHeight),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = strokePx)
            )
        }

        if (logoElements > 0.01f) {
            val innerInset = strokePx * 1.45f
            val finalEyeRadius = ((pillHeight / 2f) - innerInset).coerceAtLeast(2f)
            val eyeRadius = finalEyeRadius * logoElements.coerceIn(0f, 1f)
            val eyeCenterX = lerpFloat(
                pillCenterX,
                pillLeft + innerInset + finalEyeRadius,
                logoElements.coerceIn(0f, 1f)
            )
            drawCircle(
                color = OpeningWhite.copy(alpha = logoElements.coerceIn(0f, 1f)),
                radius = eyeRadius,
                center = Offset(eyeCenterX, centerY)
            )

            val rightRadius = (finalRightCircleDia / 2f) * logoElements.coerceIn(0f, 1f)
            val finalRightCenterX = finalStartX + finalMainPillWidth + finalGap + (finalRightCircleDia / 2f)
            val startRightCenterX = pillLeft + currentPillWidth - (finalRightCircleDia * 0.25f)
            val rightCenterX = lerpFloat(startRightCenterX, finalRightCenterX, logoElements.coerceIn(0f, 1f))
            val rightAlpha = logoElements.coerceIn(0f, 1f)

            drawCircle(
                color = OpeningPillSurface.copy(alpha = rightAlpha),
                radius = rightRadius,
                center = Offset(rightCenterX, centerY)
            )
            drawCircle(
                color = OpeningWhite.copy(alpha = rightAlpha),
                radius = rightRadius,
                center = Offset(rightCenterX, centerY),
                style = Stroke(width = strokePx)
            )
        }
    }
}

private fun lerpFloat(start: Float, end: Float, fraction: Float): Float {
    return start + ((end - start) * fraction)
}
