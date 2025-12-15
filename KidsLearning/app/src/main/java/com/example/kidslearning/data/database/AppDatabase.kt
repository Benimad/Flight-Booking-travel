package com.example.kidslearning.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kidslearning.data.database.dao.*
import com.example.kidslearning.data.database.entities.*

/**
 * Main Room Database for the application
 */
@Database(
    entities = [
        ChildProgress::class,
        LearnedLetter::class,
        DrawingHistory::class,
        GameScore::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun childProgressDao(): ChildProgressDao
    abstract fun learnedLetterDao(): LearnedLetterDao
    abstract fun drawingHistoryDao(): DrawingHistoryDao
    abstract fun gameScoreDao(): GameScoreDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kids_learning_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
