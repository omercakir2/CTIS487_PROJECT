package com.example.ctis487_project.util

object GameConstants {
    const val QUESTION_COUNT = 10       // cards per game
    const val MAX_LIVES = 3             // wrong answers allowed
    const val POINTS_PER_CORRECT = 10
    const val NEXT_CARD_DELAY_MS = 900L // pause to show the result before the next card
    const val FLIP_HALF_DURATION_MS = 250L      // each half of the flip (front out / back in)
    const val FLIP_DELAY_MS = 600L              // let the player see the red/green options first
    const val WRONG_NEXT_CARD_DELAY_MS = 3000L  // time to read the back of the card
}
