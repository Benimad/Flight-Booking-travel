package com.chatway.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        initializeFcmToken()
    }

    private fun initializeFcmToken() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                notificationRepository.updateFcmToken()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _notificationsEnabled.value = enabled
                notificationRepository.enableNotifications(enabled)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun subscribeToChatNotifications(conversationId: String) {
        viewModelScope.launch {
            try {
                notificationRepository.subscribeToChatNotifications(conversationId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun sendNotificationToUser(
        recipientId: String,
        senderName: String,
        senderPhoto: String?,
        messageText: String,
        conversationId: String
    ) {
        viewModelScope.launch {
            try {
                notificationRepository.sendNotificationToUser(
                    recipientId = recipientId,
                    senderName = senderName,
                    senderPhoto = senderPhoto,
                    messageText = messageText,
                    conversationId = conversationId
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}