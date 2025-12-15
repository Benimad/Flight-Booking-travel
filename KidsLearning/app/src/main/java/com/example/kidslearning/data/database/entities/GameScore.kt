package com.example.kidslearning.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a game score
 */
@Entity(tableName = "game_scores")
data class GameScore(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val childId: Long,
    val gameType: String, // "QUIZ", "MEMORY", "RECOGNITION"
    val alphabetType: String, // "ARABIC", "FRENCH", "MIXED"
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val timeSpentSeconds: Int = 0,
    val level: Int = 1,
    val stars: Int = 0, // 0-3 stars earned
    val playedAt: Long = System.currentTimeMillis()
)
