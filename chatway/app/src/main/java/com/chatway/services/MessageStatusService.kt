package com.chatway.services

import android.util.Log
import com.chatway.data.model.MessageStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 📬 MESSAGE STATUS SERVICE
 * ═══════════════════════════════════════════════════════════════════════════════
 * Handles message delivery status and read receipts:
 * - Message status tracking (sent, delivered, read)
 * - Read receipts management
 * - Last read position tracking
 * - Unread count management
 */
@Singleton
class MessageStatusService @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    companion object {
        private const val TAG = "MessageStatusService"
        private const val CHATS_COLLECTION = "chats"
        private const val MESSAGES_SUBCOLLECTION = "messages"
        private const val READ_RECEIPTS_SUBCOLLECTION = "read_receipts"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val currentUserId: String
        get() = auth.currentUser?.uid ?: ""

    // ═══════════════════════════════════════════════════════════════════════
    // 📤 MESSAGE STATUS UPDATES
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Mark message as sent
     */
    suspend fun markAsSent(chatId: String, messageId: String): Result<Unit> {
        return updateMessageStatus(chatId, messageId, MessageStatus.SENT)
    }

    /**
     * Mark message as delivered
     */
    suspend fun markAsDelivered(chatId: String, messageId: String): Result<Unit> {
        return updateMessageStatus(chatId, messageId, MessageStatus.DELIVERED)
    }

    /**
     * Mark message as read
     */
    suspend fun markAsRead(chatId: String, messageId: String): Result<Unit> {
        return updateMessageStatus(chatId, messageId, MessageStatus.READ)
    }

