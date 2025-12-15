package com.example.kidslearning.viewmodel

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.data.models.Letter
import com.example.kidslearning.data.repository.AlphabetRepository
import com.example.kidslearning.data.repository.ProgressRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel for Memory Game
 */
class MemoryGameViewModel(private val context: Context) : ViewModel() {
    
    private val alphabetRepository = AlphabetRepository(context)
    private val progressRepository = ProgressRepository(context)
    
    private val _cards = mutableStateListOf<MemoryCard>()
    val cards: List<MemoryCard> = _cards
    
    private val _flippedCards = mutableStateListOf<Int>()
    private val _matchedCards = mutableStateListOf<Int>()
    
    private val _moves = mutableStateOf(0)
    val moves: State<Int> = _moves
    
    private val _matches = mutableStateOf(0)
    val matches: State<Int> = _matches
    
    private val _gameCompleted = mutableStateOf(false)
    val gameCompleted: State<Boolean> = _gameCompleted
    
    private val _canFlip = mutableStateOf(true)
    val canFlip: State<Boolean> = _canFlip
    
    private val _startTime = mutableStateOf(0L)
    private var totalPairs = 0
    
    /**
     * Start a new memory game
     */
    fun startGame(alphabetType: AlphabetType, pairCount: Int = 6) {
        viewModelScope.launch {
            totalPairs = pairCount
            _moves.value = 0
            _matches.value = 0
            _gameCompleted.value = false
            _startTime.value = System.currentTimeMillis()
            
            // Load letters
            val letters = alphabetRepository.getLetters(alphabetType)
                .shuffled()
                .take(pairCount)
            
            // Create pairs of cards
            val cardList = mutableListOf<MemoryCard>()
            letters.forEachIndexed { index, letter ->
                // Add two identical cards
                cardList.add(MemoryCard(id = index * 2, letter = letter, pairId = index))
                cardList.add(MemoryCard(id = index * 2 + 1, letter = letter, pairId = index))
            }
            
            // Shuffle cards
            _cards.clear()
            _cards.addAll(cardList.shuffled())
            
            _flippedCards.clear()
            _matchedCards.clear()
        }
    }
    
    /**
     * Flip a card
     */
    fun flipCard(cardId: Int) {
        if (!_canFlip.value) return
        if (_flippedCards.contains(cardId)) return
        if (_matchedCards.contains(cardId)) return
        
        _flippedCards.add(cardId)
        
        // Check if two cards are flipped
        if (_flippedCards.size == 2) {
            _canFlip.value = false
            _moves.value++
            
            viewModelScope.launch {
                delay(800) // Show cards for a moment
                checkMatch()
            }
        }
    }
    
    /**
     * Check if flipped cards match
     */
    private suspend fun checkMatch() {
        val card1 = _cards.find { it.id == _flippedCards[0] }
        val card2 = _cards.find { it.id == _flippedCards[1] }
        
        if (card1 != null && card2 != null && card1.pairId == card2.pairId) {
            // Match found
            _matchedCards.addAll(_flippedCards)
            _matches.value++
            
            // Check if game is completed
            if (_matchedCards.size == _cards.size) {
                _gameCompleted.value = true
                saveScore()
            }
        }
        
        // Clear flipped cards
        _flippedCards.clear()
        _canFlip.value = true
    }
    
    /**
     * Check if card is flipped
     */
    fun isCardFlipped(cardId: Int): Boolean {
        return _flippedCards.contains(cardId) || _matchedCards.contains(cardId)
    }
    
    /**
     * Check if card is matched
     */
    fun isCardMatched(cardId: Int): Boolean {
        return _matchedCards.contains(cardId)
    }
    
    /**
     * Save game score
     */
    private fun saveScore() {
        viewModelScope.launch {
            val timeSpent = ((System.currentTimeMillis() - _startTime.value) / 1000).toInt()
            val score = calculateScore()
            
            // TODO: Get actual childId from user session
            val childId = 1L
            
            progressRepository.saveGameScore(
                childId = childId,
                gameType = "MEMORY",
                alphabetType = "MIXED",
                score = score,
                totalQuestions = totalPairs,
                correctAnswers = _matches.value,
                timeSpentSeconds = timeSpent
            )
        }
    }
    
    /**
     * Calculate final score
     */
    private fun calculateScore(): Int {
        // Score based on moves: fewer moves = higher score
        val movesPenalty = _moves.value - totalPairs
        val baseScore = totalPairs * 10
        val bonus = maxOf(0, baseScore - (movesPenalty * 2))
        return baseScore + bonus
    }
    
    /**
     * Reset game
     */
    fun resetGame() {
        _cards.clear()
        _flippedCards.clear()
        _matchedCards.clear()
        _moves.value = 0
        _matches.value = 0
        _gameCompleted.value = false
        _canFlip.value = true
    }
}

/**
 * Memory card data class
 */
data class MemoryCard(
    val id: Int,
    val letter: Letter,
    val pairId: Int
)
