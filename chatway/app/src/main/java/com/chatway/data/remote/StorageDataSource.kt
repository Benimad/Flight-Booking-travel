package com.chatway.data.remote

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageDataSource @Inject constructor(
    private val storage: FirebaseStorage
) {

    suspend fun uploadProfileImage(userId: String, imageUri: Uri): Result<String> {
        return try {
            val storageRef = storage.reference
                .child("profile_images")
                .child("$userId/${UUID.randomUUID()}")

            val uploadTask = storageRef.putFile(imageUri).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadChatImage(
        conversationId: String,
        senderId: String,
        imageUri: Uri
    ): Result<String> {
        return try {
            val storageRef = storage.reference
                .child("chat_images")
                .child(conversationId)
                .child("$senderId/${UUID.randomUUID()}")

            val uploadTask = storageRef.putFile(imageUri).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadVoiceMessage(
        conversationId: String,
        senderId: String,
        audioUri: Uri
    ): Result<String> {
        return try {
            val storageRef = storage.reference
                .child("voice_messages")
                .child(conversationId)
                .child("$senderId/${UUID.randomUUID()}.mp3")

            val uploadTask = storageRef.putFile(audioUri).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFile(fileUrl: String): Result<Unit> {
        return try {
            val storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(fileUrl)
            storageRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}