    /**
     * Update message status in Firestore
     */
    private suspend fun updateMessageStatus(
        chatId: String,
        messageId: String,
        status: MessageStatus
    ): Result<Unit> {
        return try {
            firestore.collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .document(messageId)
                .update("status", status.name)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating message status: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Batch update messages as delivered
     */
    suspend fun markAllAsDelivered(chatId: String, senderId: String): Result<Unit> {
        return try {
            if (currentUserId.isEmpty() || senderId == currentUserId) {
                return Result.success(Unit)
            }

            // Get all undelivered messages from the sender
            val undeliveredMessages = firestore.collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .whereEqualTo("senderId", senderId)
                .whereIn("status", listOf(MessageStatus.SENT.name, MessageStatus.PENDING.name))
                .get()
                .await()

            if (undeliveredMessages.isEmpty) {
                return Result.success(Unit)
            }

            // Batch update to delivered
            val batch = firestore.batch()
            undeliveredMessages.documents.forEach { doc ->
                batch.update(doc.reference, "status", MessageStatus.DELIVERED.name)
            }
            batch.commit().await()

            Log.d(TAG, "Marked ${undeliveredMessages.size()} messages as delivered")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error marking messages as delivered: ${e.message}")
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📖 READ RECEIPTS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Mark all messages in a chat as read up to a specific timestamp
     */
    suspend fun markChatAsRead(
        chatId: String,
        upToTimestamp: Long = System.currentTimeMillis()
    ): Result<Unit> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            // Get all unread messages not from current user
            val unreadMessages = firestore.collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .whereNotEqualTo("senderId", currentUserId)
                .whereLessThanOrEqualTo("timestamp", upToTimestamp)
                .whereIn(
                    "status", listOf(
                        MessageStatus.SENT.name,
                        MessageStatus.DELIVERED.name
                    )
                )
                .get()
                .await()

            if (unreadMessages.isEmpty) {
                return Result.success(Unit)
            }

            // Batch update to read
            val batch = firestore.batch()
            unreadMessages.documents.forEach { doc ->
                batch.update(doc.reference, "status", MessageStatus.READ.name)
            }

            // Update read receipt document
            val readReceiptRef = firestore.collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(READ_RECEIPTS_SUBCOLLECTION)
                .document(currentUserId)

            batch.set(
                readReceiptRef,
                mapOf(
                    "userId" to currentUserId,
                    "lastReadTimestamp" to upToTimestamp,
                    "lastReadAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            )

            batch.commit().await()

            Log.d(TAG, "Marked ${unreadMessages.size()} messages as read")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error marking chat as read: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Get read receipt for a user in a chat
     */
    suspend fun getReadReceipt(chatId: String, userId: String): Result<ReadReceipt?> {
        return try {
            val doc = firestore.collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(READ_RECEIPTS_SUBCOLLECTION)
                .document(userId)
                .get()
                .await()

            if (!doc.exists()) {
                return Result.success(null)
            }

            Result.success(
                ReadReceipt(
                    userId = doc.getString("userId") ?: userId,
                    lastReadTimestamp = doc.getLong("lastReadTimestamp") ?: 0L,
                    lastReadAt = doc.getLong("lastReadAt") ?: 0L
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting read receipt: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Observe read receipts in a chat
     */
    fun observeReadReceipts(chatId: String): Flow<Map<String, ReadReceipt>> = callbackFlow {
        val listener = firestore.collection(CHATS_COLLECTION)
            .document(chatId)
            .collection(READ_RECEIPTS_SUBCOLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val receipts = mutableMapOf<String, ReadReceipt>()
                snapshot?.documents?.forEach { doc ->
                    val userId = doc.getString("userId") ?: doc.id
                    receipts[userId] = ReadReceipt(
                        userId = userId,
                        lastReadTimestamp = doc.getLong("lastReadTimestamp") ?: 0L,
                        lastReadAt = doc.getLong("lastReadAt") ?: 0L
                    )
                }

                trySend(receipts)
            }

        awaitClose { listener.remove() }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔢 UNREAD COUNT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Get unread message count for a chat
     */
    suspend fun getUnreadCount(chatId: String): Result<Int> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.success(0)
            }

            // Get user's last read timestamp
            val readReceipt = getReadReceipt(chatId, currentUserId).getOrNull()
            val lastReadTimestamp = readReceipt?.lastReadTimestamp ?: 0L

            // Count messages after last read timestamp not from current user
            val unreadSnapshot = firestore.collection(CHATS_COLLECTION)
                .document(chatId)
                .collection(MESSAGES_SUBCOLLECTION)
                .whereNotEqualTo("senderId", currentUserId)
                .whereGreaterThan("timestamp", lastReadTimestamp)
                .get()
                .await()

            Result.success(unreadSnapshot.size())
        } catch (e: Exception) {
            Log.e(TAG, "Error getting unread count: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Observe unread count for a chat
     */
    fun observeUnreadCount(chatId: String): Flow<Int> = callbackFlow {
        if (currentUserId.isEmpty()) {
            trySend(0)
            close()
            return@callbackFlow
        }

        // First, get the last read timestamp
        var lastReadTimestamp = 0L

        val readReceiptListener = firestore.collection(CHATS_COLLECTION)
            .document(chatId)
            .collection(READ_RECEIPTS_SUBCOLLECTION)
            .document(currentUserId)
            .addSnapshotListener { snapshot, _ ->
                lastReadTimestamp = snapshot?.getLong("lastReadTimestamp") ?: 0L
            }

        // Then observe messages
        val messagesListener = firestore.collection(CHATS_COLLECTION)
            .document(chatId)
            .collection(MESSAGES_SUBCOLLECTION)
            .whereNotEqualTo("senderId", currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val count = snapshot?.documents?.count { doc ->
                    val timestamp = doc.getLong("timestamp") ?: 0L
                    timestamp > lastReadTimestamp
                } ?: 0

                trySend(count)
            }

        awaitClose {
            readReceiptListener.remove()
            messagesListener.remove()
        }
    }

    /**
     * Get total unread count across all chats
     */
    suspend fun getTotalUnreadCount(): Result<Int> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.success(0)
            }

            // Get all chats for current user
            val chats = firestore.collection(CHATS_COLLECTION)
                .whereArrayContains("members", currentUserId)
                .get()
                .await()

            var totalUnread = 0
            for (chat in chats.documents) {
                val chatId = chat.id
                val unreadResult = getUnreadCount(chatId)
                if (unreadResult.isSuccess) {
                    totalUnread += unreadResult.getOrDefault(0)
                }
            }

            Result.success(totalUnread)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting total unread count: ${e.message}")
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔔 DELIVERY NOTIFICATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Send delivery receipt (called when message is received)
     */
    fun sendDeliveryReceipt(chatId: String, messageId: String, senderId: String) {
        if (currentUserId.isEmpty() || senderId == currentUserId) return

        serviceScope.launch {
            markAsDelivered(chatId, messageId)
        }
    }

    /**
     * Send read receipt (called when message is viewed)
     */
    fun sendReadReceipt(chatId: String, messageId: String, senderId: String) {
        if (currentUserId.isEmpty() || senderId == currentUserId) return

        serviceScope.launch {
            markAsRead(chatId, messageId)
        }
    }

    /**
     * Mark message as seen when user enters chat
     */
    fun onChatOpened(chatId: String) {
        if (currentUserId.isEmpty()) return

        serviceScope.launch {
            markChatAsRead(chatId)
        }
    }
}

/**
 * Data class for read receipt
 */
data class ReadReceipt(
    val userId: String,
    val lastReadTimestamp: Long,
    val lastReadAt: Long
)
