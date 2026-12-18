package com.example.ctis487_project.data.local

import androidx.room.*
import com.example.ctis487_project.data.model.Word

@Dao
interface WordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<Word>)

    @Query("SELECT * FROM words")
    suspend fun getAll(): List<Word>

    @Query("DELETE FROM words")
    suspend fun deleteAll()
}