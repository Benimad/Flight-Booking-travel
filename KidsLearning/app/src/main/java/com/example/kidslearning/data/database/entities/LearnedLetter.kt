package com.example.kidslearning.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a learned letter
 */
@Entity(tableName = "learned_letters")
data class LearnedLetter(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val childId: Long,
    val letterId: String,
    val alphabetType: String, // "ARABIC" or "FRENCH"
    val character: String,
    val timeSpentSeconds: Int = 0,
    val timesViewed: Int = 1,
    val timesDrawn: Int = 0,
    val soundPlayedCount: Int = 0,
    val masteryLevel: Int = 1, // 1-5 stars
    val firstLearnedAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = System.currentTimeMillis()
)
