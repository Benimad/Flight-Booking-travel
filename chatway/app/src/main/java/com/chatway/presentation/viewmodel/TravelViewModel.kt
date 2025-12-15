package com.chatway.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.model.TravelSettings
import com.chatway.data.model.TranslatedMessage
import com.chatway.data.repository.TravelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TravelViewModel @Inject constructor(
    private val travelRepository: TravelRepository
) : ViewModel() {
    
    private val _travelSettings = MutableStateFlow(TravelSettings())
    val travelSettings: StateFlow<TravelSettings> = _travelSettings.asStateFlow()
    
    private val _translatedMessages = MutableStateFlow<Map<String, TranslatedMessage>>(emptyMap())
    val translatedMessages: StateFlow<Map<String, TranslatedMessage>> = _translatedMessages.asStateFlow()
    
    private val _supportedLanguages = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val supportedLanguages: StateFlow<List<Pair<String, String>>> = _supportedLanguages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        loadTravelSettings()
        loadSupportedLanguages()
    }
    
    private fun loadTravelSettings() {
        viewModelScope.launch {
            _travelSettings.value = travelRepository.getTravelSettings()
        }
    }
    
    private fun loadSupportedLanguages() {
        viewModelScope.launch {
            _supportedLanguages.value = travelRepository.getSupportedLanguages()
        }
    }
    
    fun toggleTravelMode(enabled: Boolean) {
        viewModelScope.launch {
            val updated = _travelSettings.value.copy(isEnabled = enabled)
            travelRepository.updateTravelSettings(updated)
            _travelSettings.value = updated
        }
    }
    
    fun updateTargetLanguage(languageCode: String) {
        viewModelScope.launch {
            val updated = _travelSettings.value.copy(targetLanguage = languageCode)
            travelRepository.updateTravelSettings(updated)
            _travelSettings.value = updated
        }
    }
    
    fun translateMessage(messageId: String, text: String) {
        if (!_travelSettings.value.isEnabled || !_travelSettings.value.autoTranslate) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val translated = travelRepository.translateText(text, _travelSettings.value.targetLanguage)
                _translatedMessages.value = _translatedMessages.value + (messageId to translated)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun getTranslatedText(messageId: String): String? {
        return _translatedMessages.value[messageId]?.translatedText
    }
}