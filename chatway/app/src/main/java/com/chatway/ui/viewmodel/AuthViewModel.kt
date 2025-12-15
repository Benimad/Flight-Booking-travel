package com.chatway.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.data.repository.ProfileRepository
import com.chatway.data.repository.AuthRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoginSuccessful: Boolean = false,
    val isRegisterSuccessful: Boolean = false,
    val isPasswordResetSent: Boolean = false,
    val isProfileSetupComplete: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val currentUser: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepositoryImpl,
    private val profileRepository: ProfileRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        val isLoggedIn = authRepository.isUserLoggedIn()
        val currentUserId = authRepository.getCurrentUserId()
        _uiState.value = _uiState.value.copy(
            currentUser = currentUserId,
            isLoginSuccessful = isLoggedIn,
            isLoggedIn = isLoggedIn
        )
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter both email and password"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true, 
                errorMessage = null,
                isLoginSuccessful = false
            )

            authRepository.signIn(email, password).fold(
                onSuccess = { authResult ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccessful = true,
                        isLoggedIn = true,
                        currentUser = authResult.user?.uid
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = getReadableErrorMessage(e.message ?: "Login failed")
                    )
                }
            )
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please fill in all fields"
            )
            return
        }

        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Password must be at least 6 characters"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true, 
                errorMessage = null,
                isRegisterSuccessful = false
            )

            authRepository.signUp(email, password).fold(
                onSuccess = { authResult ->
                    authResult.user?.let { firebaseUser ->
                        // Create user profile in Firestore
                        profileRepository.createUserProfile(
                            userId = firebaseUser.uid,
                            name = name,
                            email = email,
                            phoneNumber = null,
                            profilePhoto = null
                        )

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isRegisterSuccessful = true,
                            isLoggedIn = true,
                            currentUser = firebaseUser.uid
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = getReadableErrorMessage(e.message ?: "Registration failed")
                    )
                }
            )
        }
    }

    fun sendPasswordResetEmail(email: String) {
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter your email address"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isPasswordResetSent = false
            )

            authRepository.resetPassword(email).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isPasswordResetSent = true
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = getReadableErrorMessage(
                            e.message ?: "Failed to send reset email"
                        )
                    )
                }
            )
        }
    }

    fun setupProfile(name: String, profilePhoto: Uri?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isProfileSetupComplete = false
            )
            
            try {
                val currentUser = auth.currentUser
                requireNotNull(currentUser) { "User not authenticated" }
                
                var photoUrl: String? = null
                
                // Upload profile photo if provided
                if (profilePhoto != null) {
                    photoUrl = profileRepository.uploadProfilePhoto(currentUser.uid, profilePhoto)
                }
                
                // Update user profile
                profileRepository.updateUserProfile(
                    userId = currentUser.uid,
                    name = name,
                    info = "<CODE BLOODED/>",
                    profilePhoto = photoUrl
                )
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isProfileSetupComplete = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to setup profile"
                )
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.value = _uiState.value.copy(
                currentUser = null,
                isLoginSuccessful = false,
                isRegisterSuccessful = false,
                isLoggedIn = false,
                isProfileSetupComplete = false
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    fun resetPassword(email: String) {
        sendPasswordResetEmail(email)
    }

    val authUiState: StateFlow<AuthUiState> = uiState

    fun clearSuccessStates() {
        _uiState.value = _uiState.value.copy(
            isLoginSuccessful = false,
            isRegisterSuccessful = false,
            isPasswordResetSent = false,
            isProfileSetupComplete = false
        )
    }

    private fun getReadableErrorMessage(firebaseError: String): String {
        return when {
            firebaseError.contains("invalid-email") -> "Please enter a valid email address"
            firebaseError.contains("weak-password") -> "Password should be at least 6 characters"
            firebaseError.contains("email-already-in-use") -> "An account with this email already exists"
            firebaseError.contains("user-not-found") -> "No account found with this email"
            firebaseError.contains("wrong-password") -> "Incorrect password"
            firebaseError.contains("invalid-credential") -> "Invalid email or password"
            firebaseError.contains("too-many-requests") -> "Too many attempts. Please try again later"
            firebaseError.contains("network-request-failed") -> "Network error. Please check your connection"
            firebaseError.contains("operation-not-allowed") -> "This operation is not allowed"
            firebaseError.contains("user-disabled") -> "This account has been disabled"
            else -> "An unexpected error occurred. Please try again"
        }
    }
}