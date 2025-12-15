package com.chatway.ui.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.repository.ProfileRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: com.chatway.domain.model.User? = null,
    val profilePhoto: String? = null,
    val name: String = "GORDX",
    val info: String = "<CODE BLOODED/>",
    val phoneNumber: String = "+91 00000 1234 00",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isUpdatingPhoto: Boolean = false,
    val isUpdatingName: Boolean = false,
    val isUpdatingInfo: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            try {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val profile = profileRepository.getUserProfile(currentUser.uid)
                    val domainUser = profile?.let {
                        com.chatway.domain.model.User(
                            uid = it.id,
                            name = it.name,
                            email = it.email,
                            photoUrl = it.profilePhoto ?: "",
                            profileImageUrl = it.profilePhoto ?: "",
                            bio = it.info,
                            about = it.info,
                            phoneNumber = it.phoneNumber ?: "",
                            phone = it.phoneNumber ?: "",
                            status = it.info,
                            isOnline = it.isOnline,
                            lastSeen = it.lastSeen,
                            fcmToken = it.fcmToken ?: "",
                            createdAt = it.createdAt
                        )
                    }
                    _uiState.value = _uiState.value.copy(
                        user = domainUser,
                        profilePhoto = profile?.profilePhoto,
                        name = profile?.name ?: "GORDX",
                        info = profile?.info ?: "<CODE BLOODED/>",
                        phoneNumber = profile?.phoneNumber ?: currentUser.phoneNumber ?: "+91 00000 1234 00",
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
                    errorMessage = e.message ?: "Failed to load profile"
                )
            }
        }
    }

    fun updateProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdatingPhoto = true, errorMessage = null)
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                val photoUrl = profileRepository.uploadProfilePhoto(currentUser.uid, uri)
                profileRepository.updateUserProfilePhoto(currentUser.uid, photoUrl)
                
                _uiState.value = _uiState.value.copy(
                    profilePhoto = photoUrl,
                    isUpdatingPhoto = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdatingPhoto = false,
                    errorMessage = e.message ?: "Failed to update profile photo"
                )
            }
        }
    }

    fun updateProfilePhotoFromBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdatingPhoto = true, errorMessage = null)
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                val photoUrl = profileRepository.uploadProfilePhotoFromBitmap(currentUser.uid, bitmap)
                profileRepository.updateUserProfilePhoto(currentUser.uid, photoUrl)
                
                _uiState.value = _uiState.value.copy(
                    profilePhoto = photoUrl,
                    isUpdatingPhoto = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdatingPhoto = false,
                    errorMessage = e.message ?: "Failed to update profile photo"
                )
            }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdatingPhoto = true, errorMessage = null)
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                // Delete current photo from storage if exists
                val currentPhotoUrl = _uiState.value.profilePhoto
                if (currentPhotoUrl != null) {
                    profileRepository.deleteProfilePhoto(currentPhotoUrl)
                }
                
                // Update user profile to remove photo
                profileRepository.updateUserProfilePhoto(currentUser.uid, null)
                
                _uiState.value = _uiState.value.copy(
                    profilePhoto = null,
                    isUpdatingPhoto = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdatingPhoto = false,
                    errorMessage = e.message ?: "Failed to remove profile photo"
                )
            }
        }
    }

    fun updateName(newName: String) {
        if (newName.isBlank() || newName.length > 30) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdatingName = true, errorMessage = null)
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                profileRepository.updateUserName(currentUser.uid, newName)
                
                _uiState.value = _uiState.value.copy(
                    name = newName,
                    isUpdatingName = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdatingName = false,
                    errorMessage = e.message ?: "Failed to update name"
                )
            }
        }
    }

    fun updateInfo(newInfo: String) {
        if (newInfo.length > 139) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdatingInfo = true, errorMessage = null)
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                profileRepository.updateUserInfo(currentUser.uid, newInfo)
                
                _uiState.value = _uiState.value.copy(
                    info = newInfo,
                    isUpdatingInfo = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdatingInfo = false,
                    errorMessage = e.message ?: "Failed to update info"
                )
            }
        }
    }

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

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun refreshProfile() {
        loadUserProfile()
    }

    fun takePhoto() {
        // Placeholder for camera functionality
        // Would be implemented with camera permission and intent
    }

    fun pickFromGallery() {
        // Placeholder for gallery functionality
        // Would be implemented with gallery intent
    }

    fun updateProfile(name: String, about: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }

                profileRepository.updateUserProfile(
                    userId = currentUser.uid,
                    name = name,
                    info = about,
                    profilePhoto = null
                )

                _uiState.value = _uiState.value.copy(
                    name = name,
                    info = about,
                    isLoading = false
                )

                // Reload the full profile to sync
                loadUserProfile()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to update profile"
                )
            }
        }
    }
}