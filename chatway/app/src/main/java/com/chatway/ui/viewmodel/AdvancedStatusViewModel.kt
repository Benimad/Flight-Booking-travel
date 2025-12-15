package com.chatway.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class StatusType {
    TEXT, IMAGE, VIDEO, AUDIO
}

enum class StatusCategory(val displayName: String) {
    ALL("All"),
    RECENT("Recent"),
    VIEWED("Viewed"),
    CLOSE_FRIENDS("Close Friends"),
    MUTED("Muted")
}

data class StatusReaction(
    val emoji: String = "",
    val userId: String = "",
    val userName: String = ""
)

data class MyStatus(
    val avatarUrl: String = "",
    val viewCount: Int = 0,
    val viewProgress: Float = 0f,
    val timeAgo: String = "Now"
)

data class AdvancedStatus(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val avatarUrl: String = "",
    val type: StatusType = StatusType.TEXT,
    val content: String = "",
    val preview: String = "",
    val mediaUrl: String? = null,
    val timeAgo: String = "Just now",
    val isViewed: Boolean = false,
    val isOnline: Boolean = false,
    val statusCount: Int = 1,
    val viewedCount: Int = 0,
    val currentIndex: Int = 0,
    val reactions: List<StatusReaction> = emptyList()
)

data class AdvancedStatusUiState(
    val myStatus: MyStatus? = null,
    val allStatuses: List<AdvancedStatus> = emptyList(),
    val filteredStatuses: List<AdvancedStatus> = emptyList(),
    val selectedCategory: StatusCategory = StatusCategory.ALL,
    val viewingStatus: AdvancedStatus? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdvancedStatusViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(AdvancedStatusUiState())
    val uiState: StateFlow<AdvancedStatusUiState> = _uiState.asStateFlow()
    
    fun loadStatuses() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            kotlinx.coroutines.delay(1000)
            
            val sampleStatuses = listOf(
                AdvancedStatus(
                    id = "1",
                    userName = "John Doe",
                    content = "Having fun at the beach",
                    timeAgo = "1 hour ago",
                    avatarUrl = ""
                ),
                AdvancedStatus(
                    id = "2",
                    userName = "Jane Smith",
                    content = "Coffee time",
                    timeAgo = "30 mins ago",
                    avatarUrl = ""
                )
            )
            
            val myStatus = MyStatus(
                viewCount = 42,
                viewProgress = 0.5f,
                timeAgo = "Now"
            )
            
            _uiState.value = _uiState.value.copy(
                myStatus = myStatus,
                allStatuses = sampleStatuses,
                filteredStatuses = sampleStatuses,
                isLoading = false
            )
        }
    }
    
    fun viewMyStatus() {
        
    }
    
    fun selectCategory(category: StatusCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        
        val filtered = if (category == StatusCategory.ALL) {
            _uiState.value.allStatuses
        } else {
            _uiState.value.allStatuses
        }
        
        _uiState.value = _uiState.value.copy(filteredStatuses = filtered)
    }
    
    fun viewStatus(status: AdvancedStatus) {
        _uiState.value = _uiState.value.copy(viewingStatus = status)
    }
    
    fun showStatusOptions(status: AdvancedStatus) {
        
    }
    
    fun closeStatusViewer() {
        _uiState.value = _uiState.value.copy(viewingStatus = null)
    }
    
    fun nextStatus() {
        val currentStatus = _uiState.value.viewingStatus ?: return
        val currentIndex = _uiState.value.filteredStatuses.indexOfFirst { it.id == currentStatus.id }
        
        if (currentIndex < _uiState.value.filteredStatuses.size - 1) {
            _uiState.value = _uiState.value.copy(
                viewingStatus = _uiState.value.filteredStatuses[currentIndex + 1]
            )
        }
    }
    
    fun previousStatus() {
        val currentStatus = _uiState.value.viewingStatus ?: return
        val currentIndex = _uiState.value.filteredStatuses.indexOfFirst { it.id == currentStatus.id }
        
        if (currentIndex > 0) {
            _uiState.value = _uiState.value.copy(
                viewingStatus = _uiState.value.filteredStatuses[currentIndex - 1]
            )
        }
    }
    
    fun reactToStatus(reaction: String) {
        viewModelScope.launch {
            
        }
    }
}
