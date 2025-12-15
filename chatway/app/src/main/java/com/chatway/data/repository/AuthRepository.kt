package com.chatway.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth
) {
    
    open suspend fun createUserWithEmail(email: String, password: String): FirebaseUser {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user ?: throw Exception("Failed to create user")
        } catch (e: Exception) {
            throw Exception("Registration failed: ${e.message}")
        }
    }

    open suspend fun signInWithEmail(email: String, password: String): FirebaseUser {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user ?: throw Exception("Failed to sign in")
        } catch (e: Exception) {
            throw Exception("Login failed: ${e.message}")
        }
    }

    open suspend fun sendPasswordResetEmail(email: String) {
        try {
            auth.sendPasswordResetEmail(email).await()
        } catch (e: Exception) {
            throw Exception("Failed to send password reset email: ${e.message}")
        }
    }

    open fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    open fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    open suspend fun signOut() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            throw Exception("Failed to sign out: ${e.message}")
        }
    }

    open suspend fun deleteCurrentUser() {
        try {
            val user = auth.currentUser
            if (user != null) {
                user.delete().await()
            } else {
                throw Exception("No user is currently signed in")
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete user: ${e.message}")
        }
    }

    open suspend fun updateUserEmail(newEmail: String) {
        try {
            val user = auth.currentUser
            if (user != null) {
                user.updateEmail(newEmail).await()
            } else {
                throw Exception("No user is currently signed in")
            }
        } catch (e: Exception) {
            throw Exception("Failed to update email: ${e.message}")
        }
    }

    open suspend fun updateUserPassword(newPassword: String) {
        try {
            val user = auth.currentUser
            if (user != null) {
                user.updatePassword(newPassword).await()
            } else {
                throw Exception("No user is currently signed in")
            }
        } catch (e: Exception) {
            throw Exception("Failed to update password: ${e.message}")
        }
    }

    open suspend fun reauthenticateUser(email: String, password: String) {
        try {
            val user = auth.currentUser
            if (user != null) {
                val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
                user.reauthenticate(credential).await()
            } else {
                throw Exception("No user is currently signed in")
            }
        } catch (e: Exception) {
            throw Exception("Failed to reauthenticate: ${e.message}")
        }
    }

    open suspend fun sendEmailVerification() {
        try {
            val user = auth.currentUser
            if (user != null) {
                user.sendEmailVerification().await()
            } else {
                throw Exception("No user is currently signed in")
            }
        } catch (e: Exception) {
            throw Exception("Failed to send email verification: ${e.message}")
        }
    }

    open fun isEmailVerified(): Boolean {
        return auth.currentUser?.isEmailVerified ?: false
    }

    open fun getUserEmail(): String? {
        return auth.currentUser?.email
    }

    open fun getUserId(): String? {
        return auth.currentUser?.uid
    }
}