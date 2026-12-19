package com.example.ctis487_project.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** Schedules [WordSyncWorker]. Called once from [com.example.ctis487_project.SynoMatchApp]. */
object WordSyncScheduler {

    private const val DAILY_WORK_NAME = "daily_word_sync"
    private const val REMINDER_HOUR = 18 // first run at the next 18:00, then every 24 hours

    // No network constraint on purpose: the reminder must also appear offline
    // (the repository falls back to the cache / bundled words).

    /** KEEP means an existing schedule is not reset on every app start. */
    fun scheduleDaily(context: Context) {
        val request = PeriodicWorkRequestBuilder<WordSyncWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(millisUntilNext(REMINDER_HOUR), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Runs the same job immediately. Handy for the demo / testing the notification. */
    fun syncNow(context: Context) {
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<WordSyncWorker>().build())
    }

    private fun millisUntilNext(hour: Int): Long {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(hour, 0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMillis()
    }
}
