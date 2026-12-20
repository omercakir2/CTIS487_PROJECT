package com.example.ctis487_project.data.repository

import androidx.room.withTransaction
import com.example.ctis487_project.data.local.AppDatabase
import com.example.ctis487_project.data.model.Word

class RoomWordCache(private val db: AppDatabase) : WordCache {

    override suspend fun load(): List<Word> = db.wordDao().getAll()

    override suspend fun save(words: List<Word>) = db.withTransaction {
        db.wordDao().deleteAll()
        db.wordDao().insertAll(words)
    }
}