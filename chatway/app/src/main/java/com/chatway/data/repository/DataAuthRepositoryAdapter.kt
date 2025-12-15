package com.chatway.data.repository

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseUser
import com.chatway.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataAuthRepositoryAdapter @Inject constructor(
    private val firebaseAuthRepository: com.chatway.data.repository.AuthRepository
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<AuthResult> {
        return try {
            val user = firebaseAuthRepository.signInWithEmail(email, password)
            Result.success(object : AuthResult {
                override fun getUser() = user
                override fun getAdditionalUserInfo() = null
                override fun getCredential() = null
                override fun describeContents(): Int = 0
                override fun writeToParcel(dest: android.os.Parcel, flags: Int) {}
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String): Result<AuthResult> {
        return try {
            val user = firebaseAuthRepository.createUserWithEmail(email, password)
            Result.success(object : AuthResult {
                override fun getUser() = user
                override fun getAdditionalUserInfo() = null
                override fun getCredential() = null
                override fun describeContents(): Int = 0
                override fun writeToParcel(dest: android.os.Parcel, flags: Int) {}
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            firebaseAuthRepository.sendPasswordResetEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(displayName: String?, photoUrl: String?): Result<Unit> {
        return try {
            // Note: This would need implementation with Firebase User profile updates
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        try {
            firebaseAuthRepository.signOut()
        } catch (e: Exception) {
            // Log error but don't throw since we want graceful shutdown
            e.printStackTrace()
        }
    }

    override fun isUserLoggedIn(): Boolean {
        return firebaseAuthRepository.isUserLoggedIn()
    }

    override fun getCurrentUserId(): String? {
        return firebaseAuthRepository.getUserId()
    }

    override fun getCurrentUserEmail(): String? {
        return firebaseAuthRepository.getUserEmail()
    }
}
