package com.example.ctis487_project.ui.menu

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ctis487_project.databinding.ActivityMainBinding
import com.example.ctis487_project.ui.game.GameActivity
import com.example.ctis487_project.ui.scores.PodiumActivity

class MainActivity : AppCompatActivity() {

    // View Binding: activity_main.xml -> ActivityMainBinding (findViewById yerine)
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep the layout's own 28dp padding and add the system bar insets on top of it
        val basePadding = binding.main.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                basePadding + systemBars.left,
                basePadding + systemBars.top,
                basePadding + systemBars.right,
                basePadding + systemBars.bottom
            )
            insets
        }

        binding.btnStart.setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java))
        }
        binding.btnPodium.setOnClickListener {
            startActivity(Intent(this, PodiumActivity::class.java))
        }
    }
}
