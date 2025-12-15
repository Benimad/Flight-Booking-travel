package com.example.kidslearning.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a child's overall progress
 */
@Entity(tableName = "child_progress")
data class ChildProgress(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val childName: String,
    val profileImageUri: String? = null,
    val totalLettersLearned: Int = 0,
    val totalTimeSpentMinutes: Int = 0,
    val totalGamesPlayed: Int = 0,
    val totalScore: Int = 0,
    val arabicLettersLearned: Int = 0,
    val frenchLettersLearned: Int = 0,
    val level: Int = 1,
    val badges: String = "", // JSON array of badge IDs
    val createdAt: Long = System.currentTimeMillis(),
    val lastActivityAt: Long = System.currentTimeMillis()
)
