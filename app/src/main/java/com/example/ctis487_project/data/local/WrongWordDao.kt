package com.example.ctis487_project.data.local

import androidx.room.*
import androidx.lifecycle.LiveData
import com.example.ctis487_project.data.model.WrongWordEntity

@Dao
interface WrongWordDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(word: WrongWordEntity): Long

    @Query("SELECT * FROM wrong_words ORDER BY wrongCount DESC")
    fun getAll(): LiveData<List<WrongWordEntity>>

    @Query("UPDATE wrong_words SET wrongCount = wrongCount + 1 WHERE word = :word")
    suspend fun incrementWrongCount(word: String)

    @Transaction
    suspend fun recordMistake(word: WrongWordEntity) {
        if (insert(word) == -1L) {
            incrementWrongCount(word.word)
        }
    }

    @Delete
    suspend fun delete(word: WrongWordEntity)

    @Query("DELETE FROM wrong_words")
    suspend fun deleteAll()
}