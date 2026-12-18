package com.example.ctis487_project.data.model

/**
 * One word card. Mirrors the shared JSON contract:
 * { "id", "word", "meaning", "synonyms", "options", "answer", "level" }
 */
data class Word(
    val id: Int,
    val word: String,
    val meaning: String,
    val synonyms: List<String>,
    val options: List<String>,
    val answer: String,
    val level: String
)
