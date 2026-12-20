package com.example.ctis487_project.data.repository

import android.content.Context
import com.example.ctis487_project.data.local.AppDatabase
import com.example.ctis487_project.data.model.Word
import com.example.ctis487_project.data.remote.RetrofitClient
import com.example.ctis487_project.data.remote.WordApi
import com.example.ctis487_project.data.remote.WordResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/** Where the returned words came from. */
enum class WordSource { NETWORK, CACHE, BUNDLED }

/** What the UI receives. Loading is handled by the caller (show a ProgressBar before calling). */
sealed class WordResult {
    data class Success(val words: List<Word>, val source: WordSource) : WordResult()
    data class Error(val message: String) : WordResult()
}

/**
 * Offline cache contract. Ozan's Room layer (WordDao + WordEntity) will provide
 * an implementation, so this PR does not depend on Room.
 */
interface WordCache {
    suspend fun load(): List<Word>
    suspend fun save(words: List<Word>)
}

/**
 * Single source of vocabulary for the whole app.
 *
 * Order: server -> (on success) save to the cache
 *        server fails -> cache (Room, once wired in) -> words.json bundled in assets
 *        everything empty -> [WordResult.Error]
 *
 * The bundled copy means the game also works on a fresh install without internet
 * (e.g. at the demo), even before the Room cache exists.
 *
 * Usage (e.g. in GameActivity):
 *   lifecycleScope.launch {
 *       binding.progress.isVisible = true
 *       when (val r = WordRepository(this@GameActivity).getWords()) {
 *           is WordResult.Success -> startGame(r.words)
 *           is WordResult.Error   -> showError(r.message)
 *       }
 *       binding.progress.isVisible = false
 *   }
 */
class WordRepository(
    context: Context,
    private val api: WordApi = RetrofitClient.wordApi,
    private val cache: WordCache? = RoomWordCache(AppDatabase.getDatabase(context))
) {

    private val appContext = context.applicationContext

    suspend fun getWords(): WordResult = withContext(Dispatchers.IO) {
        try {
            val words = fetchRemote()
            saveToCache(words)
            WordResult.Success(words, WordSource.NETWORK)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = loadFromCache()
            if (cached.isNotEmpty()) {
                return@withContext WordResult.Success(cached, WordSource.CACHE)
            }
            val bundled = loadBundled()
            if (bundled.isNotEmpty()) {
                WordResult.Success(bundled, WordSource.BUNDLED)
            } else {
                WordResult.Error(e.message ?: "Words could not be loaded")
            }
        }
    }

    private suspend fun fetchRemote(): List<Word> {
        val words = api.getWords(RetrofitClient.WORDS_URL).words.orEmpty().filter { it.isPlayable() }
        if (words.isEmpty()) throw IOException("Server returned no playable words")
        return words
    }

    // A cache failure must never break a successful download or the fallback chain.
    private suspend fun saveToCache(words: List<Word>) {
        try {
            cache?.save(words)
        } catch (e: CancellationException) {
            throw e
        } catch (ignored: Exception) {
        }
    }

    private suspend fun loadFromCache(): List<Word> = try {
        cache?.load().orEmpty()
    } catch (e: CancellationException) {
        throw e
    } catch (ignored: Exception) {
        emptyList()
    }

    private fun loadBundled(): List<Word> = try {
        appContext.assets.open(BUNDLED_FILE).bufferedReader().use { reader ->
            Gson().fromJson(reader, WordResponse::class.java)?.words.orEmpty().filter { it.isPlayable() }
        }
    } catch (ignored: Exception) {
        emptyList()
    }

    /**
     * Gson fills missing JSON fields with null even for Kotlin non-null types,
     * so a malformed item is dropped here instead of crashing the game later.
     */
    private fun Word.isPlayable(): Boolean = runCatching {
        word.isNotBlank() && meaning.isNotBlank() && synonyms.isNotEmpty() &&
            options.size >= 2 && answer in options
    }.getOrDefault(false)

    private companion object {
        const val BUNDLED_FILE = "words.json"
    }
}
