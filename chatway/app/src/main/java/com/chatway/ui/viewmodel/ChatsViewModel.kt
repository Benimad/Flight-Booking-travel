package com.chatway.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.model.*
import com.chatway.data.model.toDomain
import com.chatway.data.repository.*
import com.chatway.utils.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatsUiState(
    val conversations: List<com.chatway.domain.model.Conversation> = emptyList(),
    val stories: List<Story> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedTab: Int = 0
)

@HiltViewModel
class ChatsViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ChatsUiState())
    val uiState: StateFlow<ChatsUiState> = _uiState.asStateFlow()
    
    val isConnected: StateFlow<Boolean> = networkMonitor.isConnected.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )
    
    init {
        loadChats()
        loadStories()
        loadCalls()
    }
    
    private fun loadChats() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                chatRepository.getConversations("current_user").collect { conversations ->
                    _uiState.update { 
                        it.copy(
                            conversations = conversations.map { conv -> conv.toDomain() },
                            isLoading = false,
                            error = null
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to load chats"
                    ) 
                }
            }
        }
    }
    
    private fun loadStories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Mock data for stories - replace with actual repository call
                val mockStories = listOf(
                    Story(
                        id = "my_story",
                        userId = "current_user",
                        userName = "My Status",
                        userPhotoUrl = "https://example.com/my_photo.jpg",
                        timestamp = "Tap to add status update",
                        isMyStory = true
                    ),
                    Story(
                        id = "story_1",
                        userId = "user_1",
                        userName = "GORDX",
                        userPhotoUrl = "https://example.com/user1.jpg",
                        timestamp = "Today, 10:30 AM",
                        isViewed = false
                    ),
                    Story(
                        id = "story_2",
                        userId = "user_2",
                        userName = "Anuj",
                        userPhotoUrl = "https://example.com/user2.jpg",
                        timestamp = "Today, 9:15 AM",
                        isViewed = true
                    ),
                    Story(
                        id = "story_3",
                        userId = "user_3",
                        userName = "Rashbihari",
                        userPhotoUrl = "https://example.com/user3.jpg",
                        timestamp = "Yesterday, 8:45 PM",
                        isViewed = false
                    ),
                    Story(
                        id = "story_4",
                        userId = "user_4",
                        userName = "Shivam",
                        userPhotoUrl = "https://example.com/user4.jpg",
                        timestamp = "Yesterday, 7:20 PM",
                        isViewed = true
                    ),
                    Story(
                        id = "story_5",
                        userId = "user_5",
                        userName = "Gurmeet",
                        userPhotoUrl = "https://example.com/user5.jpg",
                        timestamp = "Yesterday, 6:10 PM",
                        isViewed = false
                    )
                )
                
                _uiState.update { it.copy(stories = mockStories, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to load stories", isLoading = false) }
            }
        }
    }
    
    private fun loadCalls() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Mock data for calls - replace with actual repository call
                val mockCalls = listOf(
                    CallLog(
                        id = "call_1",
                        userId = "user_5",
                        userName = "gurmeet",
                        userPhotoUrl = "https://example.com/user5.jpg",
                        timestamp = "Today, 18:30",
                        duration = "5:23",
                        isIncoming = false,
                        isMissed = false,
                        isVideoCall = false
                    ),
                    CallLog(
                        id = "call_2",
                        userId = "user_6",
                        userName = "Sujeet",
                        userPhotoUrl = "https://example.com/user6.jpg",
                        timestamp = "Yesterday 03:15 (4)",
                        duration = "12:45",
                        isIncoming = true,
                        isMissed = true,
                        isVideoCall = false
                    ),
                    CallLog(
                        id = "call_3",
                        userId = "user_7",
                        userName = "Jitendra",
                        userPhotoUrl = "https://example.com/user7.jpg",
                        timestamp = "20 March 08:30 (2)",
                        duration = "8:15",
                        isIncoming = false,
                        isMissed = false,
                        isVideoCall = true
                    ),
                    CallLog(
                        id = "call_4",
                        userId = "user_8",
                        userName = "Abhishek",
                        userPhotoUrl = "https://example.com/user8.jpg",
                        timestamp = "19 March 12:30 (5)",
                        duration = "3:42",
                        isIncoming = true,
                        isMissed = true,
                        isVideoCall = false
                    ),
                    CallLog(
                        id = "call_5",
                        userId = "user_4",
                        userName = "Shivam",
                        userPhotoUrl = "https://example.com/user4.jpg",
                        timestamp = "15 March 17:30 (2)",
                        duration = "15:20",
                        isIncoming = false,
                        isMissed = false,
                        isVideoCall = false
                    ),
                    CallLog(
                        id = "call_6",
                        userId = "user_9",
                        userName = "Animesh",
                        userPhotoUrl = "https://example.com/user9.jpg",
                        timestamp = "14 January 18:30 (2)",
                        duration = "7:33",
                        isIncoming = true,
                        isMissed = false,
                        isVideoCall = true
                    )
                )
                
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to load calls", isLoading = false) }
            }
        }
    }
    
    fun refreshData() {
        loadChats()
        loadStories()
        loadCalls()
    }
    
    fun markConversationAsRead(conversationId: String) {
        viewModelScope.launch {
            try {
                chatRepository.markMessagesAsRead(conversationId, "current_user")
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to mark as read") }
            }
        }
    }
    
    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            try {
                // Implementation depends on your repository - this is a placeholder
                // chatRepository.deleteConversation(conversationId)
                _uiState.update { currentState ->
                    currentState.copy(
                        conversations = currentState.conversations.filter { it.id != conversationId }
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to delete conversation") }
            }
        }
    }
    
    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
    
    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }
}