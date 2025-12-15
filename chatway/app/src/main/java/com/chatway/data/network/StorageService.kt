package com.chatway.data.network

import android.graphics.Bitmap
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase Storage Service for ChatWay
 * Handles all file upload and download operations
 */
@Singleton
class StorageService @Inject constructor(
    private val storage: FirebaseStorage
) {

    companion object {
        // Storage bucket paths
        private const val USERS_PATH = "users"
        private const val CHATS_PATH = "chats"
        private const val STORIES_PATH = "stories"

        // File types
        private const val PROFILE_FOLDER = "profile"
        private const val IMAGES_FOLDER = "images"
        private const val VOICES_FOLDER = "voices"
        private const val DOCUMENTS_FOLDER = "documents"
        private const val VIDEOS_FOLDER = "videos"

        // File limits (in bytes)
        const val MAX_IMAGE_SIZE = 10 * 1024 * 1024L  // 10MB
        const val MAX_VIDEO_SIZE = 100 * 1024 * 1024L  // 100MB
        const val MAX_VOICE_SIZE = 20 * 1024 * 1024L   // 20MB
        const val MAX_DOCUMENT_SIZE = 50 * 1024 * 1024L // 50MB
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 👤 PROFILE PHOTO OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Upload user profile photo from URI
     * Path: users/{uid}/profile/profile.jpg
     */
    suspend fun uploadProfilePhoto(uid: String, imageUri: Uri): Result<String> {
        return try {
            val fileName = "profile_${System.currentTimeMillis()}.jpg"
            val photoRef = storage.reference
                .child(USERS_PATH)
                .child(uid)
                .child(PROFILE_FOLDER)
                .child(fileName)

            // Upload file
            photoRef.putFile(imageUri).await()

            // Get download URL
            val downloadUrl = photoRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload profile photo: ${e.message}"))
        }
    }

    /**
     * Upload user profile photo from Bitmap
     * Useful for camera captures
     */
    suspend fun uploadProfilePhotoFromBitmap(
        uid: String,
        bitmap: Bitmap,
        quality: Int = 85
    ): Result<String> {
        return try {
            val fileName = "profile_${System.currentTimeMillis()}.jpg"
            val photoRef = storage.reference
                .child(USERS_PATH)
                .child(uid)
                .child(PROFILE_FOLDER)
                .child(fileName)

            // Convert bitmap to byte array
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val imageData = baos.toByteArray()

            // Upload bytes
            photoRef.putBytes(imageData).await()

            // Get download URL
            val downloadUrl = photoRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload profile photo: ${e.message}"))
        }
    }

    /**
     * Delete profile photo
     */
    suspend fun deleteProfilePhoto(uid: String, photoUrl: String): Result<Unit> {
        return try {
            val ref = storage.getReferenceFromUrl(photoUrl)
            ref.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            // Don't fail if photo doesn't exist
            Result.success(Unit)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 💬 CHAT MEDIA OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Upload chat image
     * Path: chats/{chatId}/images/{imageId}.jpg
     */
    suspend fun uploadChatImage(chatId: String, imageUri: Uri): Result<String> {
        return try {
            val imageId = UUID.randomUUID().toString()
            val imageRef = storage.reference
                .child(CHATS_PATH)
                .child(chatId)
                .child(IMAGES_FOLDER)
                .child("$imageId.jpg")

            // Upload file
            imageRef.putFile(imageUri).await()

            // Get download URL
            val downloadUrl = imageRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload chat image: ${e.message}"))
        }
    }

    /**
     * Upload chat image from Bitmap
     */
    suspend fun uploadChatImageFromBitmap(
        chatId: String,
        bitmap: Bitmap,
        quality: Int = 85
    ): Result<String> {
        return try {
            val imageId = UUID.randomUUID().toString()
            val imageRef = storage.reference
                .child(CHATS_PATH)
                .child(chatId)
                .child(IMAGES_FOLDER)
                .child("$imageId.jpg")

            // Convert bitmap to byte array
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val imageData = baos.toByteArray()

            // Upload bytes
            imageRef.putBytes(imageData).await()

            // Get download URL
            val downloadUrl = imageRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload chat image: ${e.message}"))
        }
    }

    /**
     * Upload voice message
     * Path: chats/{chatId}/voices/{voiceId}.m4a
     */
    suspend fun uploadVoiceMessage(chatId: String, audioUri: Uri): Result<String> {
        return try {
            val voiceId = UUID.randomUUID().toString()
            val voiceRef = storage.reference
                .child(CHATS_PATH)
                .child(chatId)
                .child(VOICES_FOLDER)
                .child("$voiceId.m4a")

            // Upload file
            voiceRef.putFile(audioUri).await()

            // Get download URL
            val downloadUrl = voiceRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload voice message: ${e.message}"))
        }
    }

    /**
     * Upload voice message from byte array
     */
    suspend fun uploadVoiceMessageFromBytes(
        chatId: String,
        audioData: ByteArray
    ): Result<String> {
        return try {
            val voiceId = UUID.randomUUID().toString()
            val voiceRef = storage.reference
                .child(CHATS_PATH)
                .child(chatId)
                .child(VOICES_FOLDER)
                .child("$voiceId.m4a")

            // Upload bytes
            voiceRef.putBytes(audioData).await()

            // Get download URL
            val downloadUrl = voiceRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload voice message: ${e.message}"))
        }
    }

    /**
     * Upload video
     * Path: chats/{chatId}/videos/{videoId}.mp4
     */
    suspend fun uploadVideo(chatId: String, videoUri: Uri): Result<String> {
        return try {
            val videoId = UUID.randomUUID().toString()
            val videoRef = storage.reference
                .child(CHATS_PATH)
                .child(chatId)
                .child(VIDEOS_FOLDER)
                .child("$videoId.mp4")

            // Upload file
            videoRef.putFile(videoUri).await()

            // Get download URL
            val downloadUrl = videoRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload video: ${e.message}"))
        }
    }

    /**
     * Upload document
     * Path: chats/{chatId}/documents/{docId}_{fileName}
     */
    suspend fun uploadDocument(
        chatId: String,
        documentUri: Uri,
        fileName: String
    ): Result<String> {
        return try {
            val docId = UUID.randomUUID().toString()
            val safeFileName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val docRef = storage.reference
                .child(CHATS_PATH)
                .child(chatId)
                .child(DOCUMENTS_FOLDER)
                .child("${docId}_$safeFileName")

            // Upload file
            docRef.putFile(documentUri).await()

            // Get download URL
            val downloadUrl = docRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload document: ${e.message}"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📖 STORY MEDIA OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Upload story image
     * Path: stories/{uid}/{storyId}.jpg
     */
    suspend fun uploadStoryImage(uid: String, imageUri: Uri): Result<String> {
        return try {
            val storyId = UUID.randomUUID().toString()
            val storyRef = storage.reference
                .child(STORIES_PATH)
                .child(uid)
                .child("$storyId.jpg")

            // Upload file
            storyRef.putFile(imageUri).await()

            // Get download URL
            val downloadUrl = storyRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload story image: ${e.message}"))
        }
    }

    /**
     * Upload story video
     * Path: stories/{uid}/{storyId}.mp4
     */
    suspend fun uploadStoryVideo(uid: String, videoUri: Uri): Result<String> {
        return try {
            val storyId = UUID.randomUUID().toString()
            val storyRef = storage.reference
                .child(STORIES_PATH)
                .child(uid)
                .child("$storyId.mp4")

            // Upload file
            storyRef.putFile(videoUri).await()

            // Get download URL
            val downloadUrl = storyRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to upload story video: ${e.message}"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🗑️ DELETION OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Delete file by URL
     */
    suspend fun deleteFile(fileUrl: String): Result<Unit> {
        return try {
            val ref = storage.getReferenceFromUrl(fileUrl)
            ref.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            // Don't fail if file doesn't exist
            Result.success(Unit)
        }
    }

    /**
     * Delete all chat media
     */
    suspend fun deleteChatMedia(chatId: String): Result<Unit> {
        return try {
            val chatRef = storage.reference.child(CHATS_PATH).child(chatId)

            // List all files in the chat folder
            val listResult = chatRef.listAll().await()

            // Delete all items (files)
            listResult.items.forEach { it.delete().await() }

            // Recursively delete subfolders
            listResult.prefixes.forEach { prefix ->
                val subFiles = prefix.listAll().await()
                subFiles.items.forEach { it.delete().await() }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to delete chat media: ${e.message}"))
        }
    }

    /**
     * Delete all user data from storage
     */
    suspend fun deleteAllUserData(uid: String): Result<Unit> {
        return try {
            // Delete profile folder
            val profileRef = storage.reference.child(USERS_PATH).child(uid)
            val listResult = profileRef.listAll().await()
            listResult.items.forEach { it.delete().await() }
            listResult.prefixes.forEach { prefix ->
                val subFiles = prefix.listAll().await()
                subFiles.items.forEach { it.delete().await() }
            }

            // Delete stories folder
            val storiesRef = storage.reference.child(STORIES_PATH).child(uid)
            val storiesResult = storiesRef.listAll().await()
            storiesResult.items.forEach { it.delete().await() }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to delete user data: ${e.message}"))
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📊 UTILITY OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Get file metadata
     */
    suspend fun getFileMetadata(fileUrl: String): Result<Map<String, Any>> {
        return try {
            val ref = storage.getReferenceFromUrl(fileUrl)
            val metadata = ref.metadata.await()

            Result.success(
                mapOf(
                    "name" to (metadata.name ?: ""),
                    "size" to metadata.sizeBytes,
                    "contentType" to (metadata.contentType ?: ""),
                    "createdAt" to (metadata.creationTimeMillis),
                    "updatedAt" to (metadata.updatedTimeMillis)
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("Failed to get file metadata: ${e.message}"))
        }
    }

    /**
     * Get download URL for a reference
     */
    suspend fun getDownloadUrl(path: String): Result<String> {
        return try {
            val ref = storage.reference.child(path)
            val url = ref.downloadUrl.await()
            Result.success(url.toString())
        } catch (e: Exception) {
            Result.failure(Exception("Failed to get download URL: ${e.message}"))
        }
    }
}
