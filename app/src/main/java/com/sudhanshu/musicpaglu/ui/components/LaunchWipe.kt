package com.sudhanshu.musicpaglu.ui.components

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.SurfaceControl
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.animation.LinearInterpolator
import com.sudhanshu.musicpaglu.R
import com.sudhanshu.musicpaglu.data.settings.AppSettings
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Single continuous 2-beat Splash-to-Home logo morph transition (Mochy-style):
 *
 * Uses the exact same clean `P` vector mark (`splash_logo_lit` / `splash_logo_lit_light`)
 * as Android's system splash — NEVER switching to a rounded-square launcher icon —
 * and matches the system splash icon's exact pixel bounds on handover so there is
 * zero double-logo pop.
 *
 * Motion choreography (~1350ms total, slow & continuous):
 * 1. Beat 1 (0% -> 26%, ~350ms): The `P` logo gently lifts upward in the center with
 *    a soft organic breath so the user clearly sees it rise before gliding.
 * 2. Beat 2 (26% -> 100%, ~1000ms): The `P` logo glides slowly and smoothly along a
 *    graceful curve up and leftward directly into [HomeStickyLogo]'s exact slot while
 *    shrinking smoothly and crossfading seamlessly into [HomeStickyLogo] at the end.
 */
class LaunchWipeView(context: Context, private val dark: Boolean = true) : View(context) {
    private val bgColor: Int = if (dark) Color.BLACK else Color.WHITE
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
    private val logo: Drawable? = context.getDrawable(
        if (dark) R.drawable.splash_logo_lit else R.drawable.splash_logo_lit_light,
    )?.mutate()

    private val startRect = RectF()
    private val targetRect = RectF()
    private val drawRectF = RectF()
    private val drawRect = Rect()
    private val rootWindowOrigin = IntArray(2)

    private var rawProgress = 0f
    private var reducedMotion = false
    private var animator: ValueAnimator? = null

    /** Off while the system splash's own icon surface is still visible on top. */
    private var drawsLogo = true
    private var onFirstDraw: (() -> Unit)? = null

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val density = resources.displayMetrics.density
        if (startRect.isEmpty) {
            centreLogoOn(width / 2, height / 2, DEFAULT_SPLASH_ICON_DP * density)
        }

        if (reducedMotion) {
            val alpha = (1f - easeOutCubic(rawProgress)).coerceIn(0f, 1f)
            bgPaint.alpha = (alpha * 255f).roundToInt()
            canvas.drawRect(0f, 0f, w, h, bgPaint)
            if (drawsLogo && alpha > 0.01f) {
                drawLogo(canvas, startRect, (alpha * 255f).roundToInt())
            }
            firstDrawn()
            return
        }

        // Backdrop holds during Beat 1 so the upward lift is crisp, then dissolves
        // gently across Beat 2 to reveal Home smoothly underneath.
        val bgT = ((rawProgress - BACKDROP_FADE_START) / (BACKDROP_FADE_END - BACKDROP_FADE_START))
            .coerceIn(0f, 1f)
        val bgFade = (1f - easeInOutCubic(bgT)).pow(1.2f)
        if (bgFade > 0.004f) {
            bgPaint.alpha = (bgFade * 255f).roundToInt()
            canvas.drawRect(0f, 0f, w, h, bgPaint)
        }

