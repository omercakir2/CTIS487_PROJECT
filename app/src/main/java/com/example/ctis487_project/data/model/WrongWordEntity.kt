package com.example.ctis487_project.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wrong_words")
data class WrongWordEntity(
    @PrimaryKey val word: String,
    val meaning: String,
    val synonyms: List<String>,
    val wrongCount: Int = 1
)