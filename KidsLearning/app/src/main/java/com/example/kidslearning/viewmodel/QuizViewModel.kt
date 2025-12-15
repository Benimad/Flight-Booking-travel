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
 * ViewModel for Quiz Game
 */
class QuizViewModel(private val context: Context) : ViewModel() {
    
    private val alphabetRepository = AlphabetRepository(context)
    private val progressRepository = ProgressRepository(context)
    
    private val _currentQuestion = mutableStateOf<QuizQuestion?>(null)
    val currentQuestion: State<QuizQuestion?> = _currentQuestion
    
    private val _questionNumber = mutableStateOf(0)
    val questionNumber: State<Int> = _questionNumber
    
    private val _totalQuestions = mutableStateOf(10)
    val totalQuestions: State<Int> = _totalQuestions
    
    private val _score = mutableStateOf(0)
    val score: State<Int> = _score
    
    private val _correctAnswers = mutableStateOf(0)
    val correctAnswers: State<Int> = _correctAnswers
    
    private val _isAnswered = mutableStateOf(false)
    val isAnswered: State<Boolean> = _isAnswered
    
    private val _selectedAnswer = mutableStateOf<String?>(null)
    val selectedAnswer: State<String?> = _selectedAnswer
    
    private val _gameCompleted = mutableStateOf(false)
    val gameCompleted: State<Boolean> = _gameCompleted
    
    private val _startTime = mutableStateOf(0L)
    private var allLetters = listOf<Letter>()
    
    /**
     * Start a new quiz game
     */
    fun startQuiz(alphabetType: AlphabetType, questionCount: Int = 10) {
        viewModelScope.launch {
            _totalQuestions.value = questionCount
            _questionNumber.value = 0
            _score.value = 0
            _correctAnswers.value = 0
            _gameCompleted.value = false
            _startTime.value = System.currentTimeMillis()
            
            // Load letters
            allLetters = alphabetRepository.getLetters(alphabetType)
            
            // Generate first question
            nextQuestion()
        }
    }
    
    /**
     * Generate next question
     */
    fun nextQuestion() {
        if (_questionNumber.value >= _totalQuestions.value) {
            completeGame()
            return
        }
        
        _questionNumber.value++
        _isAnswered.value = false
        _selectedAnswer.value = null
        
        // Get random letter for question
        val correctLetter = allLetters.random()
        
        // Generate 3 wrong answers
        val wrongAnswers = allLetters
            .filter { it.character != correctLetter.character }
            .shuffled()
            .take(3)
        
        // Create options and shuffle
        val options = (wrongAnswers + correctLetter).shuffled()
        
        _currentQuestion.value = QuizQuestion(
            question = "Quelle est cette lettre ?",
            correctLetter = correctLetter,
            options = options,
            questionType = QuizQuestionType.FIND_LETTER
        )
    }
    
    /**
     * Submit answer
     */
    fun submitAnswer(answer: String) {
        if (_isAnswered.value) return
        
        _isAnswered.value = true
        _selectedAnswer.value = answer
        
        val isCorrect = answer == _currentQuestion.value?.correctLetter?.character
        
        if (isCorrect) {
            _correctAnswers.value++
            _score.value += 10
        }
    }
    
    /**
     * Complete the game
     */
    private fun completeGame() {
        _gameCompleted.value = true
        
        // Save score to database
        viewModelScope.launch {
            val timeSpent = ((System.currentTimeMillis() - _startTime.value) / 1000).toInt()
            
            // TODO: Get actual childId from user session
            val childId = 1L
            
            progressRepository.saveGameScore(
                childId = childId,
                gameType = "QUIZ",
                alphabetType = "MIXED",
                score = _score.value,
                totalQuestions = _totalQuestions.value,
                correctAnswers = _correctAnswers.value,
                timeSpentSeconds = timeSpent
            )
        }
    }
    
    /**
     * Reset game
     */
    fun resetGame() {
        _currentQuestion.value = null
        _questionNumber.value = 0
        _score.value = 0
        _correctAnswers.value = 0
        _isAnswered.value = false
        _selectedAnswer.value = null
        _gameCompleted.value = false
    }
}

/**
 * Quiz question data class
 */
data class QuizQuestion(
    val question: String,
    val correctLetter: Letter,
    val options: List<Letter>,
    val questionType: QuizQuestionType
)

/**
 * Quiz question types
 */
enum class QuizQuestionType {
    FIND_LETTER,
    FIND_SOUND,
    FIND_WORD
}
