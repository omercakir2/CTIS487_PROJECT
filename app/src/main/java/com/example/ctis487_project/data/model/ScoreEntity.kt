package com.example.ctis487_project.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playerName: String,
    val score: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val date: Long = System.currentTimeMillis()
)