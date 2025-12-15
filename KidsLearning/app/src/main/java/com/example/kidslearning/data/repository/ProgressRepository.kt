package com.example.kidslearning.data.repository

import android.content.Context
import com.example.kidslearning.data.database.AppDatabase
import com.example.kidslearning.data.database.entities.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Repository for managing all database operations
 */
class ProgressRepository(context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    private val childProgressDao = database.childProgressDao()
    private val learnedLetterDao = database.learnedLetterDao()
    private val drawingHistoryDao = database.drawingHistoryDao()
    private val gameScoreDao = database.gameScoreDao()
    
    // ============= Child Progress Operations =============
    
    fun getAllChildren(): Flow<List<ChildProgress>> = childProgressDao.getAllChildren()
    
    suspend fun getChildById(childId: Long): ChildProgress? = childProgressDao.getChildById(childId)
    
    fun getChildByIdFlow(childId: Long): Flow<ChildProgress?> = childProgressDao.getChildByIdFlow(childId)
    
    suspend fun createChild(name: String, profileImageUri: String? = null): Long {
        val child = ChildProgress(
            childName = name,
            profileImageUri = profileImageUri
        )
        return childProgressDao.insertChild(child)
    }
    
    suspend fun updateChild(child: ChildProgress) = childProgressDao.updateChild(child)
    
    suspend fun deleteChild(child: ChildProgress) = childProgressDao.deleteChild(child)
    
    suspend fun updateChildActivity(childId: Long) {
        childProgressDao.updateLastActivity(childId, System.currentTimeMillis())
    }
    
    // ============= Learned Letters Operations =============
    
    fun getLearnedLetters(childId: Long): Flow<List<LearnedLetter>> = 
        learnedLetterDao.getLearnedLetters(childId)
    
    fun getLearnedLettersByType(childId: Long, alphabetType: String): Flow<List<LearnedLetter>> = 
        learnedLetterDao.getLearnedLettersByType(childId, alphabetType)
    
    suspend fun markLetterAsLearned(
        childId: Long,
        letterId: String,
        alphabetType: String,
        character: String
    ): Long {
        // Check if already learned
        val existing = learnedLetterDao.getLearnedLetter(childId, letterId)
        
        return if (existing != null) {
            // Update existing
            learnedLetterDao.incrementViewCount(existing.id, System.currentTimeMillis())
            existing.id
        } else {
            // Create new
            val letter = LearnedLetter(
                childId = childId,
                letterId = letterId,
                alphabetType = alphabetType,
                character = character
            )
            val id = learnedLetterDao.insertLearnedLetter(letter)
            
            // Update child's total count
            updateChildLettersCount(childId)
            id
        }
    }
    
    suspend fun updateLetterProgress(
        childId: Long,
        letterId: String,
        timeSpentSeconds: Int = 0,
        drawn: Boolean = false,
        soundPlayed: Boolean = false
    ) {
        val letter = learnedLetterDao.getLearnedLetter(childId, letterId) ?: return
        
        val updated = letter.copy(
            timeSpentSeconds = letter.timeSpentSeconds + timeSpentSeconds,
            timesDrawn = if (drawn) letter.timesDrawn + 1 else letter.timesDrawn,
            soundPlayedCount = if (soundPlayed) letter.soundPlayedCount + 1 else letter.soundPlayedCount,
            lastReviewedAt = System.currentTimeMillis()
        )
        
        learnedLetterDao.updateLearnedLetter(updated)
    }
    
    private suspend fun updateChildLettersCount(childId: Long) {
        val total = learnedLetterDao.getTotalLearnedCount(childId)
        val arabic = learnedLetterDao.getLearnedCountByType(childId, "ARABIC")
        val french = learnedLetterDao.getLearnedCountByType(childId, "FRENCH")
        
        val child = childProgressDao.getChildById(childId) ?: return
        val updated = child.copy(
            totalLettersLearned = total,
            arabicLettersLearned = arabic,
            frenchLettersLearned = french
        )
        childProgressDao.updateChild(updated)
    }
    
    // ============= Drawing History Operations =============
    
    fun getDrawingHistory(childId: Long): Flow<List<DrawingHistory>> = 
        drawingHistoryDao.getDrawingHistory(childId)
    
    fun getDrawingHistoryForLetter(childId: Long, letterId: String): Flow<List<DrawingHistory>> = 
        drawingHistoryDao.getDrawingHistoryForLetter(childId, letterId)
    
    suspend fun saveDrawing(
        childId: Long,
        letterId: String,
        alphabetType: String,
        character: String,
        timeSpentSeconds: Int,
        strokesCount: Int,
        completed: Boolean = false,
        accuracyScore: Int = 0
    ): Long {
        val drawing = DrawingHistory(
            childId = childId,
            letterId = letterId,
            alphabetType = alphabetType,
            character = character,
            timeSpentSeconds = timeSpentSeconds,
            strokesCount = strokesCount,
            completed = completed,
            accuracyScore = accuracyScore
        )
        
        val id = drawingHistoryDao.insertDrawing(drawing)
        
        // Update letter progress
        updateLetterProgress(childId, letterId, timeSpentSeconds, drawn = true)
        
        return id
    }
    
    // ============= Game Score Operations =============
    
    fun getGameScores(childId: Long): Flow<List<GameScore>> = 
        gameScoreDao.getGameScores(childId)
    
    fun getGameScoresByType(childId: Long, gameType: String): Flow<List<GameScore>> = 
        gameScoreDao.getGameScoresByType(childId, gameType)
    
    fun getTopScores(childId: Long, limit: Int = 5): Flow<List<GameScore>> = 
        gameScoreDao.getTopScores(childId, limit)
    
    suspend fun saveGameScore(
        childId: Long,
        gameType: String,
        alphabetType: String,
        score: Int,
        totalQuestions: Int,
        correctAnswers: Int,
        timeSpentSeconds: Int,
        level: Int = 1
    ): Long {
        // Calculate stars based on performance
        val percentage = if (totalQuestions > 0) (correctAnswers * 100) / totalQuestions else 0
        val stars = when {
            percentage >= 90 -> 3
            percentage >= 70 -> 2
            percentage >= 50 -> 1
            else -> 0
        }
        
        val gameScore = GameScore(
            childId = childId,
            gameType = gameType,
            alphabetType = alphabetType,
            score = score,
            totalQuestions = totalQuestions,
            correctAnswers = correctAnswers,
            timeSpentSeconds = timeSpentSeconds,
            level = level,
            stars = stars
        )
        
        val id = gameScoreDao.insertGameScore(gameScore)
        
        // Update child's total score and games count
        childProgressDao.addGameScore(childId, score)
        updateChildActivity(childId)
        
        return id
    }
    
    suspend fun getHighScore(childId: Long, gameType: String): Int {
        return gameScoreDao.getHighScore(childId, gameType) ?: 0
    }
    
    // ============= Statistics Operations =============
    
    suspend fun getChildStatistics(childId: Long): ChildStatistics? {
        val child = childProgressDao.getChildById(childId) ?: return null
        val totalDrawings = drawingHistoryDao.getTotalDrawingsCount(childId)
        val completedDrawings = drawingHistoryDao.getCompletedDrawingsCount(childId)
        val avgAccuracy = drawingHistoryDao.getAverageAccuracy(childId) ?: 0.0
        val totalGames = gameScoreDao.getTotalGamesPlayed(childId)
        val avgStars = gameScoreDao.getAverageStars(childId) ?: 0.0
        
        return ChildStatistics(
            child = child,
            totalDrawings = totalDrawings,
            completedDrawings = completedDrawings,
            averageDrawingAccuracy = avgAccuracy,
            totalGames = totalGames,
            averageStars = avgStars
        )
    }
}

/**
 * Data class for child statistics
 */
data class ChildStatistics(
    val child: ChildProgress,
    val totalDrawings: Int,
    val completedDrawings: Int,
    val averageDrawingAccuracy: Double,
    val totalGames: Int,
    val averageStars: Double
)
