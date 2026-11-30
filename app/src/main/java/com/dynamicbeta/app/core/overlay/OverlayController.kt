package com.dynamicbeta.app.core.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.dynamicbeta.app.domain.entity.IslandOrientation
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.LandscapeBehavior
import com.dynamicbeta.app.domain.entity.LandscapeSide
import kotlin.math.roundToInt

class OverlayController(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var composeView: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isAttached = false

    fun detectCenterCutoutWidthDp(): Float {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return 34f
        return runCatching {
            val metrics = windowManager.currentWindowMetrics
            val cutout = metrics.windowInsets.displayCutout ?: return 34f
            val topRect = cutout.boundingRectTop
            if (topRect.width() > 0) {
                val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
                (topRect.width() / density).coerceIn(22f, 96f)
            } else {
                34f
            }
        }.getOrDefault(34f)
    }

    fun attach(
        settings: IslandSettings,
        orientation: IslandOrientation,
        verticalDeltaDp: Float = 0f,
        content: @Composable () -> Unit
    ) {
        if (isAttached && composeView != null) {
            updateLayout(settings, orientation, focusable = false, verticalDeltaDp = verticalDeltaDp)
            return
        }

        val owner = OverlayLifecycleOwner()
        owner.onCreate()

        val view = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent(content)
        }

        val params = buildLayoutParams(settings, orientation, focusable = false, verticalDeltaDp = verticalDeltaDp)
        val added = runCatching {
            windowManager.addView(view, params)
            true
        }.getOrDefault(false)

        if (added) {
            lifecycleOwner = owner
            composeView = view
            layoutParams = params
            isAttached = true
        } else {
            owner.onDestroy()
        }
    }

    fun updateLayout(
        settings: IslandSettings,
        orientation: IslandOrientation,
        focusable: Boolean,
        verticalDeltaDp: Float = 0f
    ) {
        val view = composeView ?: return
        val params = layoutParams ?: return
        if (!isAttached) return

        val (targetGravity, targetX, targetY) = resolvePlacement(settings, orientation, verticalDeltaDp)
        val targetFlags = buildFlags(focusable)
        if (params.gravity != targetGravity ||
            params.x != targetX ||
            params.y != targetY ||
            params.flags != targetFlags
        ) {
            params.gravity = targetGravity
            params.x = targetX
            params.y = targetY
            params.flags = targetFlags
            runCatching { windowManager.updateViewLayout(view, params) }
        }
    }

    fun setVisible(visible: Boolean) {
        val view = composeView ?: return
        val target = if (visible) View.VISIBLE else View.GONE
        if (view.visibility != target) {
            view.visibility = target
        }
    }

    fun detach() {
        val view = composeView
        if (isAttached && view != null) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
        composeView = null
        layoutParams = null
        isAttached = false
    }

    private fun buildLayoutParams(
        settings: IslandSettings,
        orientation: IslandOrientation,
        focusable: Boolean,
        verticalDeltaDp: Float
    ): WindowManager.LayoutParams {
        val (targetGravity, targetX, targetY) = resolvePlacement(settings, orientation, verticalDeltaDp)
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            buildFlags(focusable),
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = targetGravity
            x = targetX
            y = targetY
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun buildFlags(focusable: Boolean): Int {
        val base = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        return if (focusable) {
            base
        } else {
            base or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
    }

    private fun resolvePlacement(
        settings: IslandSettings,
        orientation: IslandOrientation,
        verticalDeltaDp: Float
    ): Triple<Int, Int, Int> {
        val useLandscapeSide = orientation == IslandOrientation.LANDSCAPE &&
            settings.landscapeBehavior == LandscapeBehavior.SIDE
        return if (useLandscapeSide) {
            val sideGravity = if (settings.landscapeSide == LandscapeSide.LEFT) {
                Gravity.TOP or Gravity.START
            } else {
                Gravity.TOP or Gravity.END
            }
            Triple(
                sideGravity,
                dpToPx(settings.landscapeHorizontalOffsetDp),
                dpToPx((settings.landscapeVerticalOffsetDp + verticalDeltaDp).coerceAtLeast(0f))
            )
        } else {
            val baseY = if (settings.notchFlushTop) 0f else settings.portraitVerticalOffsetDp
            Triple(
                Gravity.TOP or Gravity.CENTER_HORIZONTAL,
                dpToPx(settings.portraitHorizontalOffsetDp),
                dpToPx((baseY + verticalDeltaDp).coerceAtLeast(0f))
            )
        }
    }

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        ).roundToInt()
    }
}
