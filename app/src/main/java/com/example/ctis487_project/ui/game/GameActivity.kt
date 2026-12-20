package com.example.ctis487_project.ui.game

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnNextLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.R
import com.example.ctis487_project.data.local.AppDatabase
import com.example.ctis487_project.data.model.Word
import com.example.ctis487_project.databinding.ActivityGameBinding
import com.example.ctis487_project.util.GameConstants
import com.example.ctis487_project.util.SoundManager
import kotlin.math.abs
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.ctis487_project.data.repository.WordRepository
import com.example.ctis487_project.data.repository.WordResult
import kotlinx.coroutines.launch
class GameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGameBinding
    private lateinit var adapter: CardAdapter
    private lateinit var sounds: SoundManager

    private lateinit var words: List<Word>
    private var currentIndex = 0
    private var score = 0
    private var lives = GameConstants.MAX_LIVES
    private var correctCount = 0
    private var wrongCount = 0
    private val wrongWords = ArrayList<Word>() // for the Kelime Defteri / result screen later
    private var answered = false               // current card already answered?
    private var isSliding = false              // slide-out animation running?
    private var swipeDetected = false          // set by onFling, read by the touch listener

    private val handler = Handler(Looper.getMainLooper())
    private val autoNext = Runnable { goNext() }
    private val autoFlip = Runnable { flipCurrentCard() }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sounds = SoundManager(this)

        binding.rvCards.layoutManager = object : LinearLayoutManager(this, HORIZONTAL, false) {
            override fun canScrollHorizontally() = false
        }

        setupGestures()
        loadWords()
    }

    private fun loadWords() {
        binding.progressLoading.isVisible = true
        binding.btnSkip.isEnabled = false // henüz kart yok

        lifecycleScope.launch {
            val result = WordRepository(this@GameActivity).getWords()
            binding.progressLoading.isVisible = false

            when (result) {
                is WordResult.Success -> startGame(result.words)
                is WordResult.Error -> {
                    Toast.makeText(this@GameActivity, result.message, Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }
    }

    private fun startGame(allWords: List<Word>) {
        words = allWords
            .shuffled()
            .take(GameConstants.QUESTION_COUNT)
            .map { it.copy(options = it.options.shuffled()) }

        adapter = CardAdapter(words) { position, option -> onAnswer(position, option) }
        binding.rvCards.adapter = adapter

        binding.progressGame.max = words.size
        binding.btnSkip.setOnClickListener {
            if (answered) goNext() else onAnswer(currentIndex, null)
        }
        binding.btnSkip.isEnabled = true
        updateHud()
    }


    private fun setupGestures() {
        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true

            override fun onFling(
                e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float
            ): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                val isLeftSwipe = dx < -GameConstants.SWIPE_MIN_DISTANCE &&
                        abs(velocityX) > GameConstants.SWIPE_MIN_VELOCITY &&
                        abs(dx) > abs(dy)
                if (isLeftSwipe) {
                    swipeDetected = true
                    goNext()
                }
                return isLeftSwipe
            }

            override fun onSingleTapUp(e: MotionEvent): Boolean {
                onCardTap()
                return false
            }
        })

        // The RecyclerView shows every touch to this listener before the card's options
        binding.rvCards.addOnItemTouchListener(object : RecyclerView.SimpleOnItemTouchListener() {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                detector.onTouchEvent(e)
                if (swipeDetected) {
                    // Take the touch: the option under the finger gets CANCEL, not a click
                    swipeDetected = false
                    return true
                }
                return false
            }
        })
    }

    /** [chosen] is null when the player pressed "I don't know". */
    private fun onAnswer(position: Int, chosen: String?) {
        if (answered || position != currentIndex) return
        answered = true

        val word = words[position]
        val isCorrect = chosen == word.answer
        if (isCorrect) {
            sounds.playCorrect()
            score += GameConstants.POINTS_PER_CORRECT
            correctCount++
        } else {
            sounds.playWrong()
            lives--
            wrongCount++
            wrongWords.add(word)
        }

        adapter.reveal(position, chosen)
        binding.btnSkip.setText(R.string.game_next)
        updateHud()

        if (isCorrect) {
            handler.postDelayed(autoNext, GameConstants.NEXT_CARD_DELAY_MS)
        } else {
            // Show the back face and wait for the player (swipe or Next)
            handler.postDelayed(autoFlip, GameConstants.FLIP_DELAY_MS)
            binding.tvHint.setText(R.string.game_hint_swipe)

            if (lives <= 0) {
                handler.postDelayed(autoNext, GameConstants.FLIP_DELAY_MS + 2000L)
            }
        }
    }

    /** Tap on an answered card: turn it over (and stop the automatic next card). */
    private fun onCardTap() {
        if (!answered || isSliding) return
        handler.removeCallbacks(autoNext)
        handler.removeCallbacks(autoFlip)
        flipCurrentCard()
        binding.tvHint.setText(R.string.game_hint_swipe)
    }

    /** Flips the current card and plays the flip sound (only if it really flipped). */
    private fun flipCurrentCard() {
        if (adapter.toggleFlip(currentIndex)) sounds.playFlip()
    }

    /** Swipe left, Next button or the automatic timer: slide the card away. */
    private fun goNext() {
        if (!answered || isSliding || CardFlipAnimator.isRunning) return
        handler.removeCallbacks(autoNext)
        handler.removeCallbacks(autoFlip)

        val card = binding.rvCards.layoutManager?.findViewByPosition(currentIndex)
        if (card == null) {
            nextCard()
            return
        }
        isSliding = true
        CardSwipeAnimator.slideOut(card) {
            isSliding = false
            nextCard()
        }
    }

    private fun nextCard() {
        currentIndex++
        if (lives <= 0 || currentIndex >= words.size) {
            endGame()
            return
        }
        answered = false
        binding.rvCards.scrollToPosition(currentIndex)
        // When the new card is laid out, slide it in from the right
        binding.rvCards.doOnNextLayout {
            binding.rvCards.layoutManager?.findViewByPosition(currentIndex)
                ?.let { CardSwipeAnimator.slideIn(it) }
        }
        binding.btnSkip.setText(R.string.game_skip)
        binding.tvHint.setText(R.string.game_hint)
        updateHud()
    }

    private fun updateHud() {
        val questionNo = minOf(currentIndex + 1, words.size)
        binding.tvQuestion.text = getString(R.string.game_question_format, questionNo, words.size)
        binding.tvScore.text = score.toString()
        binding.tvLives.text = getString(R.string.game_lives_format, lives)
        val done = currentIndex + if (answered) 1 else 0
        binding.progressGame.setProgressCompat(done, true)
    }

    private fun endGame() {
        // TODO: send score / correctCount / wrongCount / wrongWords to ResultActivity (Ozan)
//        Toast.makeText(this, getString(R.string.game_finished, score), Toast.LENGTH_LONG).show()
//        finish()

        val intent = Intent(this, ResultActivity::class.java)

        intent.putExtra("score", score)
        intent.putExtra("correctCount", correctCount)
        intent.putExtra("wrongCount", wrongCount)
        intent.putExtra("wrongWords", wrongWords)

        startActivity(intent)
        finish()

    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        sounds.release()
        super.onDestroy()
    }
}