        if (drawsLogo) {
            resolveTargetRect(density)
            val startCx = startRect.centerX()
            val startCy = startRect.centerY()
            val startSize = startRect.width()
            val liftedCy = startCy - BEAT1_LIFT_DP * density

            val targetCx = targetRect.centerX()
            val targetCy = targetRect.centerY()
            val targetSize = targetRect.width()

            val cx: Float
            val cy: Float
            val curSize: Float

            if (rawProgress <= BEAT1_END) {
                // Beat 1: calm, clearly visible upward lift in center with gentle breath.
                val t1 = easeOutCubic((rawProgress / BEAT1_END).coerceIn(0f, 1f))
                cx = startCx
                cy = lerp(startCy, liftedCy, t1)
                curSize = startSize * (1f + 0.045f * t1)
            } else {
                // Beat 2: curved glide lands cleanly at targetRect by FLIGHT_END so handover
                // crossfades while stationary with zero premature home-logo flicker.
                val t2 = easeInOutCubic(((rawProgress - BEAT1_END) / (FLIGHT_END - BEAT1_END)).coerceIn(0f, 1f))
                val inv = 1f - t2
                val ctrlX = lerp(startCx, targetCx, 0.34f)
                val ctrlY = minOf(liftedCy, targetCy) - CURVE_ARCH_DP * density
                cx = inv * inv * startCx + 2f * inv * t2 * ctrlX + t2 * t2 * targetCx
                cy = inv * inv * liftedCy + 2f * inv * t2 * ctrlY + t2 * t2 * targetCy
                val startBeat2Size = startSize * 1.045f
                curSize = lerp(startBeat2Size, targetSize, t2)
            }

            val half = curSize * 0.5f
            drawRectF.set(cx - half, cy - half, cx + half, cy + half)

            // Hold HomeStickyLogo hidden until the flying logo has completely landed at FLIGHT_END,
            // then crossfade cleanly while both logos sit aligned on the exact same rect.
            val handover = ((rawProgress - HANDOVER_START) / (1f - HANDOVER_START)).coerceIn(0f, 1f)
            val smoothHandover = if (rawProgress < HANDOVER_START) 0f else easeInOutCubic(handover)
            val iconAlpha = ((1f - smoothHandover) * 255f).roundToInt().coerceIn(0, 255)
            HomeLogoAnchor.revealAlpha = smoothHandover

            if (iconAlpha > 0) {
                drawLogo(canvas, drawRectF, iconAlpha)
            }
        }
        firstDrawn()
    }

    private fun drawLogo(canvas: Canvas, rect: RectF, alpha: Int) {
        val drawable = logo ?: return
        drawRect.set(
            rect.left.roundToInt(),
            rect.top.roundToInt(),
            rect.right.roundToInt(),
            rect.bottom.roundToInt(),
        )
        drawable.alpha = alpha
        drawable.bounds = drawRect
        drawable.draw(canvas)
    }

    private fun resolveTargetRect(density: Float) {
        val anchor = HomeLogoAnchor.windowRect
        if (anchor != null && anchor.width > 1f && anchor.height > 1f) {
            getLocationInWindow(rootWindowOrigin)
            val cx = anchor.center.x - rootWindowOrigin[0]
            val cy = anchor.center.y - rootWindowOrigin[1]
            val glyphSize = maxOf(anchor.width, anchor.height)
            val half = glyphSize * SPLASH_DRAWABLE_INSET_COMPENSATION / 2f
            targetRect.set(cx - half, cy - half, cx + half, cy + half)
            return
        }
        val statusTop = statusBarTopPx(density)
        val glyphPx = FALLBACK_TARGET_DP * density
        val cx = FALLBACK_GUTTER_DP * density + glyphPx / 2f
        val cy = statusTop + FALLBACK_TOP_OFFSET_DP * density + glyphPx / 2f
        val half = glyphPx * SPLASH_DRAWABLE_INSET_COMPENSATION / 2f
        targetRect.set(cx - half, cy - half, cx + half, cy + half)
    }

    private fun statusBarTopPx(density: Float): Float {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val inset = rootWindowInsets?.getInsets(WindowInsets.Type.statusBars())?.top ?: 0
            if (inset > 0) return inset.toFloat()
        }
        val resId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resId > 0) resources.getDimensionPixelSize(resId).toFloat() else 28f * density
    }

    private fun centreLogoOn(cx: Int, cy: Int, sizePx: Float) {
        val half = sizePx / 2f
        startRect.set(cx - half, cy - half, cx + half, cy + half)
    }

    fun runOver(root: ViewGroup, icon: View?, onCovered: () -> Unit) {
        reducedMotion = AppSettings.reduceAnimation.value
        if (!reducedMotion) {
            HomeLogoAnchor.revealAlpha = 0f
        }
        if (icon != null && icon.width > 0 && icon.height > 0) {
            val at = IntArray(2)
            val origin = IntArray(2)
            icon.getLocationInWindow(at)
            root.getLocationInWindow(origin)
            val left = (at[0] - origin[0]).toFloat()
            val top = (at[1] - origin[1]).toFloat()
            startRect.set(left, top, left + icon.width, top + icon.height)
        }
        root.addView(
            this,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )
        val iconSurface = iconSurfaceOf(icon)
        drawsLogo = iconSurface == null
        val handOver = {
            postOnAnimation {
                postOnAnimation {
                    onCovered()
                    animateMorph(root)
                }
            }
        }
        onFirstDraw = {
            if (iconSurface == null) {
                handOver()
            } else {
                postOnAnimation {
                    drawsLogo = true
                    hideWithNextDraw(iconSurface)
                    invalidate()
                    handOver()
                }
            }
        }
        invalidate()
        postDelayed({ firstDrawn() }, FIRST_DRAW_WAIT_MS)
    }

    private fun iconSurfaceOf(icon: View?): SurfaceControl? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        return runCatching { (icon as? SurfaceView)?.surfaceControl?.takeIf { it.isValid } }.getOrNull()
    }

    private fun hideWithNextDraw(surface: SurfaceControl) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        runCatching {
            val hide = SurfaceControl.Transaction().setAlpha(surface, 0f)
            if (rootSurfaceControl?.applyTransactionOnDraw(hide) != true) hide.apply()
        }
    }

    private fun firstDrawn() {
        val then = onFirstDraw ?: return
        onFirstDraw = null
        then()
    }

    private fun animateMorph(root: ViewGroup) {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = if (reducedMotion) REDUCED_FADE_MS else MORPH_DURATION_MS
            interpolator = LinearInterpolator()
            addUpdateListener {
                rawProgress = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    HomeLogoAnchor.revealAlpha = 1f
                    root.removeView(this@LaunchWipeView)
                }

                override fun onAnimationCancel(animation: Animator) {
                    HomeLogoAnchor.revealAlpha = 1f
                }
            })
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        HomeLogoAnchor.revealAlpha = 1f
        super.onDetachedFromWindow()
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private fun easeOutCubic(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        val inv = 1f - x
        return 1f - inv * inv * inv
    }

    private fun easeInOutCubic(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
    }

    private companion object {
        const val DEFAULT_SPLASH_ICON_DP = 240f
        const val SPLASH_DRAWABLE_INSET_COMPENSATION = 2.10f
        const val BEAT1_END = 0.26f
        const val BEAT1_LIFT_DP = 44f
        const val CURVE_ARCH_DP = 16f
        const val MORPH_DURATION_MS = 1350L
        const val REDUCED_FADE_MS = 180L
        const val BACKDROP_FADE_START = 0.24f
        const val BACKDROP_FADE_END = 0.78f
        const val FLIGHT_END = 0.90f
        const val HANDOVER_START = 0.90f
        const val FALLBACK_TARGET_DP = 34f
        const val FALLBACK_GUTTER_DP = 16f
        const val FALLBACK_TOP_OFFSET_DP = 14f
        const val FIRST_DRAW_WAIT_MS = 120L
    }
}
