package com.example.kidslearning.data.database.dao

import androidx.room.*
import com.example.kidslearning.data.database.entities.DrawingHistory
import kotlinx.coroutines.flow.Flow

/**
 * DAO for DrawingHistory entity
 */
@Dao
interface DrawingHistoryDao {
    
    @Query("SELECT * FROM drawing_history WHERE childId = :childId ORDER BY createdAt DESC")
    fun getDrawingHistory(childId: Long): Flow<List<DrawingHistory>>
    
    @Query("SELECT * FROM drawing_history WHERE childId = :childId AND letterId = :letterId ORDER BY createdAt DESC")
    fun getDrawingHistoryForLetter(childId: Long, letterId: String): Flow<List<DrawingHistory>>
    
    @Query("SELECT * FROM drawing_history WHERE childId = :childId AND completed = 1 ORDER BY createdAt DESC LIMIT :limit")
    fun getCompletedDrawings(childId: Long, limit: Int = 20): Flow<List<DrawingHistory>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrawing(drawing: DrawingHistory): Long
    
    @Update
    suspend fun updateDrawing(drawing: DrawingHistory)
    
    @Delete
    suspend fun deleteDrawing(drawing: DrawingHistory)
    
    @Query("SELECT COUNT(*) FROM drawing_history WHERE childId = :childId")
    suspend fun getTotalDrawingsCount(childId: Long): Int
    
    @Query("SELECT COUNT(*) FROM drawing_history WHERE childId = :childId AND completed = 1")
    suspend fun getCompletedDrawingsCount(childId: Long): Int
    
    @Query("SELECT AVG(accuracyScore) FROM drawing_history WHERE childId = :childId AND completed = 1")
    suspend fun getAverageAccuracy(childId: Long): Double?
}
