package com.example.ctis487_project.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.ctis487_project.data.local.Converters
import java.io.Serializable

/**
 * One word card. Mirrors the shared JSON contract:
 * { "id", "word", "meaning", "synonyms", "options", "answer", "level" }
 */
@Entity(tableName = "words")
@TypeConverters(Converters::class)
data class Word(
    @PrimaryKey
    val id: Int,

    val word: String,
    val meaning: String,
    val synonyms: List<String>,
    val options: List<String>,
    val answer: String,
    val level: String
) : Serializable
