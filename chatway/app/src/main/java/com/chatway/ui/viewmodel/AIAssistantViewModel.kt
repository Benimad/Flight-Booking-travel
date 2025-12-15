package com.chatway.ui.viewmodel

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AIMessage(
    val id: String = "",
    val text: String = "",
    val content: String = "",
    val isFromUser: Boolean = false,
    val timestamp: String = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
    val suggestions: List<String> = emptyList()
)

data class AIQuickAction(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val action: String
)

data class AIAssistantUiState(
    val messages: List<AIMessage> = emptyList(),
    val currentMessage: String = "",
    val isTyping: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val action: String? = null
)

@HiltViewModel
class AIAssistantViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(AIAssistantUiState())
    val uiState: StateFlow<AIAssistantUiState> = _uiState.asStateFlow()
    
    private val _messages = MutableStateFlow<List<AIMessage>>(emptyList())
    val messages: StateFlow<List<AIMessage>> = _messages.asStateFlow()
    
    fun updateCurrentMessage(message: String) {
        _uiState.value = _uiState.value.copy(currentMessage = message)
    }
    
    fun sendMessage(message: String) {
        if (message.isBlank()) return
        
        viewModelScope.launch {
            val userMessage = AIMessage(
                id = System.currentTimeMillis().toString(),
                text = message,
                content = message,
                isFromUser = true
            )
            
            val currentMessages = _messages.value.toMutableList()
            currentMessages.add(userMessage)
            _messages.value = currentMessages
            
            _uiState.value = _uiState.value.copy(
                currentMessage = "",
                isTyping = true
            )
            
            simulateAIResponse(message)
        }
    }
    
    private fun simulateAIResponse(userMessage: String) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500)
            
            val aiMessage = AIMessage(
                id = System.currentTimeMillis().toString(),
                text = "I'm thinking about your message: \"$userMessage\"",
                content = "I'm thinking about your message: \"$userMessage\"",
                isFromUser = false
            )
            
            val currentMessages = _messages.value.toMutableList()
            currentMessages.add(aiMessage)
            _messages.value = currentMessages
            
            _uiState.value = _uiState.value.copy(isTyping = false)
        }
    }
    
    fun clearConversation() {
        viewModelScope.launch {
            _messages.value = emptyList()
            _uiState.value = AIAssistantUiState()
        }
    }
}
