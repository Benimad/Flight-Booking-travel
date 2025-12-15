package com.example.kidslearning.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Factory for creating AlphabetViewModel with Context
 */
class AlphabetViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AlphabetViewModel::class.java)) {
            return AlphabetViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
