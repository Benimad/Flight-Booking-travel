package com.chatway.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.model.AutoTranslationSettings
import com.chatway.data.repository.AutoTranslationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoTranslationViewModel @Inject constructor(
    private val autoTranslationRepository: AutoTranslationRepository
) : ViewModel() {
    
    private val _translatedMessages = MutableStateFlow<Map<String, String>>(emptyMap())
    val translatedMessages: StateFlow<Map<String, String>> = _translatedMessages.asStateFlow()
    
    private val _settings = MutableStateFlow<Map<String, AutoTranslationSettings>>(emptyMap())
    val settings: StateFlow<Map<String, AutoTranslationSettings>> = _settings.asStateFlow()
    
    fun translateMessage(messageId: String, text: String, conversationId: String) {
        viewModelScope.launch {
            val settings = _settings.value[conversationId]
            if (settings?.isEnabled == true) {
                val translated = autoTranslationRepository.translateMessage(text, settings.myLanguage)
                _translatedMessages.value = _translatedMessages.value + (messageId to translated)
            }
        }
    }
    
    fun updateSettings(conversationId: String, settings: AutoTranslationSettings) {
        viewModelScope.launch {
            autoTranslationRepository.updateSettings(settings)
            _settings.value = _settings.value + (conversationId to settings)
        }
    }
    
    fun getTranslatedText(messageId: String): String? {
        return _translatedMessages.value[messageId]
    }
}