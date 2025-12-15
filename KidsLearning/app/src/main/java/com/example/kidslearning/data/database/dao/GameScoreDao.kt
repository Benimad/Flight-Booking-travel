package com.example.kidslearning.data.database.dao

import androidx.room.*
import com.example.kidslearning.data.database.entities.GameScore
import kotlinx.coroutines.flow.Flow

/**
 * DAO for GameScore entity
 */
@Dao
interface GameScoreDao {
    
    @Query("SELECT * FROM game_scores WHERE childId = :childId ORDER BY playedAt DESC")
    fun getGameScores(childId: Long): Flow<List<GameScore>>
    
    @Query("SELECT * FROM game_scores WHERE childId = :childId AND gameType = :gameType ORDER BY playedAt DESC LIMIT :limit")
    fun getGameScoresByType(childId: Long, gameType: String, limit: Int = 10): Flow<List<GameScore>>
    
    @Query("SELECT * FROM game_scores WHERE childId = :childId ORDER BY score DESC LIMIT :limit")
    fun getTopScores(childId: Long, limit: Int = 5): Flow<List<GameScore>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameScore(score: GameScore): Long
    
    @Update
    suspend fun updateGameScore(score: GameScore)
    
    @Delete
    suspend fun deleteGameScore(score: GameScore)
    
    @Query("SELECT COUNT(*) FROM game_scores WHERE childId = :childId")
    suspend fun getTotalGamesPlayed(childId: Long): Int
    
    @Query("SELECT COUNT(*) FROM game_scores WHERE childId = :childId AND gameType = :gameType")
    suspend fun getGamesPlayedByType(childId: Long, gameType: String): Int
    
    @Query("SELECT SUM(score) FROM game_scores WHERE childId = :childId")
    suspend fun getTotalScore(childId: Long): Int?
    
    @Query("SELECT AVG(stars) FROM game_scores WHERE childId = :childId")
    suspend fun getAverageStars(childId: Long): Double?
    
    @Query("SELECT MAX(score) FROM game_scores WHERE childId = :childId AND gameType = :gameType")
    suspend fun getHighScore(childId: Long, gameType: String): Int?
}
