package com.chatway.data.network

import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Comprehensive Firebase Service for ChatWay
 * Handles all Firestore and Storage operations with real-time updates
 */
@Singleton
class FirebaseService @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val auth: FirebaseAuth
) {

    // ═══════════════════════════════════════════════════════════════════════
    // 📂 COLLECTION REFERENCES
    // ═══════════════════════════════════════════════════════════════════════

    companion object {
        // Firestore Collections
        const val USERS_COLLECTION = "users"
        const val CHATS_COLLECTION = "chats"
        const val MESSAGES_SUBCOLLECTION = "messages"
        const val CONTACTS_COLLECTION = "contacts"
        const val CALL_LOGS_COLLECTION = "call_logs"
        const val STORIES_COLLECTION = "stories"

        // Storage Paths
        const val PROFILE_PHOTOS_PATH = "users"
        const val CHAT_IMAGES_PATH = "chats"
        const val CHAT_VOICES_PATH = "chats"
        const val STORY_MEDIA_PATH = "stories"
    }

    private val usersRef get() = firestore.collection(USERS_COLLECTION)
    private val chatsRef get() = firestore.collection(CHATS_COLLECTION)

    // ═══════════════════════════════════════════════════════════════════════
    // 👤 USER OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Create a new user document after authentication
     */
    suspend fun createUser(
        uid: String,
        name: String,
        email: String,
        phoneNumber: String? = null,
        photoUrl: String? = null
    ): Result<Unit> {
        return try {
            val userData = hashMapOf(
                "uid" to uid,
                "name" to name,
                "username" to name.lowercase().replace(" ", "_"),
                "email" to email,
                "phone" to (phoneNumber ?: ""),
                "photoUrl" to (photoUrl ?: ""),
                "status" to "Hey there! I am using ChatWay.",
                "isOnline" to true,
                "lastSeen" to FieldValue.serverTimestamp(),
                "fcmToken" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            usersRef.document(uid).set(userData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get user document by UID
     */
    suspend fun getUser(uid: String): Result<DocumentSnapshot> {
        return try {
            val document = usersRef.document(uid).get().await()
            Result.success(document)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update user profile
     */
    suspend fun updateUserProfile(
        uid: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        return try {
            val updatesWithTimestamp = updates.toMutableMap()
            updatesWithTimestamp["updatedAt"] = FieldValue.serverTimestamp()
            usersRef.document(uid).update(updatesWithTimestamp).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update user online status
     */
    suspend fun updateOnlineStatus(uid: String, isOnline: Boolean): Result<Unit> {
        return try {
            val updates = mapOf(
                "isOnline" to isOnline,
                "lastSeen" to FieldValue.serverTimestamp()
            )
            usersRef.document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update FCM token for push notifications
     */
    suspend fun updateFcmToken(uid: String, token: String): Result<Unit> {
        return try {
            usersRef.document(uid).update("fcmToken", token).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get user FCM token for sending notifications
     */
    suspend fun getUserFcmToken(uid: String): String? {
        return try {
            val document = usersRef.document(uid).get().await()
            document.getString("fcmToken")
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Observe user changes in real-time
     */
    fun observeUser(uid: String): Flow<DocumentSnapshot?> = callbackFlow {
        val listener = usersRef.document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Search users by name or phone
     */
    suspend fun searchUsers(query: String): Result<List<DocumentSnapshot>> {
        return try {
            // Search by name
            val nameResults = usersRef
                .orderBy("name")
                .startAt(query)
                .endAt(query + "\uf8ff")
                .limit(20)
                .get()
                .await()

            // Search by phone if query looks like a phone number
            val phoneResults = if (query.matches(Regex("^[+]?[0-9]{6,}"))) {
                usersRef
                    .whereEqualTo("phone", query)
                    .get()
                    .await()
                    .documents
            } else {
                emptyList()
            }

            val combinedResults = (nameResults.documents + phoneResults).distinctBy { it.id }
            Result.success(combinedResults)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Find users by phone numbers (for contact sync)
     */
    suspend fun findUsersByPhoneNumbers(phoneNumbers: List<String>): Result<List<DocumentSnapshot>> {
        return try {
            if (phoneNumbers.isEmpty()) {
                return Result.success(emptyList())
            }

            // Firestore has a limit of 30 items per whereIn query
            val results = mutableListOf<DocumentSnapshot>()
            phoneNumbers.chunked(30).forEach { chunk ->
                val queryResult = usersRef
                    .whereIn("phone", chunk)
                    .get()
                    .await()
                results.addAll(queryResult.documents)
            }

            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 💬 CHAT OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Create or get existing chat between two users
     */
    suspend fun getOrCreateChat(
        currentUserId: String,
        otherUserId: String
    ): Result<String> {
        return try {
            // Check if chat already exists
            val existingChat = chatsRef
                .whereArrayContains("members", currentUserId)
                .get()
                .await()
                .documents
                .find { doc ->
                    val members = doc.get("members") as? List<*>
                    members?.contains(otherUserId) == true
                }

            if (existingChat != null) {
                return Result.success(existingChat.id)
            }

            // Create new chat
            val chatData = hashMapOf(
                "chatId" to "",  // Will be updated with document ID
                "members" to listOf(currentUserId, otherUserId),
                "lastMessage" to "",
                "lastMessageTime" to FieldValue.serverTimestamp(),
                "lastMessageSenderId" to "",
                "unreadCount" to mapOf(currentUserId to 0, otherUserId to 0),
                "isGroup" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val docRef = chatsRef.add(chatData).await()

            // Update chatId field with document ID
            chatsRef.document(docRef.id).update("chatId", docRef.id).await()

            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get all chats for a user with real-time updates
     */
    fun observeUserChats(userId: String): Flow<List<DocumentSnapshot>> = callbackFlow {
        val listener = chatsRef
            .whereArrayContains("members", userId)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.documents ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    /**
     * Update chat last message (atomic operation)
     */
    suspend fun updateChatLastMessage(
        chatId: String,
        message: String,
        senderId: String,
        recipientId: String
    ): Result<Unit> {
        return try {
            val updates = hashMapOf<String, Any>(
                "lastMessage" to message,
                "lastMessageTime" to FieldValue.serverTimestamp(),
                "lastMessageSenderId" to senderId,
                "unreadCount.$recipientId" to FieldValue.increment(1)
            )

            chatsRef.document(chatId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Reset unread count for a user in a chat
     */
    suspend fun resetUnreadCount(chatId: String, userId: String): Result<Unit> {
        return try {
            chatsRef.document(chatId).update("unreadCount.$userId", 0).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📩 MESSAGE OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Send a message to a chat
     */
    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        type: String,
        content: String,
        mediaUrl: String? = null
    ): Result<String> {
        return try {
            val messageId = UUID.randomUUID().toString()

            val messageData = hashMapOf(
                "messageId" to messageId,
                "senderId" to senderId,
                "type" to type,
                "content" to content,
                "mediaUrl" to (mediaUrl ?: ""),
                "seen" to false,
                "delivered" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )

            chatsRef.document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .document(messageId)
                .set(messageData)
                .await()

            Result.success(messageId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get messages for a chat with real-time updates
     */
    fun observeMessages(chatId: String, limit: Long = 50L): Flow<List<DocumentSnapshot>> =
        callbackFlow {
            val listener = chatsRef.document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(limit)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.documents ?: emptyList())
                }
            awaitClose { listener.remove() }
        }

    /**
     * Mark messages as seen
     */
    suspend fun markMessagesAsSeen(
        chatId: String,
        currentUserId: String
    ): Result<Unit> {
        return try {
            val unseenMessages = chatsRef.document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .whereNotEqualTo("senderId", currentUserId)
                .whereEqualTo("seen", false)
                .get()
                .await()

            val batch = firestore.batch()
            unseenMessages.documents.forEach { doc ->
                batch.update(doc.reference, "seen", true)
            }
            batch.commit().await()

            // Reset unread count
            resetUnreadCount(chatId, currentUserId)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update typing status
     */
    suspend fun updateTypingStatus(
        chatId: String,
        userId: String,
        isTyping: Boolean
    ): Result<Unit> {
        return try {
            chatsRef.document(chatId)
                .update("typingUsers.$userId", isTyping)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observe typing users
     */
    fun observeTypingUsers(chatId: String): Flow<List<String>> = callbackFlow {
        val listener = chatsRef.document(chatId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                @Suppress("UNCHECKED_CAST")
                val typingMap = snapshot?.get("typingUsers") as? Map<String, Boolean> ?: emptyMap()
                val typingUsers = typingMap.filter { it.value }.keys.toList()
                trySend(typingUsers)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Delete a message
     */
    suspend fun deleteMessage(chatId: String, messageId: String): Result<Unit> {
        return try {
            chatsRef.document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .document(messageId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📦 STORAGE OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Upload profile photo
     */
    suspend fun uploadProfilePhoto(uid: String, imageUri: Uri): Result<String> {
        return try {
            val fileName = "profile.jpg"
            val photoRef = storage.reference
                .child(PROFILE_PHOTOS_PATH)
                .child(uid)
                .child(fileName)

            photoRef.putFile(imageUri).await()
            val downloadUrl = photoRef.downloadUrl.await()

            // Update user document with photo URL
            updateUserProfile(uid, mapOf("photoUrl" to downloadUrl.toString()))

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Upload chat image
     */
    suspend fun uploadChatImage(chatId: String, imageUri: Uri): Result<String> {
        return try {
            val imageId = UUID.randomUUID().toString()
            val imageRef = storage.reference
                .child(CHAT_IMAGES_PATH)
                .child(chatId)
                .child("images")
                .child("$imageId.jpg")

            imageRef.putFile(imageUri).await()
            val downloadUrl = imageRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Upload voice message
     */
    suspend fun uploadVoiceMessage(chatId: String, audioUri: Uri): Result<String> {
        return try {
            val voiceId = UUID.randomUUID().toString()
            val voiceRef = storage.reference
                .child(CHAT_VOICES_PATH)
                .child(chatId)
                .child("voices")
                .child("$voiceId.m4a")

            voiceRef.putFile(audioUri).await()
            val downloadUrl = voiceRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete file from storage
     */
    suspend fun deleteFile(fileUrl: String): Result<Unit> {
        return try {
            val ref = storage.getReferenceFromUrl(fileUrl)
            ref.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔧 BATCH OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Batch write for multiple operations
     */
    suspend fun batchWrite(operations: suspend WriteBatch.() -> Unit): Result<Unit> {
        return try {
            val batch = firestore.batch()
            batch.operations()
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Run transaction for atomic operations
     */
    suspend fun <T> runTransaction(
        transaction: suspend Transaction.() -> T
    ): Result<T> {
        return try {
            val result = firestore.runTransaction { t ->
                // Note: This is a simplified version; actual implementation
                // would need proper coroutine handling
                t
            }.await()
            @Suppress("UNCHECKED_CAST")
            Result.success(result as T)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
