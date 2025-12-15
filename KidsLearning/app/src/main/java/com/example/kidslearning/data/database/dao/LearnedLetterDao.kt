package com.example.kidslearning.data.database.dao

import androidx.room.*
import com.example.kidslearning.data.database.entities.LearnedLetter
import kotlinx.coroutines.flow.Flow

/**
 * DAO for LearnedLetter entity
 */
@Dao
interface LearnedLetterDao {
    
    @Query("SELECT * FROM learned_letters WHERE childId = :childId ORDER BY lastReviewedAt DESC")
    fun getLearnedLetters(childId: Long): Flow<List<LearnedLetter>>
    
    @Query("SELECT * FROM learned_letters WHERE childId = :childId AND alphabetType = :alphabetType")
    fun getLearnedLettersByType(childId: Long, alphabetType: String): Flow<List<LearnedLetter>>
    
    @Query("SELECT * FROM learned_letters WHERE childId = :childId AND letterId = :letterId LIMIT 1")
    suspend fun getLearnedLetter(childId: Long, letterId: String): LearnedLetter?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearnedLetter(letter: LearnedLetter): Long
    
    @Update
    suspend fun updateLearnedLetter(letter: LearnedLetter)
    
    @Delete
    suspend fun deleteLearnedLetter(letter: LearnedLetter)
    
    @Query("SELECT COUNT(*) FROM learned_letters WHERE childId = :childId")
    suspend fun getTotalLearnedCount(childId: Long): Int
    
    @Query("SELECT COUNT(*) FROM learned_letters WHERE childId = :childId AND alphabetType = :alphabetType")
    suspend fun getLearnedCountByType(childId: Long, alphabetType: String): Int
    
    @Query("UPDATE learned_letters SET timesViewed = timesViewed + 1, lastReviewedAt = :timestamp WHERE id = :id")
    suspend fun incrementViewCount(id: Long, timestamp: Long)
    
    @Query("UPDATE learned_letters SET timesDrawn = timesDrawn + 1, lastReviewedAt = :timestamp WHERE id = :id")
    suspend fun incrementDrawnCount(id: Long, timestamp: Long)
    
    @Query("UPDATE learned_letters SET soundPlayedCount = soundPlayedCount + 1 WHERE id = :id")
    suspend fun incrementSoundCount(id: Long)
    
    @Query("UPDATE learned_letters SET masteryLevel = :level WHERE id = :id")
    suspend fun updateMasteryLevel(id: Long, level: Int)
}
