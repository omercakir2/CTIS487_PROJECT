package com.example.ctis487_project.ui.scores

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.ctis487_project.data.local.AppDatabase
import com.example.ctis487_project.databinding.ActivityPodiumBinding

class PodiumActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPodiumBinding
    private val adapter = PodiumAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPodiumBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvPodium.adapter = adapter // layoutManager XML'de verilmiş
        binding.btnHome.setOnClickListener { finish() }

        // LiveData: tablo değişince liste kendiliğinden yenilenir
        AppDatabase.getDatabase(this).scoreDao().getAll().observe(this) { scores ->
            adapter.submit(scores)
            binding.tvEmpty.isVisible = scores.isEmpty()
        }
    }
}