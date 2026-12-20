package com.example.ctis487_project.ui.game

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.animation.doOnEnd
import com.example.ctis487_project.util.GameConstants

object CardFlipAnimator {

    var isRunning = false
        private set

    fun flip(from: View, to: View) {
        if (isRunning) return
        isRunning = true

        val distance = 8000 * from.resources.displayMetrics.density
        from.cameraDistance = distance
        to.cameraDistance = distance

        val out = ObjectAnimator.ofFloat(from, View.ROTATION_Y, 0f, 90f).apply {
            duration = GameConstants.FLIP_HALF_DURATION_MS
            interpolator = AccelerateInterpolator()
        }

        out.doOnEnd {
            from.visibility = View.INVISIBLE
            from.rotationY = 0f
            to.rotationY = -90f
            to.visibility = View.VISIBLE
        }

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
