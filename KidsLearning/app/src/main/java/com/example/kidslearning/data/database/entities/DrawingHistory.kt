package com.example.kidslearning.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a drawing session
 */
@Entity(tableName = "drawing_history")
data class DrawingHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val childId: Long,
    val letterId: String,
    val alphabetType: String,
    val character: String,
    val drawingDataPath: String? = null, // Path to saved drawing image
    val timeSpentSeconds: Int = 0,
    val strokesCount: Int = 0,
    val completed: Boolean = false,
    val accuracyScore: Int = 0, // 0-100
    val createdAt: Long = System.currentTimeMillis()
)
