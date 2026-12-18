package com.example.ctis487_project.data.local

import android.content.Context
import com.example.ctis487_project.data.local.Converters
import androidx.room.*
import com.example.ctis487_project.data.model.*

@Database(
    entities = [
        Word::class,
        ScoreEntity::class,
        WrongWordEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun wordDao(): WordDao
    abstract fun scoreDao(): ScoreDao
    abstract fun wrongWordDao(): WrongWordDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "synomatch_db"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}