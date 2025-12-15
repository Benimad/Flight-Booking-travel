package com.chatway.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.repository.ProfileRepository
import com.chatway.ui.theme.ThemeManager
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val profilePhoto: String? = null,
    val name: String = "GORDX",
    val info: String = "<CODE BLOODED/>",
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val auth: FirebaseAuth,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val themeManager = ThemeManager(context)
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    init {
        loadUserData()
        observeThemeChanges()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            try {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val profile = profileRepository.getUserProfile(currentUser.uid)
                    _uiState.value = _uiState.value.copy(
                        profilePhoto = profile?.profilePhoto,
                        name = profile?.name ?: "GORDX",
                        info = profile?.info ?: "<CODE BLOODED/>",
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "User not authenticated"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load user data"
                )
            }
        }
    }

    private fun observeThemeChanges() {
        viewModelScope.launch {
            themeManager.isDarkMode.collect { isDark ->
                _isDarkMode.value = isDark
                _uiState.value = _uiState.value.copy(isDarkMode = isDark)
            }
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            try {
                themeManager.toggleDarkMode()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to toggle dark mode"
                )
            }
        }
    }

    fun setDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            try {
                themeManager.setDarkMode(isDark)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to set dark mode"
                )
            }
        }
    }

    fun refreshUserData() {
        loadUserData()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun toggleNotifications() {
        _notificationsEnabled.value = !_notificationsEnabled.value
        _uiState.value = _uiState.value.copy(notificationsEnabled = _notificationsEnabled.value)
    }

    // Settings navigation handlers
    fun onAccountSettingsClicked() {
        // Navigate to account settings
        // This would be handled by the navigation component in the UI
    }

    fun onChatSettingsClicked() {
        // Navigate to chat settings
        // Handle chat theme, wallpapers, chat history settings
    }

    fun onNotificationSettingsClicked() {
        // Navigate to notification settings
        // Handle message tones, notification preferences
    }

    fun onStorageSettingsClicked() {
        // Navigate to storage and data settings
        // Handle network usage, auto-download settings
    }

    fun onHelpClicked() {
        // Navigate to help center
        // Open help documentation, contact support
    }

    fun onInviteFriendsClicked() {
        // Share app with friends
        // Open share dialog with app link
    }

    // Account management
    fun logout() {
        viewModelScope.launch {
            try {
                auth.signOut()
                // Clear local data if needed
                // profileRepository.clearLocalData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to logout"
                )
            }
        }
    }

    // Privacy settings
    fun updatePrivacySetting(setting: String, value: Boolean) {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                // Update privacy setting in Firestore
                // profileRepository.updatePrivacySetting(currentUser.uid, setting, value)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to update privacy setting"
                )
            }
        }
    }

    // Notification settings
    fun updateNotificationSetting(setting: String, value: Boolean) {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                // Update notification setting in Firestore and local preferences
                // profileRepository.updateNotificationSetting(currentUser.uid, setting, value)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to update notification setting"
                )
            }
        }
    }

    // Storage settings
    fun updateStorageSetting(setting: String, value: Any) {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                // Update storage setting in Firestore and local preferences
                // profileRepository.updateStorageSetting(currentUser.uid, setting, value)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to update storage setting"
                )
            }
        }
    }

    // Chat settings
    fun updateChatSetting(setting: String, value: Any) {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                // Update chat setting in Firestore and local preferences
                // profileRepository.updateChatSetting(currentUser.uid, setting, value)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to update chat setting"
                )
            }
        }
    }
}