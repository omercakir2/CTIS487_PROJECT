package com.example.ctis487_project.ui.game

import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.animation.doOnEnd
import com.example.ctis487_project.util.GameConstants

/** Slides cards horizontally when moving to the next card. */
object CardSwipeAnimator {

    /** Current card leaves to the left, then [onEnd] runs. */
    fun slideOut(card: View, onEnd: () -> Unit) {
        val width = (card.parent as View).width.toFloat()
        ObjectAnimator.ofFloat(card, View.TRANSLATION_X, 0f, -width).apply {
            duration = GameConstants.SLIDE_DURATION_MS
            interpolator = AccelerateInterpolator()
            doOnEnd { onEnd() }
            start()
        }
    }

    /** New card comes in from the right. */
    fun slideIn(card: View) {
        val width = (card.parent as View).width.toFloat()
        card.translationX = width
        ObjectAnimator.ofFloat(card, View.TRANSLATION_X, width, 0f).apply {
            duration = GameConstants.SLIDE_DURATION_MS
            interpolator = DecelerateInterpolator()
            start()
        }
    }
}
