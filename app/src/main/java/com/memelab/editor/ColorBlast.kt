package com.memelab.editor

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable

/** v4_37: the "Color blast" Lottie (res/raw/color_blast.json) used for the app opening and as the busy indicator. */
object ColorBlast {
    private var splashShown = false

    /** Small looping animation for busy indicators (replaces a spinner). */
    fun busyView(ctx: Context): LottieAnimationView = LottieAnimationView(ctx).apply {
        // A dotLottie file dropped in app/src/main/assets/busy.lottie replaces the built-in animation (Lottie 6.x reads .lottie from assets).
        val custom = runCatching { ctx.assets.list("")?.contains("busy.lottie") == true }.getOrDefault(false)
        if (custom) setAnimation("busy.lottie") else setAnimation(R.raw.color_blast)
        repeatCount = LottieDrawable.INFINITE
        scaleType = ImageView.ScaleType.FIT_CENTER
        speed = 1.3f
        setFailureListener { }
        playAnimation()
    }

    /** Full-screen opening animation, played once per app start over [host]. Tap to skip. */
    fun playSplash(host: ViewGroup) {
        if (splashShown) return
        splashShown = true
        val ctx = host.context
        val overlay = FrameLayout(ctx).apply { setBackgroundColor(0xFF12141A.toInt()); isClickable = true; elevation = 200f }
        val lottie = LottieAnimationView(ctx).apply {
            setAnimation(R.raw.color_blast)
            repeatCount = 0
            speed = 1.3f
            scaleType = ImageView.ScaleType.FIT_CENTER
            setFailureListener { }
        }
        val side = (ctx.resources.displayMetrics.widthPixels * 0.86f).toInt()
        overlay.addView(lottie, FrameLayout.LayoutParams(side, side, Gravity.CENTER))
        var done = false
        fun finish() {
            if (done) return
            done = true
            overlay.animate().alpha(0f).setDuration(300L).withEndAction { lottie.cancelAnimation(); (overlay.parent as? ViewGroup)?.removeView(overlay) }.start()
        }
        lottie.addAnimatorListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) { finish() }
        })
        overlay.setOnClickListener { finish() }
        host.addView(overlay, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        lottie.playAnimation()
    }
}
