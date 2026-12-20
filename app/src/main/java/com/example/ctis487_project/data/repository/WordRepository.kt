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

enum class WordSource { NETWORK, CACHE, BUNDLED }

sealed class WordResult {
    data class Success(val words: List<Word>, val source: WordSource) : WordResult()
    data class Error(val message: String) : WordResult()
}

interface WordCache {
    suspend fun load(): List<Word>
    suspend fun save(words: List<Word>)
}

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

    private fun Word.isPlayable(): Boolean = runCatching {
        word.isNotBlank() && meaning.isNotBlank() && synonyms.isNotEmpty() &&
            options.size >= 2 && answer in options
    }.getOrDefault(false)

    private companion object {
        const val BUNDLED_FILE = "words.json"
    }
}
