package com.example.ctis487_project.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ctis487_project.R
import com.example.ctis487_project.data.model.Word
import com.example.ctis487_project.data.repository.WordRepository
import com.example.ctis487_project.data.repository.WordResult
import java.time.LocalDate

/**
 * Background job (once a day):
 *  1. refreshes the vocabulary through [WordRepository] (it also refreshes the cache once Room is wired in)
 *  2. shows the "word of the day" practice reminder.
 */
class WordSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return when (val result = WordRepository(applicationContext).getWords()) {
            is WordResult.Success -> {
                val word = wordOfTheDay(result.words)
                NotificationHelper.showDailyReminder(
                    applicationContext,
                    title = applicationContext.getString(R.string.notif_word_title, word.word),
                    text = applicationContext.getString(R.string.notif_word_text, word.meaning)
                )
                Result.success()
            }
            is WordResult.Error -> {
                // No data at all: retry quietly with WorkManager's backoff.
                // Only on the last attempt show a generic reminder, so the user
                // never gets duplicate notifications for the same day.
                if (runAttemptCount < MAX_ATTEMPTS) {
                    Result.retry()
                } else {
                    NotificationHelper.showDailyReminder(
                        applicationContext,
                        title = applicationContext.getString(R.string.notif_generic_title),
                        text = applicationContext.getString(R.string.notif_generic_text)
                    )
                    Result.failure()
                }
            }
        }
    }

    /** Same word all day (and on every device), a new one tomorrow. */
    private fun wordOfTheDay(words: List<Word>): Word {
        val sorted = words.sortedBy { it.id }
        return sorted[(LocalDate.now().toEpochDay() % sorted.size).toInt()]
    }

    private companion object {
        const val MAX_ATTEMPTS = 3
    }
}
