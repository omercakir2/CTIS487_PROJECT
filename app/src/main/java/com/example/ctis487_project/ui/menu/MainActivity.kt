package com.example.ctis487_project.ui.menu

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ctis487_project.databinding.ActivityMainBinding
import com.example.ctis487_project.ui.game.GameActivity
import com.example.ctis487_project.ui.scores.PodiumActivity
import com.example.ctis487_project.worker.NotificationHelper
import com.example.ctis487_project.worker.WordSyncScheduler

class MainActivity : AppCompatActivity() {

    // View Binding: activity_main.xml -> ActivityMainBinding (findViewById yerine)
    private lateinit var binding: ActivityMainBinding

    // Runs when the user answers the notification permission dialog
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Show the first "word of the day" right away, then the daily schedule continues
            if (granted) WordSyncScheduler.syncNow(this)
        }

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

        if (savedInstanceState == null) askNotificationPermission()
    }

    /** Android 13+ asks the user at runtime; the manifest line alone is not enough. */
    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasPermission(this)
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
