package com.chatway.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.model.CallHistoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class CallsUiState(
    val callHistory: List<CallHistoryItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class CallsViewModel(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallsUiState())
    val uiState: StateFlow<CallsUiState> = _uiState.asStateFlow()

    init {
        loadCallHistory()
    }

    private fun loadCallHistory() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                // Load call history from Firestore
                val callHistory = firestore.collection("users")
                    .document(currentUser.uid)
                    .collection("call_history")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(50)
                    .get()
                    .await()
                    .toObjects(CallHistoryItem::class.java)
                
                _uiState.value = _uiState.value.copy(
                    callHistory = callHistory.ifEmpty { getMockCallHistory() },
                    isLoading = false
                )
            } catch (e: Exception) {
                // Use mock data if Firestore fails
                _uiState.value = _uiState.value.copy(
                    callHistory = getMockCallHistory(),
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun clearCallHistory() {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser ?: return@launch
                
                // Clear call history in Firestore
                val batch = firestore.batch()
                val callHistoryRef = firestore.collection("users")
                    .document(currentUser.uid)
                    .collection("call_history")
                
                val documents = callHistoryRef.get().await()
                documents.forEach { document ->
                    batch.delete(document.reference)
                }
                
                batch.commit().await()
                
                // Update UI state
                _uiState.value = _uiState.value.copy(callHistory = emptyList())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun addCallToHistory(callHistoryItem: CallHistoryItem) {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser ?: return@launch
                
                // Add call to Firestore
                firestore.collection("users")
                    .document(currentUser.uid)
                    .collection("call_history")
                    .document(callHistoryItem.id)
                    .set(callHistoryItem)
                    .await()
                
                // Update local state
                val updatedHistory = listOf(callHistoryItem) + _uiState.value.callHistory
                _uiState.value = _uiState.value.copy(callHistory = updatedHistory)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    private fun getMockCallHistory(): List<CallHistoryItem> = listOf(
        CallHistoryItem(
            id = "call_1",
            contactId = "user_1",
            contactName = "gurmeet",
            contactPhoto = null,
            isVideo = false,
            isIncoming = true,
            isMissed = false,
            duration = 480000L, // 8 minutes
            timestamp = System.currentTimeMillis() - 3600000, // 1 hour ago
            callQuality = "good"
        ),
        CallHistoryItem(
            id = "call_2",
            contactId = "user_2",
            contactName = "Sujeet",
            contactPhoto = null,
            isVideo = true,
            isIncoming = false,
            isMissed = false,
            duration = 1200000L, // 20 minutes
            timestamp = System.currentTimeMillis() - 86400000, // 1 day ago
            callQuality = "good"
        ),
        CallHistoryItem(
            id = "call_3",
            contactId = "user_3",
            contactName = "Jitendra",
            contactPhoto = null,
            isVideo = false,
            isIncoming = true,
            isMissed = true,
            duration = 0L,
            timestamp = System.currentTimeMillis() - 259200000L, // 3 days ago
            callQuality = "poor"
        ),
        CallHistoryItem(
            id = "call_4",
            contactId = "user_4",
            contactName = "Abhishek",
            contactPhoto = null,
            isVideo = true,
            isIncoming = false,
            isMissed = false,
            duration = 900000L, // 15 minutes
            timestamp = System.currentTimeMillis() - 432000000L, // 5 days ago
            callQuality = "fair"
        ),
        CallHistoryItem(
            id = "call_5",
            contactId = "user_5",
            contactName = "Shivam",
            contactPhoto = null,
            isVideo = false,
            isIncoming = true,
            isMissed = true,
            duration = 0L,
            timestamp = System.currentTimeMillis() - 604800000L, // 1 week ago
            callQuality = "poor"
        ),
        CallHistoryItem(
            id = "call_6",
            contactId = "user_6",
            contactName = "Animesh",
            contactPhoto = null,
            isVideo = true,
            isIncoming = false,
            isMissed = false,
            duration = 300000L, // 5 minutes
            timestamp = System.currentTimeMillis() - 1209600000L, // 2 weeks ago
            callQuality = "good"
        )
    )

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}