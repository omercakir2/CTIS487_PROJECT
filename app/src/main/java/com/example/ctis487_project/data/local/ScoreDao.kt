package com.example.ctis487_project.data.local

import androidx.room.*
import androidx.lifecycle.LiveData
import com.example.ctis487_project.data.model.ScoreEntity

@Dao
interface ScoreDao {

    @Insert
    suspend fun insert(score: ScoreEntity)

    @Query("SELECT * FROM scores ORDER BY score DESC")
    fun getAll(): LiveData<List<ScoreEntity>>

    @Query("SELECT MAX(score) FROM scores")
    suspend fun getHighScore(): Int?

    @Delete
    suspend fun delete(score: ScoreEntity)

    @Query("DELETE FROM scores")
    suspend fun deleteAll()
}