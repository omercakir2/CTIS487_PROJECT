package com.example.ctis487_project.ui.scores

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.ctis487_project.data.local.AppDatabase
import com.example.ctis487_project.data.model.ScoreEntity
import com.example.ctis487_project.databinding.ActivityPodiumBinding
import kotlinx.coroutines.launch

class PodiumActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPodiumBinding
    private val adapter = PodiumAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPodiumBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvPodium.adapter = adapter // layoutManager XML'de verilmiş
        binding.btnHome.setOnClickListener { finish() }

        val dao = AppDatabase.getDatabase(this).scoreDao()


        lifecycleScope.launch {

                dao.insert(ScoreEntity(playerName = "Elif", score = 90, correctCount = 9, wrongCount = 1))
                dao.insert(ScoreEntity(playerName = "Mehmet", score = 80, correctCount = 8, wrongCount = 2))
                dao.insert(ScoreEntity(playerName = "Ayşe", score = 70, correctCount = 7, wrongCount = 3))
                dao.insert(ScoreEntity(playerName = "Can", score = 60, correctCount = 6, wrongCount = 3))
                dao.insert(ScoreEntity(playerName = "Zeynep", score = 50, correctCount = 5, wrongCount = 3))

        }


        dao.getAll().observe(this) { scores ->
            adapter.submit(scores)
            binding.tvEmpty.isVisible = scores.isEmpty()
        }
    }
}