package com.chatway.data.repository

import android.graphics.Bitmap
import android.net.Uri
import com.chatway.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    companion object {
        private const val USERS_COLLECTION = "users"
        private const val PROFILE_PHOTOS_PATH = "profile_photos"
    }

    suspend fun getUserProfile(userId: String): UserProfile? {
        return try {
            val document = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
            
            if (document.exists()) {
                document.toObject(UserProfile::class.java)?.copy(id = document.id)
            } else {
                null
            }
        } catch (e: Exception) {
            throw Exception("Failed to get user profile: ${e.message}")
        }
    }

    suspend fun createUserProfile(
        userId: String,
        name: String,
        email: String,
        phoneNumber: String?,
        profilePhoto: String?
    ) {
        try {
            val userProfile = UserProfile(
                id = userId,
                name = name,
                email = email,
                phoneNumber = phoneNumber,
                profilePhoto = profilePhoto,
                info = "<CODE BLOODED/>",
                isOnline = true,
                lastSeen = System.currentTimeMillis(),
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .set(userProfile)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to create user profile: ${e.message}")
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        name: String,
        info: String,
        profilePhoto: String?
    ) {
        try {
            val updates = mapOf(
                "name" to name,
                "info" to info,
                "profilePhoto" to profilePhoto,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update user profile: ${e.message}")
        }
    }

    suspend fun updateUserName(userId: String, name: String) {
        try {
            val updates = mapOf(
                "name" to name,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update user name: ${e.message}")
        }
    }

    suspend fun updateUserInfo(userId: String, info: String) {
        try {
            val updates = mapOf(
                "info" to info,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update user info: ${e.message}")
        }
    }

    suspend fun updateUserProfilePhoto(userId: String, photoUrl: String?) {
        try {
            val updates = mapOf(
                "profilePhoto" to photoUrl,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update profile photo: ${e.message}")
        }
    }

    suspend fun uploadProfilePhoto(userId: String, photoUri: Uri): String {
        return try {
            val photoId = UUID.randomUUID().toString()
            val photoRef = storage.reference
                .child(PROFILE_PHOTOS_PATH)
                .child(userId)
                .child("$photoId.jpg")
            
            val uploadTask = photoRef.putFile(photoUri).await()
            val downloadUrl = photoRef.downloadUrl.await()
            
            downloadUrl.toString()
        } catch (e: Exception) {
            throw Exception("Failed to upload profile photo: ${e.message}")
        }
    }

    suspend fun uploadProfilePhotoFromBitmap(userId: String, bitmap: Bitmap): String {
        return try {
            val photoId = UUID.randomUUID().toString()
            val photoRef = storage.reference
                .child(PROFILE_PHOTOS_PATH)
                .child(userId)
                .child("$photoId.jpg")
            
            // Convert bitmap to byte array
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
            val imageData = baos.toByteArray()
            
            val uploadTask = photoRef.putBytes(imageData).await()
            val downloadUrl = photoRef.downloadUrl.await()
            
            downloadUrl.toString()
        } catch (e: Exception) {
            throw Exception("Failed to upload profile photo from bitmap: ${e.message}")
        }
    }

    suspend fun deleteProfilePhoto(photoUrl: String) {
        try {
            val photoRef = storage.getReferenceFromUrl(photoUrl)
            photoRef.delete().await()
        } catch (e: Exception) {
            // Don't throw error for photo deletion failure
            // Log the error instead
            println("Warning: Failed to delete profile photo: ${e.message}")
        }
    }

    suspend fun updateUserOnlineStatus(userId: String, isOnline: Boolean) {
        try {
            val updates = mapOf(
                "isOnline" to isOnline,
                "lastSeen" to System.currentTimeMillis(),
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update online status: ${e.message}")
        }
    }

    suspend fun updateUserPhoneNumber(userId: String, phoneNumber: String?) {
        try {
            val updates = mapOf(
                "phoneNumber" to phoneNumber,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update phone number: ${e.message}")
        }
    }

    suspend fun searchUsers(query: String): List<UserProfile> {
        return try {
            val results = firestore.collection(USERS_COLLECTION)
                .orderBy("name")
                .startAt(query)
                .endAt(query + '\uf8ff')
                .limit(50)
                .get()
                .await()
            
            results.documents.mapNotNull { document ->
                document.toObject(UserProfile::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            throw Exception("Failed to search users: ${e.message}")
        }
    }

    suspend fun getUsersByIds(userIds: List<String>): List<UserProfile> {
        return try {
            if (userIds.isEmpty()) return emptyList()
            
            val results = firestore.collection(USERS_COLLECTION)
                .whereIn("__name__", userIds)
                .get()
                .await()
            
            results.documents.mapNotNull { document ->
                document.toObject(UserProfile::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            throw Exception("Failed to get users by IDs: ${e.message}")
        }
    }

    suspend fun updateUserLastSeen(userId: String) {
        try {
            val updates = mapOf(
                "lastSeen" to System.currentTimeMillis(),
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            // Don't throw error for last seen update failure
            // This should be a background operation
            println("Warning: Failed to update last seen: ${e.message}")
        }
    }

    suspend fun deleteUserProfile(userId: String) {
        try {
            // Get user profile first to get photo URL
            val profile = getUserProfile(userId)
            
            // Delete profile photo if exists
            profile?.profilePhoto?.let { photoUrl ->
                deleteProfilePhoto(photoUrl)
            }
            
            // Delete user document
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .delete()
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to delete user profile: ${e.message}")
        }
    }

    // Privacy and settings methods
    suspend fun updatePrivacySetting(userId: String, setting: String, value: Boolean) {
        try {
            val updates = mapOf(
                "privacySettings.$setting" to value,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update privacy setting: ${e.message}")
        }
    }

    suspend fun updateNotificationSetting(userId: String, setting: String, value: Boolean) {
        try {
            val updates = mapOf(
                "notificationSettings.$setting" to value,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update notification setting: ${e.message}")
        }
    }

    suspend fun updateChatSetting(userId: String, setting: String, value: Any) {
        try {
            val updates = mapOf(
                "chatSettings.$setting" to value,
                "updatedAt" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update chat setting: ${e.message}")
        }
    }
}