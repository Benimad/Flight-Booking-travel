package com.chatway.utils

import android.util.Patterns
import java.util.regex.Pattern

object ValidationUtils {
    
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    fun isValidPassword(password: String): ValidationResult {
        return when {
            password.length < 6 -> ValidationResult.Error("Le mot de passe doit contenir au moins 6 caractères")
            !password.any { it.isDigit() } -> ValidationResult.Error("Le mot de passe doit contenir au moins un chiffre")
            !password.any { it.isLetter() } -> ValidationResult.Error("Le mot de passe doit contenir au moins une lettre")
            else -> ValidationResult.Success
        }
    }
    
    fun isValidAge(age: Int): Boolean {
        return age >= 18
    }
    
    fun isValidName(name: String): Boolean {
        return name.isNotBlank() && name.length >= 2
    }
    
    fun isValidMessage(message: String): Boolean {
        return message.trim().isNotBlank()
    }
    
    fun getEmailError(email: String): String? {
        return when {
            email.isBlank() -> "L'email est requis"
            !isValidEmail(email) -> "Format d'email invalide"
            else -> null
        }
    }
    
    fun getPasswordError(password: String): String? {
        return when (val result = isValidPassword(password)) {
            is ValidationResult.Error -> result.message
            ValidationResult.Success -> null
        }
    }
    
    fun getNameError(name: String): String? {
        return when {
            name.isBlank() -> "Le nom est requis"
            name.length < 2 -> "Le nom doit contenir au moins 2 caractères"
            else -> null
        }
    }
}

sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}

data class FormState(
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val isEmailValid: Boolean
        get() = ValidationUtils.isValidEmail(email)
    
    val isPasswordValid: Boolean
        get() = ValidationUtils.isValidPassword(password) is ValidationResult.Success
    
    val isNameValid: Boolean
        get() = ValidationUtils.isValidName(name)
    
    val doPasswordsMatch: Boolean
        get() = password == confirmPassword && password.isNotBlank()
    
    val isLoginFormValid: Boolean
        get() = isEmailValid && isPasswordValid
    
    val isRegisterFormValid: Boolean
        get() = isEmailValid && isPasswordValid && isNameValid && doPasswordsMatch
}