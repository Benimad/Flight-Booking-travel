package com.chatway.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.domain.model.Conversation
import com.chatway.domain.model.User
import com.chatway.domain.repository.ChatRepository
import com.chatway.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val authRepository: com.chatway.domain.repository.AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _searchResults = MutableStateFlow<List<User>>(emptyList())
    val searchResults: StateFlow<List<User>> = _searchResults.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadCurrentUser()
        loadConversations()
        loadUsers()
    }

    private fun loadCurrentUser() {
        // This would typically get the current user from auth repository
        // For now, we'll assume it's handled elsewhere
    }

    fun loadConversations() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                // Get current user ID from auth repository
                val currentUserId = authRepository.getCurrentUserId()
                if (currentUserId == null) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    return@launch
                }

                chatRepository.getUserConversations(currentUserId).collect { conversationList ->
                    _conversations.value = conversationList
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun loadUsers() {
        viewModelScope.launch {
            try {
                userRepository.getAllUsers().collect { userList ->
                    _users.value = userList
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun searchUsers(query: String) {
        _searchQuery.value = query

        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSearching = true)

            val result = userRepository.searchUsers(query)
            result.fold(
                onSuccess = { users ->
                    _searchResults.value = users
                    _uiState.value = _uiState.value.copy(isSearching = false)
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        error = "Search failed: ${exception.message}"
                    )
                }
            )
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val error: String? = null
)