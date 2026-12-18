package com.example.ctis487_project.ui.game

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_project.R
import com.example.ctis487_project.data.model.Word
import com.example.ctis487_project.databinding.ActivityGameBinding
import com.example.ctis487_project.util.GameConstants

class GameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGameBinding
    private lateinit var adapter: CardAdapter

    private lateinit var words: List<Word>
    private var currentIndex = 0
    private var score = 0
    private var lives = GameConstants.MAX_LIVES
    private var correctCount = 0
    private var wrongCount = 0
    private val wrongWords = ArrayList<Word>() // for the Kelime Defteri / result screen later
    private var answered = false               // current card already answered?

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Shuffle the question order and the options of each card
        words = FakeWords.list
            .shuffled()
            .take(GameConstants.QUESTION_COUNT)
            .map { it.copy(options = it.options.shuffled()) }

        adapter = CardAdapter(words) { position, option -> onAnswer(position, option) }
        // One card at a time; the user cannot scroll by hand, the game moves the list
        binding.rvCards.layoutManager = object : LinearLayoutManager(this, HORIZONTAL, false) {
            override fun canScrollHorizontally() = false
        }
        binding.rvCards.adapter = adapter

        binding.progressGame.max = words.size
        binding.btnSkip.setOnClickListener { onAnswer(currentIndex, null) }

        updateHud()
    }

    /** [chosen] is null when the player pressed "I don't know". */
    private fun onAnswer(position: Int, chosen: String?) {
        if (answered || position != currentIndex) return
        answered = true

        val word = words[position]
        if (chosen == word.answer) {
            score += GameConstants.POINTS_PER_CORRECT
            correctCount++
        } else {
            lives--
            wrongCount++
            wrongWords.add(word)
        }

        adapter.reveal(position, chosen)
        binding.btnSkip.isEnabled = false
        updateHud()

        if (chosen == word.answer) {
            handler.postDelayed({ nextCard() }, GameConstants.NEXT_CARD_DELAY_MS)
        } else {
            handler.postDelayed({ adapter.flip(position) }, GameConstants.FLIP_DELAY_MS)
            handler.postDelayed({ nextCard() }, GameConstants.WRONG_NEXT_CARD_DELAY_MS)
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
        binding.btnSkip.isEnabled = true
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
        Toast.makeText(this, getString(R.string.game_finished, score), Toast.LENGTH_LONG).show()
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
