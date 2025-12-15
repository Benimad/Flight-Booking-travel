package com.example.kidslearning.utils

import android.content.Context
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import com.example.kidslearning.R

/**
 * Helper object for managing kid-friendly animations
 * Provides easy access to common animations with appropriate timing
 */
object AnimationHelper {

    /**
     * Apply bounce animation (for success feedback)
     */
    fun bounceView(context: Context, view: View, onEnd: (() -> Unit)? = null) {
        val animation = AnimationUtils.loadAnimation(context, R.anim.bounce)
        animation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}
            override fun onAnimationEnd(animation: Animation?) {
                onEnd?.invoke()
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })
        view.startAnimation(animation)
    }

    /**
     * Apply shake animation (for error feedback)
     */
    fun shakeView(context: Context, view: View, onEnd: (() -> Unit)? = null) {
        val animation = AnimationUtils.loadAnimation(context, R.anim.shake)
        animation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}
            override fun onAnimationEnd(animation: Animation?) {
                onEnd?.invoke()
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })
        view.startAnimation(animation)
    }

    /**
     * Scale down button (press feedback)
     */
    fun scaleDownButton(context: Context, view: View) {
        val animation = AnimationUtils.loadAnimation(context, R.anim.button_scale_down)
        view.startAnimation(animation)
    }

    /**
     * Scale up button (release feedback)
     */
    fun scaleUpButton(context: Context, view: View) {
        val animation = AnimationUtils.loadAnimation(context, R.anim.button_scale_up)
        view.startAnimation(animation)
    }

    /**
     * Fade in animation
     */
    fun fadeIn(view: View, duration: Long = 300, onEnd: (() -> Unit)? = null) {
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.animate()
            .alpha(1f)
            .setDuration(duration)
            .withEndAction {
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Fade out animation
     */
    fun fadeOut(view: View, duration: Long = 300, onEnd: (() -> Unit)? = null) {
        view.animate()
            .alpha(0f)
            .setDuration(duration)
            .withEndAction {
                view.visibility = View.GONE
                view.alpha = 1f
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Slide in from bottom
     */
    fun slideInFromBottom(view: View, duration: Long = 400) {
        view.translationY = view.height.toFloat()
        view.visibility = View.VISIBLE
        view.animate()
            .translationY(0f)
            .setDuration(duration)
            .start()
    }

    /**
     * Slide out to bottom
     */
    fun slideOutToBottom(view: View, duration: Long = 400, onEnd: (() -> Unit)? = null) {
        view.animate()
            .translationY(view.height.toFloat())
            .setDuration(duration)
            .withEndAction {
                view.visibility = View.GONE
                view.translationY = 0f
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Pop in animation (scale from 0 to 1)
     */
    fun popIn(view: View, duration: Long = 300) {
        view.scaleX = 0f
        view.scaleY = 0f
        view.visibility = View.VISIBLE
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(duration)
            .start()
    }

    /**
     * Pop out animation (scale from 1 to 0)
     */
    fun popOut(view: View, duration: Long = 300, onEnd: (() -> Unit)? = null) {
        view.animate()
            .scaleX(0f)
            .scaleY(0f)
            .setDuration(duration)
            .withEndAction {
                view.visibility = View.GONE
                view.scaleX = 1f
                view.scaleY = 1f
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Rotate view (for spinning elements)
     */
    fun rotate360(view: View, duration: Long = 500, onEnd: (() -> Unit)? = null) {
        view.animate()
            .rotationBy(360f)
            .setDuration(duration)
            .withEndAction {
                onEnd?.invoke()
            }
            .start()
    }

    /**
     * Pulse animation (scale up and down)
     */
    fun pulse(view: View, scale: Float = 1.2f, duration: Long = 200) {
        view.animate()
            .scaleX(scale)
            .scaleY(scale)
            .setDuration(duration)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(duration)
                    .start()
            }
            .start()
    }

    /**
     * Success celebration animation
     */
    fun celebrateSuccess(context: Context, view: View) {
        // Combine bounce and rotation for celebration
        bounceView(context, view)
        view.animate()
            .rotationBy(360f)
            .setDuration(600)
            .start()
    }

    /**
     * Letter card flip animation
     */
    fun flipCard(view: View, onHalfway: (() -> Unit)? = null) {
        val duration = 300L

        view.animate()
            .rotationY(90f)
            .setDuration(duration)
            .withEndAction {
                onHalfway?.invoke()
                view.rotationY = -90f
                view.animate()
                    .rotationY(0f)
                    .setDuration(duration)
                    .start()
            }
            .start()
    }
}
