package com.example.ctis487_project.data.remote

import com.example.ctis487_project.data.model.Word

/**
 * Top-level JSON object: { "words": [ ... ] }
 * Each item is parsed directly into the shared [Word] model.
 * [words] is nullable because Gson leaves a missing field as null.
 */
data class WordResponse(
    val words: List<Word>? = null
)
