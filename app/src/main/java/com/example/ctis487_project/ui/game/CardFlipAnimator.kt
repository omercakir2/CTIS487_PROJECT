package com.example.ctis487_project.ui.game

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.animation.doOnEnd
import com.example.ctis487_project.util.GameConstants

/** Turns a card around the Y axis: [from] face disappears, [to] face appears. */
object CardFlipAnimator {

    var isRunning = false
        private set

    fun flip(from: View, to: View) {
        if (isRunning) return
        isRunning = true

        // Move the "camera" far away so the card does not stretch while rotating
        val distance = 8000 * from.resources.displayMetrics.density
        from.cameraDistance = distance
        to.cameraDistance = distance

        // 1) Visible face turns 0° -> 90° (edge-on, invisible)
        val out = ObjectAnimator.ofFloat(from, View.ROTATION_Y, 0f, 90f).apply {
            duration = GameConstants.FLIP_HALF_DURATION_MS
            interpolator = AccelerateInterpolator()
        }

        // 2) At 90°: hide it, show the other face (starting edge-on at -90°)
        out.doOnEnd {
            from.visibility = View.INVISIBLE
            from.rotationY = 0f
            to.rotationY = -90f
            to.visibility = View.VISIBLE
        }

        // 3) Other face turns -90° -> 0° (faces the player)
        val `in` = ObjectAnimator.ofFloat(to, View.ROTATION_Y, -90f, 0f).apply {
            duration = GameConstants.FLIP_HALF_DURATION_MS
            interpolator = DecelerateInterpolator()
        }

        AnimatorSet().apply {
            playSequentially(out, `in`)
            doOnEnd { this@CardFlipAnimator.isRunning = false }
            start()
        }
    }
}
