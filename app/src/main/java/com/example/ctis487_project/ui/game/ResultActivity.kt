package com.example.ctis487_project.ui.game

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import com.example.ctis487_project.data.local.AppDatabase
import com.example.ctis487_project.data.model.ScoreEntity
import com.example.ctis487_project.data.model.Word
import com.example.ctis487_project.data.model.WrongWordEntity
import com.example.ctis487_project.databinding.ActivityGameOverBinding
import com.example.ctis487_project.ui.game.GameActivity
import kotlinx.coroutines.launch

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGameOverBinding
    private lateinit var db: AppDatabase

    private var score = 0
    private var correctCount = 0
    private var wrongCount = 0
    private var wrongWords = listOf<Word>()
    private var saved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityGameOverBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        score = intent.getIntExtra("score", 0)
        correctCount = intent.getIntExtra("correctCount", 0)
        wrongCount = intent.getIntExtra("wrongCount", 0)

        wrongWords = intent
            .getSerializableExtra("wrongWords", ArrayList::class.java)
            ?.filterIsInstance<Word>() ?: emptyList()

        saved = savedInstanceState?.getBoolean("saved") ?: false

        binding.tvFinalScore.text = score.toString()
        binding.tvCorrectCount.text = correctCount.toString()
        binding.tvWrongCount.text = wrongCount.toString()

        binding.btnSave.isEnabled = !saved

        binding.btnSave.setOnClickListener {
            saveScore()
        }

        binding.btnHome.setOnClickListener {
            finish()
        }

        binding.btnPlayAgain.setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java))
            finish()
        }
    }

    private fun saveScore() {

        val name = binding.etName.text.toString().trim()

        if (name.isEmpty()) {
            binding.etName.error = "Enter your name"
            return
        }

        if (saved) return

        binding.btnSave.isEnabled = false

        val result = ScoreEntity(
            playerName = name,
            score = score,
            correctCount = correctCount,
            wrongCount = wrongCount
        )

        lifecycleScope.launch {
            try {
                db.withTransaction {
                    db.scoreDao().insert(result)

                    for (word in wrongWords) {
                        db.wrongWordDao().recordMistake(
                            WrongWordEntity(
                                word = word.word,
                                meaning = word.meaning,
                                synonyms = word.synonyms
                            )
                        )
                    }
                }

                saved = true

                Toast.makeText(
                    this@ResultActivity,
                    "Score saved",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                binding.btnSave.isEnabled = true
                Toast.makeText(
                    this@ResultActivity,
                    "Could not save score",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("saved", saved)
        super.onSaveInstanceState(outState)
    }
}