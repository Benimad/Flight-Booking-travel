package com.chatway.data.repository

import com.chatway.data.model.CallData
import com.chatway.data.model.CallHistoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 📞 CALL REPOSITORY
 * ═══════════════════════════════════════════════════════════════════════════════
 * Handles all call-related operations:
 * - Call history management (CRUD)
 * - Real-time call updates
 * - Call statistics
 * - WebRTC signaling (call initiation)
 */
@Singleton
class CallRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    companion object {
        private const val CALL_LOGS_COLLECTION = "call_logs"
        private const val ACTIVE_CALLS_COLLECTION = "active_calls"
        private const val CALL_SIGNALS_COLLECTION = "call_signals"
    }

    private val currentUserId: String
        get() = auth.currentUser?.uid ?: ""

    // ═══════════════════════════════════════════════════════════════════════
    // 📜 CALL HISTORY OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Observe call history in real-time
     */
    fun observeCallHistory(limit: Int = 100): Flow<List<CallHistoryItem>> = callbackFlow {
        if (currentUserId.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = firestore.collection(CALL_LOGS_COLLECTION)
            .whereArrayContains("participants", currentUserId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val calls = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CallHistoryItem::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                trySend(calls)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Get call history (one-time fetch)
     */
    suspend fun getCallHistory(limit: Int = 100): Result<List<CallHistoryItem>> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.success(emptyList())
            }

            val snapshot = firestore.collection(CALL_LOGS_COLLECTION)
                .whereArrayContains("participants", currentUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()

            val calls = snapshot.documents.mapNotNull { doc ->
                doc.toObject(CallHistoryItem::class.java)?.copy(id = doc.id)
            }

            Result.success(calls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get calls with a specific contact
     */
    suspend fun getCallsWithContact(
        contactId: String,
        limit: Int = 50
    ): Result<List<CallHistoryItem>> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.success(emptyList())
            }

            val snapshot = firestore.collection(CALL_LOGS_COLLECTION)
                .whereArrayContains("participants", currentUserId)
                .whereEqualTo("contactId", contactId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()

            val calls = snapshot.documents.mapNotNull { doc ->
                doc.toObject(CallHistoryItem::class.java)?.copy(id = doc.id)
            }

            Result.success(calls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get missed calls count
     */
    suspend fun getMissedCallsCount(): Result<Int> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.success(0)
            }

            val snapshot = firestore.collection(CALL_LOGS_COLLECTION)
                .whereArrayContains("participants", currentUserId)
                .whereEqualTo("isMissed", true)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            Result.success(snapshot.size())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📝 CALL LOG CRUD OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Create a new call log entry
     */
    suspend fun createCallLog(
        contactId: String,
        contactName: String,
        contactPhoto: String?,
        isVideo: Boolean,
        isIncoming: Boolean,
        isMissed: Boolean = false,
        duration: Long = 0L,
        callQuality: String = "good"
    ): Result<String> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            val callId = UUID.randomUUID().toString()
            val callLog = hashMapOf(
                "id" to callId,
                "callerId" to if (isIncoming) contactId else currentUserId,
                "receiverId" to if (isIncoming) currentUserId else contactId,
                "participants" to listOf(currentUserId, contactId),
                "contactId" to contactId,
                "contactName" to contactName,
                "contactPhoto" to contactPhoto,
                "isVideo" to isVideo,
                "isIncoming" to isIncoming,
                "isMissed" to isMissed,
                "duration" to duration,
                "timestamp" to System.currentTimeMillis(),
                "callQuality" to callQuality,
                "isRead" to !isMissed
            )

            firestore.collection(CALL_LOGS_COLLECTION)
                .document(callId)
                .set(callLog)
                .await()

            Result.success(callId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update call log (e.g., when call ends)
     */
    suspend fun updateCallLog(
        callId: String,
        duration: Long? = null,
        callQuality: String? = null,
        isMissed: Boolean? = null
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>()
            duration?.let { updates["duration"] = it }
            callQuality?.let { updates["callQuality"] = it }
            isMissed?.let { updates["isMissed"] = it }

            if (updates.isNotEmpty()) {
                firestore.collection(CALL_LOGS_COLLECTION)
                    .document(callId)
                    .update(updates)
                    .await()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mark missed call as read
     */
    suspend fun markCallAsRead(callId: String): Result<Unit> {
        return try {
            firestore.collection(CALL_LOGS_COLLECTION)
                .document(callId)
                .update("isRead", true)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mark all missed calls as read
     */
    suspend fun markAllCallsAsRead(): Result<Unit> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            val missedCalls = firestore.collection(CALL_LOGS_COLLECTION)
                .whereArrayContains("participants", currentUserId)
                .whereEqualTo("isMissed", true)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            val batch = firestore.batch()
            missedCalls.documents.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete a call log entry
     */
    suspend fun deleteCallLog(callId: String): Result<Unit> {
        return try {
            firestore.collection(CALL_LOGS_COLLECTION)
                .document(callId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Clear all call history
     */
    suspend fun clearCallHistory(): Result<Unit> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            val calls = firestore.collection(CALL_LOGS_COLLECTION)
                .whereArrayContains("participants", currentUserId)
                .get()
                .await()

            val batch = firestore.batch()
            calls.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📞 ACTIVE CALL OPERATIONS (WebRTC Signaling)
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Create an active call session
     */
    suspend fun createActiveCall(
        callId: String,
        receiverId: String,
        isVideo: Boolean
    ): Result<Unit> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            val activeCall = hashMapOf(
                "callId" to callId,
                "callerId" to currentUserId,
                "receiverId" to receiverId,
                "isVideo" to isVideo,
                "status" to "ringing",
                "createdAt" to System.currentTimeMillis(),
                "answeredAt" to null,
                "endedAt" to null
            )

            firestore.collection(ACTIVE_CALLS_COLLECTION)
                .document(callId)
                .set(activeCall)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Answer an active call
     */
    suspend fun answerCall(callId: String): Result<Unit> {
        return try {
            firestore.collection(ACTIVE_CALLS_COLLECTION)
                .document(callId)
                .update(
                    mapOf(
                        "status" to "connected",
                        "answeredAt" to System.currentTimeMillis()
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * End an active call
     */
    suspend fun endCall(callId: String, reason: String = "normal"): Result<Unit> {
        return try {
            firestore.collection(ACTIVE_CALLS_COLLECTION)
                .document(callId)
                .update(
                    mapOf(
                        "status" to "ended",
                        "endedAt" to System.currentTimeMillis(),
                        "endReason" to reason
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observe incoming calls
     */
    fun observeIncomingCalls(): Flow<CallData?> = callbackFlow {
        if (currentUserId.isEmpty()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = firestore.collection(ACTIVE_CALLS_COLLECTION)
            .whereEqualTo("receiverId", currentUserId)
            .whereEqualTo("status", "ringing")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val incomingCall = snapshot?.documents?.firstOrNull()?.let { doc ->
                    CallData(
                        callId = doc.getString("callId") ?: "",
                        callerName = doc.getString("callerName") ?: "",
                        callerPhoto = doc.getString("callerPhoto"),
                        isVideo = doc.getBoolean("isVideo") ?: false,
                        isIncoming = true
                    )
                }

                trySend(incomingCall)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Observe call status changes
     */
    fun observeCallStatus(callId: String): Flow<String?> = callbackFlow {
        val listener = firestore.collection(ACTIVE_CALLS_COLLECTION)
            .document(callId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val status = snapshot?.getString("status")
                trySend(status)
            }

        awaitClose { listener.remove() }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📡 WEBRTC SIGNALING
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Send WebRTC signal (offer/answer/ice candidates)
     */
    suspend fun sendSignal(
        callId: String,
        targetUserId: String,
        type: String,
        payload: Map<String, Any>
    ): Result<Unit> {
        return try {
            val signal = hashMapOf(
                "callId" to callId,
                "senderId" to currentUserId,
                "targetUserId" to targetUserId,
                "type" to type,
                "payload" to payload,
                "timestamp" to System.currentTimeMillis()
            )

            firestore.collection(CALL_SIGNALS_COLLECTION)
                .add(signal)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Observe WebRTC signals
     */
    fun observeSignals(callId: String): Flow<Map<String, Any>?> = callbackFlow {
        if (currentUserId.isEmpty()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = firestore.collection(CALL_SIGNALS_COLLECTION)
            .whereEqualTo("callId", callId)
            .whereEqualTo("targetUserId", currentUserId)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                snapshot?.documentChanges?.forEach { change ->
                    if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                        val signal = change.document.data
                        trySend(signal)

                        // Delete the signal after processing
                        change.document.reference.delete()
                    }
                }
            }

        awaitClose { listener.remove() }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📊 CALL STATISTICS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Get call statistics for user
     */
    suspend fun getCallStatistics(): Result<CallStatistics> {
        return try {
            if (currentUserId.isEmpty()) {
                return Result.success(CallStatistics())
            }

            val calls = firestore.collection(CALL_LOGS_COLLECTION)
                .whereArrayContains("participants", currentUserId)
                .get()
                .await()

            var totalCalls = 0
            var totalDuration = 0L
            var videoCalls = 0
            var voiceCalls = 0
            var incomingCalls = 0
            var outgoingCalls = 0
            var missedCalls = 0

            calls.documents.forEach { doc ->
                totalCalls++
                totalDuration += doc.getLong("duration") ?: 0L

                if (doc.getBoolean("isVideo") == true) videoCalls++ else voiceCalls++
                if (doc.getBoolean("isIncoming") == true) incomingCalls++ else outgoingCalls++
                if (doc.getBoolean("isMissed") == true) missedCalls++
            }

            Result.success(
                CallStatistics(
                    totalCalls = totalCalls,
                    totalDuration = totalDuration,
                    videoCalls = videoCalls,
                    voiceCalls = voiceCalls,
                    incomingCalls = incomingCalls,
                    outgoingCalls = outgoingCalls,
                    missedCalls = missedCalls
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Data class for call statistics
 */
data class CallStatistics(
    val totalCalls: Int = 0,
    val totalDuration: Long = 0L,
    val videoCalls: Int = 0,
    val voiceCalls: Int = 0,
    val incomingCalls: Int = 0,
    val outgoingCalls: Int = 0,
    val missedCalls: Int = 0
) {
    val averageCallDuration: Long
        get() = if (totalCalls > 0) totalDuration / totalCalls else 0L
}
