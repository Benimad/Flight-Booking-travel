package com.chatway.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.domain.model.User
import com.chatway.domain.repository.AuthRepository
import com.chatway.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        _isUserLoggedIn.value = authRepository.isUserLoggedIn()
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = authRepository.signIn(email, password)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false, isSignInSuccessful = true)
                    _isUserLoggedIn.value = true
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Sign in failed"
                    )
                }
            )
        }
    }

    fun signUp(email: String, password: String, name: String, age: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            if (age < 18) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "You must be at least 18 years old to register"
                )
                return@launch
            }

            val result = authRepository.signUp(email, password)
            result.fold(
                onSuccess = { authResult ->
                    // Create user profile
                    val user = User(
                        uid = authResult.user?.uid ?: "",
                        email = email,
                        name = name,
                        age = age
                    )

                    val createResult = userRepository.createUser(user)
                    createResult.fold(
                        onSuccess = {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isSignUpSuccessful = true
                            )
                            _isUserLoggedIn.value = true
                        },
                        onFailure = { exception ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = "Account created but profile setup failed: ${exception.message}"
                            )
                        }
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Sign up failed"
                    )
                }
            )
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = authRepository.resetPassword(email)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isResetPasswordSuccessful = true
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Password reset failed"
                    )
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                authRepository.signOut()
            } finally {
                _isUserLoggedIn.value = false
                _uiState.value = AuthUiState()
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessStates() {
        _uiState.value = _uiState.value.copy(
            isSignInSuccessful = false,
            isSignUpSuccessful = false,
            isResetPasswordSuccessful = false
        )
    }

    fun getCurrentUserId(): String? {
        return authRepository.getCurrentUserId()
    }

    fun getCurrentUserEmail(): String? {
        return authRepository.getCurrentUserEmail()
    }
}

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSignInSuccessful: Boolean = false,
    val isSignUpSuccessful: Boolean = false,
    val isResetPasswordSuccessful: Boolean = false
)