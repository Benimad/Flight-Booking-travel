package com.example.kidslearning.data.database.dao

import androidx.room.*
import com.example.kidslearning.data.database.entities.ChildProgress
import kotlinx.coroutines.flow.Flow

/**
 * DAO for ChildProgress entity
 */
@Dao
interface ChildProgressDao {
    
    @Query("SELECT * FROM child_progress ORDER BY lastActivityAt DESC")
    fun getAllChildren(): Flow<List<ChildProgress>>
    
    @Query("SELECT * FROM child_progress WHERE id = :childId")
    suspend fun getChildById(childId: Long): ChildProgress?
    
    @Query("SELECT * FROM child_progress WHERE id = :childId")
    fun getChildByIdFlow(childId: Long): Flow<ChildProgress?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChild(child: ChildProgress): Long
    
    @Update
    suspend fun updateChild(child: ChildProgress)
    
    @Delete
    suspend fun deleteChild(child: ChildProgress)
    
    @Query("UPDATE child_progress SET totalLettersLearned = :count WHERE id = :childId")
    suspend fun updateTotalLetters(childId: Long, count: Int)
    
    @Query("UPDATE child_progress SET totalTimeSpentMinutes = totalTimeSpentMinutes + :minutes WHERE id = :childId")
    suspend fun addTimeSpent(childId: Long, minutes: Int)
    
    @Query("UPDATE child_progress SET totalGamesPlayed = totalGamesPlayed + 1, totalScore = totalScore + :score WHERE id = :childId")
    suspend fun addGameScore(childId: Long, score: Int)
    
    @Query("UPDATE child_progress SET lastActivityAt = :timestamp WHERE id = :childId")
    suspend fun updateLastActivity(childId: Long, timestamp: Long)
}
