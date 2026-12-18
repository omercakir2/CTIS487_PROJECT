package com.example.ctis487_project.ui.game

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.animation.doOnEnd
import com.example.ctis487_project.util.GameConstants

/** Turns a card from its front view to its back view around the Y axis. */
object CardFlipAnimator {

    fun flip(front: View, back: View) {
        // Move the "camera" far away so the card does not stretch while rotating
        val distance = 8000 * front.resources.displayMetrics.density
        front.cameraDistance = distance
        back.cameraDistance = distance

        // 1) Front turns 0° -> 90° (edge-on, invisible)
        val frontOut = ObjectAnimator.ofFloat(front, View.ROTATION_Y, 0f, 90f).apply {
            duration = GameConstants.FLIP_HALF_DURATION_MS
            interpolator = AccelerateInterpolator()
        }

        // 2) At 90°: hide the front, show the back (starting edge-on at -90°)
        frontOut.doOnEnd {
            front.visibility = View.INVISIBLE
            front.rotationY = 0f
            back.rotationY = -90f
            back.visibility = View.VISIBLE
        }

        // 3) Back turns -90° -> 0° (faces the player)
        val backIn = ObjectAnimator.ofFloat(back, View.ROTATION_Y, -90f, 0f).apply {
            duration = GameConstants.FLIP_HALF_DURATION_MS
            interpolator = DecelerateInterpolator()
        }

        AnimatorSet().apply {
            playSequentially(frontOut, backIn)
            start()
        }
    }
}
