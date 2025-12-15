package com.chatway.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    // Users Collection
    suspend fun createUser(uid: String, user: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("users").document(uid).set(user).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUser(uid: String): Result<DocumentSnapshot> {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            Result.success(document)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(uid: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllUsers(): Flow<List<DocumentSnapshot>> = callbackFlow {
        val listener = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                snapshot?.documents?.let { documents ->
                    trySend(documents)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun getAllUsersOnce(): Result<List<DocumentSnapshot>> {
        return try {
            val snapshot = firestore.collection("users").get().await()
            Result.success(snapshot.documents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchUsers(query: String): Result<List<DocumentSnapshot>> {
        return try {
            val snapshot = firestore.collection("users")
                .whereGreaterThanOrEqualTo("name", query)
                .whereLessThanOrEqualTo("name", query + "\uf8ff")
                .limit(20)
                .get()
                .await()
            Result.success(snapshot.documents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Conversations Collection
    suspend fun createConversation(conversation: Map<String, Any>): Result<String> {
        return try {
            val document = firestore.collection("conversations").add(conversation).await()
            Result.success(document.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserConversations(userId: String): Flow<List<DocumentSnapshot>> = callbackFlow {
        val listener = firestore.collection("conversations")
            .whereArrayContains("participants", userId)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                snapshot?.documents?.let { documents ->
                    trySend(documents)
                }
            }
        awaitClose { listener.remove() }
    }

    // Messages Collection
    suspend fun sendMessage(conversationId: String, message: Map<String, Any>): Result<String> {
        return try {
            val document = firestore.collection("conversations")
                .document(conversationId)
                .collection("messages")
                .add(message)
                .await()
            Result.success(document.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMessages(conversationId: String): Flow<List<DocumentSnapshot>> = callbackFlow {
        val listener = firestore.collection("conversations")
            .document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                snapshot?.documents?.let { documents ->
                    trySend(documents)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateMessageStatus(
        conversationId: String,
        messageId: String,
        status: String
    ): Result<Unit> {
        return try {
            firestore.collection("conversations")
                .document(conversationId)
                .collection("messages")
                .document(messageId)
                .update("status", status)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markMessagesAsRead(conversationId: String, userId: String): Result<Unit> {
        return try {
            val messages = firestore.collection("conversations")
                .document(conversationId)
                .collection("messages")
                .whereNotEqualTo("senderId", userId)
                .whereEqualTo("status", "delivered")
                .get()
                .await()

            val batch = firestore.batch()
            messages.documents.forEach { doc ->
                batch.update(doc.reference, "status", "read")
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // User Presence
    suspend fun updateUserOnlineStatus(uid: String, isOnline: Boolean, lastSeen: Long): Result<Unit> {
        return try {
            val updates = mapOf(
                "isOnline" to isOnline,
                "lastSeen" to lastSeen
            )
            firestore.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserOnlineStatus(uid: String): Flow<DocumentSnapshot?> = callbackFlow {
        val listener = firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot)
            }
        awaitClose { listener.remove() }
    }

    // Additional methods for NotificationRepository
    suspend fun updateUserFcmToken(uid: String, token: String): Result<Unit> {
        return try {
            firestore.collection("users").document(uid)
                .update("fcmToken", token)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserFcmToken(uid: String): String {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.getString("fcmToken") ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    suspend fun updateTypingStatus(
        conversationId: String,
        userId: String,
        isTyping: Boolean
    ): Result<Unit> {
        return try {
            firestore.collection("conversations")
                .document(conversationId)
                .update("typingUsers.${userId}", isTyping)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getTypingUsers(conversationId: String): Flow<List<String>> = callbackFlow {
        val listener = firestore.collection("conversations").document(conversationId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                snapshot?.let { doc ->
                    @Suppress("UNCHECKED_CAST")
                    val typingMap = doc.get("typingUsers") as? Map<String, Boolean> ?: emptyMap()
                    val typingUsers = typingMap.filter { it.value }.keys.toList()
                    trySend(typingUsers)
                }
            }
        awaitClose { listener.remove() }
    }
}