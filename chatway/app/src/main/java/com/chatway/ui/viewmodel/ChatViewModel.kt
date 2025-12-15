package com.chatway.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.domain.model.Conversation
import com.chatway.domain.model.Message
import com.chatway.domain.model.MessageType
import com.chatway.domain.model.User
import com.chatway.data.repository.ChatRepository
import com.chatway.data.repository.UserRepository
import com.chatway.domain.repository.AuthRepository
import com.chatway.data.mapper.toDomain
import com.chatway.data.mapper.toData
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class NetworkState(
    val isConnected: Boolean = true
)

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val currentUser: User? = null,
    val otherUser: User? = null,
    val isLoading: Boolean = false,
    val isTyping: Boolean = false,
    val typingUsers: List<String> = emptyList(),
    val messageText: String = "",
    val isOnline: Boolean = false,
    val currentConversation: Conversation? = null,
    val currentMessage: String = "",
    val isOtherUserTyping: Boolean = false,
    val messageToReply: Message? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()
    
    private val _networkState = MutableStateFlow(NetworkState())
    val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

    private var typingJob: Job? = null
    private var conversationId: String = ""

    fun initializeChat(conversationId: String, otherUserId: String) {
        this.conversationId = conversationId
        
        viewModelScope.launch {
            // Load current user
            userRepository.getCurrentUser().map { it?.toDomain() }.collect { user ->
                _uiState.value = _uiState.value.copy(currentUser = user)
            }
        }

        viewModelScope.launch {
            // Load other user
            userRepository.getUserByIdFlow(otherUserId).map { it?.toDomain() }.collect { user ->
                _uiState.value = _uiState.value.copy(
                    otherUser = user,
                    isOnline = user?.isOnline == true
                )
            }
        }

        viewModelScope.launch {
            // Load messages
            _uiState.value = _uiState.value.copy(isLoading = true)
            chatRepository.getMessages(conversationId).map { it.map { msg -> msg.toDomain() } }.collect { messages ->
                _uiState.value = _uiState.value.copy(
                    messages = messages,
                    isLoading = false
                )
                
                // Mark messages as read
                val currentUserId = _uiState.value.currentUser?.uid
                if (currentUserId != null) {
                    chatRepository.markMessagesAsRead(conversationId, currentUserId)
                }
            }
        }

        viewModelScope.launch {
            // Listen for typing indicators
            chatRepository.getTypingUsers(conversationId).collect { typingUsers ->
                _uiState.value = _uiState.value.copy(typingUsers = typingUsers)
            }
        }
    }

    fun updateMessageText(text: String) {
        _uiState.value = _uiState.value.copy(messageText = text)
        
        // Handle typing indicator
        if (text.isNotEmpty() && !_uiState.value.isTyping) {
            startTyping()
        } else if (text.isEmpty() && _uiState.value.isTyping) {
            stopTyping()
        }
    }

    fun updateCurrentMessage(text: String) {
        _uiState.value = _uiState.value.copy(currentMessage = text)
    }

    fun loadConversation(conversationId: String) {
        this.conversationId = conversationId
        _uiState.value = _uiState.value.copy(
            currentConversation = Conversation(id = conversationId)
        )
        viewModelScope.launch {
            chatRepository.getMessages(conversationId).map { it.map { msg -> msg.toDomain() } }.collect { messages ->
                _uiState.value = _uiState.value.copy(messages = messages)
            }
        }
    }

    fun setReplyMessage(message: Message) {
        _uiState.value = _uiState.value.copy(messageToReply = message)
    }

    fun clearReplyMessage() {
        _uiState.value = _uiState.value.copy(messageToReply = null)
    }

    fun sendMessage() {
        val messageText = _uiState.value.currentMessage.ifEmpty { _uiState.value.messageText }.trim()
        if (messageText.isEmpty()) return

        val message = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            text = messageText,
            type = MessageType.TEXT
        )

        viewModelScope.launch {
            chatRepository.sendMessage(message.toData())
            _uiState.value = _uiState.value.copy(messageText = "", currentMessage = "")
            stopTyping()
        }
    }

    fun sendImageMessage(imageUri: String, caption: String = "") {
        viewModelScope.launch {
            chatRepository.sendImageMessage(conversationId, imageUri, caption)
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            chatRepository.deleteMessage(messageId)
        }
    }

    private fun startTyping() {
        _uiState.value = _uiState.value.copy(isTyping = true)
        
        viewModelScope.launch {
            chatRepository.updateTypingStatus(conversationId, true)
        }

        // Auto-stop typing after 3 seconds of inactivity
        typingJob?.cancel()
        typingJob = viewModelScope.launch {
            delay(3000)
            stopTyping()
        }
    }

    private fun stopTyping() {
        _uiState.value = _uiState.value.copy(isTyping = false)
        
        viewModelScope.launch {
            chatRepository.updateTypingStatus(conversationId, false)
        }
        
        typingJob?.cancel()
    }

    fun loadChat(userId: String) {
        // Create or get conversation with this user
        viewModelScope.launch {
            val currentUserId = _uiState.value.currentUser?.uid ?: return@launch
            val conversation = chatRepository.getOrCreateConversation(currentUserId, userId)
            initializeChat(conversation.id, userId)
        }
    }

    fun sendMessage(content: String, type: MessageType, mediaUrl: String) {
        if (content.isEmpty() && mediaUrl.isEmpty()) return

        val message = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            text = content,
            content = content,
            type = type,
            mediaUrl = mediaUrl,
            replyToContent = _uiState.value.messageToReply?.content
        )

        viewModelScope.launch {
            chatRepository.sendMessage(message.toData())
            _uiState.value = _uiState.value.copy(
                messageText = "",
                currentMessage = "",
                messageToReply = null
            )
            stopTyping()
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (_uiState.value.isTyping) {
            viewModelScope.launch {
                chatRepository.updateTypingStatus(conversationId, false)
            }
        }
    }
}