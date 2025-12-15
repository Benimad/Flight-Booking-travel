package com.example.kidslearning.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.data.models.Letter
import com.example.kidslearning.data.repository.AlphabetRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for managing alphabet data and UI state
 */
class AlphabetViewModel(context: Context) : ViewModel() {

    private val repository = AlphabetRepository(context)

    private val _letters = MutableLiveData<List<Letter>>()
    val letters: LiveData<List<Letter>> = _letters

    private val _currentLetter = MutableLiveData<Letter?>()
    val currentLetter: LiveData<Letter?> = _currentLetter

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    /**
     * Load letters for specific alphabet type
     */
    fun loadLetters(type: AlphabetType) {
        viewModelScope.launch {
            _isLoading.value = true
            _letters.value = repository.getLetters(type)
            _isLoading.value = false
        }
    }

    /**
     * Select a specific letter
     */
    fun selectLetter(letter: Letter) {
        _currentLetter.value = letter
    }

    /**
     * Get letter by ID
     */
    fun getLetterById(id: String): Letter? {
        return _letters.value?.find { it.id == id }
    }
    
    /**
     * Get color for letter tile
     */
    fun getLetterColor(index: Int): Long {
        return repository.getLetterColor(index)
    }
    
    /**
     * Clear current letter selection
     */
    fun clearSelection() {
        _currentLetter.value = null
    }
}
