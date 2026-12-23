package com.sudhanshu.musicpaglu.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import com.sudhanshu.musicpaglu.AppIcon
import com.sudhanshu.musicpaglu.R

/**
 * The splash's logo animation, drawn by the app itself using the user's chosen
 * launcher icon and harmonized background color.
 */
class LaunchLogoView(context: Context, private val dark: Boolean) : View(context) {
    private val chosenIcon: AppIcon = AppIcon.current(context)
    private val bgColor: Int = chosenIcon.splashBackgroundColor(dark)
    private val logo: Drawable? =
        runCatching { context.getDrawable(chosenIcon.iconRes)?.mutate() }.getOrNull()
            ?: context.getDrawable(if (dark) R.drawable.splash_logo else R.drawable.splash_logo_light)?.mutate()
    private val clipRect = RectF()
    private val clipPath = Path()
    private var attachedAt = 0L

    private var shownAt = 0L
    private var startedAt = 0L
    private var leaving = false

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        attachedAt = SystemClock.uptimeMillis()
        postOnAnimation(::checkReady)
    }

    fun begin() {
        if (shownAt != 0L) return
        shownAt = SystemClock.uptimeMillis()
        logo?.alpha = 0
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(bgColor)
        if (shownAt == 0L) return
        val now = SystemClock.uptimeMillis()
        val fade = ((now - shownAt) / FADE_IN_MS.toFloat()).coerceIn(0f, 1f)
        logo?.alpha = (255 * fade).toInt()
        if (fade < 1f) {
            postInvalidateOnAnimation()
        } else if (startedAt == 0L) {
            startedAt = now
            (logo as? Animatable)?.start()
        }
        val half = (LOGO_DP * resources.displayMetrics.density / 2f).toInt()
        val cx = width / 2
        val cy = height / 2
        logo?.let {
            val box = Rect(cx - half, cy - half, cx + half, cy + half)
            clipRect.set(box)
            val corner = LOGO_CORNER_DP * resources.displayMetrics.density
            clipPath.reset()
            clipPath.addRoundRect(clipRect, corner, corner, Path.Direction.CW)
            val save = canvas.save()
            canvas.clipPath(clipPath)
            it.bounds = box
            it.draw(canvas)
            canvas.restoreToCount(save)
        }
    }

    private fun checkReady() {
        if (leaving || !isAttachedToWindow) return
        if (startedAt == 0L) {
            if (shownAt == 0L && SystemClock.uptimeMillis() - attachedAt > SPLASH_WAIT_MS) begin()
            postOnAnimation(::checkReady)
            return
        }
        val shown = SystemClock.uptimeMillis() - startedAt
        val ready = LaunchGate.open && shown >= LaunchGate.ANIMATION_MS
        if (!ready && shown < LaunchGate.MAX_HOLD_MS) {
            postOnAnimation(::checkReady)
            return
        }
        leaving = true
        val root = parent as? ViewGroup ?: return
        LaunchWipeView(context, dark).runOver(root, null) { root.removeView(this) }
    }

    private companion object {
        const val LOGO_DP = 112f
        const val LOGO_CORNER_DP = 26f
        const val FADE_IN_MS = 200L
        const val SPLASH_WAIT_MS = 3_000L
    }
}
