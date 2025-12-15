package com.chatway.services

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 🟢 PRESENCE SERVICE
 * ═══════════════════════════════════════════════════════════════════════════════
 * Manages user online/offline status using Firebase Realtime Database for
 * instant presence updates with automatic disconnect handling.
 *
 * Features:
 * - Real-time online status tracking
 * - Automatic offline detection on disconnect
 * - Last seen timestamp updates
 * - Typing indicator support
 * - App lifecycle awareness
 */
@Singleton
class PresenceService @Inject constructor(
    private val auth: FirebaseAuth,
    private val realtimeDatabase: FirebaseDatabase,
    private val firestore: FirebaseFirestore
) : DefaultLifecycleObserver {

    companion object {
        private const val TAG = "PresenceService"
        private const val PRESENCE_PATH = "presence"
        private const val TYPING_PATH = "typing"
        private const val CONNECTED_PATH = ".info/connected"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var isInitialized = false
    private var connectionListener: ValueEventListener? = null

    private val currentUserId: String
        get() = auth.currentUser?.uid ?: ""

    // ═══════════════════════════════════════════════════════════════════════
    // 🚀 INITIALIZATION
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Initialize the presence service and start tracking
     */
    fun initialize() {
        if (isInitialized || currentUserId.isEmpty()) {
            return
        }

        Log.d(TAG, "Initializing PresenceService for user: $currentUserId")

        // Observe app lifecycle
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)

        // Set up connection state monitoring
        setupConnectionMonitoring()

        isInitialized = true
    }

    /**
     * Stop the presence service
     */
    fun shutdown() {
        if (!isInitialized) return

        Log.d(TAG, "Shutting down PresenceService")

        // Go offline
        goOffline()

        // Remove connection listener
        connectionListener?.let {
            realtimeDatabase.getReference(CONNECTED_PATH).removeEventListener(it)
        }
        connectionListener = null

        // Remove lifecycle observer
        ProcessLifecycleOwner.get().lifecycle.removeObserver(this)

        isInitialized = false
    }

    /**
     * Setup Firebase connection monitoring with onDisconnect handlers
     */
    private fun setupConnectionMonitoring() {
        if (currentUserId.isEmpty()) return

        val userPresenceRef = realtimeDatabase.getReference("$PRESENCE_PATH/$currentUserId")
        val connectedRef = realtimeDatabase.getReference(CONNECTED_PATH)

        connectionListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isConnected = snapshot.getValue(Boolean::class.java) ?: false

                if (isConnected) {
                    // Set up onDisconnect handler to mark user as offline when connection drops
                    userPresenceRef.onDisconnect().setValue(
                        mapOf(
                            "online" to false,
                            "lastSeen" to ServerValue.TIMESTAMP
                        )
                    )

                    // Set user as online
                    userPresenceRef.setValue(
                        mapOf(
                            "online" to true,
                            "lastSeen" to ServerValue.TIMESTAMP
                        )
                    )

                    // Also update Firestore for queries
                    updateFirestorePresence(true)

                    Log.d(TAG, "User is now ONLINE")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Connection monitoring cancelled: ${error.message}")
            }
        }

        connectedRef.addValueEventListener(connectionListener!!)
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔄 LIFECYCLE CALLBACKS
    // ═══════════════════════════════════════════════════════════════════════

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        Log.d(TAG, "App in foreground - going online")
        goOnline()
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        Log.d(TAG, "App in background - going offline")
        goOffline()
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🟢 ONLINE/OFFLINE STATUS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Set user as online
     */
    fun goOnline() {
        if (currentUserId.isEmpty()) return

        serviceScope.launch {
            try {
                val userPresenceRef = realtimeDatabase.getReference("$PRESENCE_PATH/$currentUserId")
                userPresenceRef.setValue(
                    mapOf(
                        "online" to true,
                        "lastSeen" to ServerValue.TIMESTAMP
                    )
                ).await()

                updateFirestorePresence(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error going online: ${e.message}")
            }
        }
    }

    /**
     * Set user as offline
     */
    fun goOffline() {
        if (currentUserId.isEmpty()) return

        serviceScope.launch {
            try {
                val userPresenceRef = realtimeDatabase.getReference("$PRESENCE_PATH/$currentUserId")
                userPresenceRef.setValue(
                    mapOf(
                        "online" to false,
                        "lastSeen" to ServerValue.TIMESTAMP
                    )
                ).await()

                updateFirestorePresence(false)
            } catch (e: Exception) {
                Log.e(TAG, "Error going offline: ${e.message}")
            }
        }
    }

    /**
     * Update presence in Firestore (for queries and persistence)
     */
    private fun updateFirestorePresence(isOnline: Boolean) {
        if (currentUserId.isEmpty()) return

        serviceScope.launch {
            try {
                firestore.collection("presence")
                    .document(currentUserId)
                    .set(
                        mapOf(
                            "userId" to currentUserId,
                            "online" to isOnline,
                            "lastSeen" to System.currentTimeMillis()
                        )
                    )
                    .await()

                // Also update user document
                firestore.collection("users")
                    .document(currentUserId)
                    .update(
                        mapOf(
                            "isOnline" to isOnline,
                            "lastSeen" to System.currentTimeMillis()
                        )
                    )
                    .await()
            } catch (e: Exception) {
                Log.e(TAG, "Error updating Firestore presence: ${e.message}")
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 👀 OBSERVE USER PRESENCE
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Observe a user's online status in real-time
     */
    fun observeUserPresence(userId: String): Flow<PresenceStatus> = callbackFlow {
        val presenceRef = realtimeDatabase.getReference("$PRESENCE_PATH/$userId")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isOnline = snapshot.child("online").getValue(Boolean::class.java) ?: false
                val lastSeen = snapshot.child("lastSeen").getValue(Long::class.java) ?: 0L

                trySend(
                    PresenceStatus(
                        userId = userId,
                        isOnline = isOnline,
                        lastSeen = lastSeen
                    )
                )
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Error observing presence for $userId: ${error.message}")
                trySend(PresenceStatus(userId = userId, isOnline = false, lastSeen = 0L))
            }
        }

        presenceRef.addValueEventListener(listener)

        awaitClose {
            presenceRef.removeEventListener(listener)
        }
    }.distinctUntilChanged()

    /**
     * Observe multiple users' presence
     */
    fun observeMultipleUsersPresence(userIds: List<String>): Flow<Map<String, PresenceStatus>> =
        callbackFlow {
            val presenceMap = mutableMapOf<String, PresenceStatus>()
            val listeners = mutableMapOf<String, ValueEventListener>()

            userIds.forEach { userId ->
                val presenceRef = realtimeDatabase.getReference("$PRESENCE_PATH/$userId")

                val listener = object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val isOnline =
                            snapshot.child("online").getValue(Boolean::class.java) ?: false
                        val lastSeen = snapshot.child("lastSeen").getValue(Long::class.java) ?: 0L

                        presenceMap[userId] = PresenceStatus(
                            userId = userId,
                            isOnline = isOnline,
                            lastSeen = lastSeen
                        )

                        trySend(presenceMap.toMap())
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e(TAG, "Error observing presence for $userId: ${error.message}")
                    }
                }

                presenceRef.addValueEventListener(listener)
                listeners[userId] = listener
            }

            awaitClose {
                listeners.forEach { (userId, listener) ->
                    realtimeDatabase.getReference("$PRESENCE_PATH/$userId")
                        .removeEventListener(listener)
                }
            }
        }

    /**
     * Get user's presence status (one-time fetch)
     */
    suspend fun getUserPresence(userId: String): PresenceStatus {
        return try {
            val snapshot = realtimeDatabase.getReference("$PRESENCE_PATH/$userId")
                .get()
                .await()

            val isOnline = snapshot.child("online").getValue(Boolean::class.java) ?: false
            val lastSeen = snapshot.child("lastSeen").getValue(Long::class.java) ?: 0L

            PresenceStatus(
                userId = userId,
                isOnline = isOnline,
                lastSeen = lastSeen
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting presence for $userId: ${e.message}")
            PresenceStatus(userId = userId, isOnline = false, lastSeen = 0L)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ⌨️ TYPING INDICATORS
    // ══════════════════════════════════════════════════════════════���════════

    /**
     * Set typing status in a chat
     */
    fun setTyping(chatId: String, isTyping: Boolean) {
        if (currentUserId.isEmpty()) return

        serviceScope.launch {
            try {
                val typingRef = realtimeDatabase.getReference("$TYPING_PATH/$chatId/$currentUserId")

                if (isTyping) {
                    // Set typing with auto-expiry (onDisconnect removes it)
                    typingRef.onDisconnect().removeValue()
                    typingRef.setValue(
                        mapOf(
                            "userId" to currentUserId,
                            "timestamp" to ServerValue.TIMESTAMP
                        )
                    ).await()
                } else {
                    typingRef.removeValue().await()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error setting typing status: ${e.message}")
            }
        }
    }

    /**
     * Observe who is typing in a chat
     */
    fun observeTyping(chatId: String): Flow<List<String>> = callbackFlow {
        val typingRef = realtimeDatabase.getReference("$TYPING_PATH/$chatId")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val typingUsers = mutableListOf<String>()
                val currentTime = System.currentTimeMillis()
                val typingTimeout = 10000L // 10 seconds

                snapshot.children.forEach { child ->
                    val userId = child.child("userId").getValue(String::class.java)
                    val timestamp = child.child("timestamp").getValue(Long::class.java) ?: 0L

                    // Only include if typing within timeout and not current user
                    if (userId != null &&
                        userId != currentUserId &&
                        currentTime - timestamp < typingTimeout
                    ) {
                        typingUsers.add(userId)
                    }
                }

                trySend(typingUsers)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Error observing typing for chat $chatId: ${error.message}")
                trySend(emptyList())
            }
        }

        typingRef.addValueEventListener(listener)

        awaitClose {
            typingRef.removeEventListener(listener)
        }
    }

    /**
     * Stop typing in all chats (called when app goes to background)
     */
    fun clearAllTyping() {
        if (currentUserId.isEmpty()) return

        serviceScope.launch {
            try {
                // We need to clear typing from all chats the user might be in
                // This is a simplified version - in production you'd track active chats
                val typingRef = realtimeDatabase.getReference(TYPING_PATH)
                typingRef.get().await().children.forEach { chatSnapshot ->
                    chatSnapshot.child(currentUserId).ref.removeValue()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error clearing all typing: ${e.message}")
            }
        }
    }
}

/**
 * Data class representing user presence status
 */
data class PresenceStatus(
    val userId: String,
    val isOnline: Boolean,
    val lastSeen: Long
) {
    /**
     * Get human-readable last seen text
     */
    fun getLastSeenText(): String {
        if (isOnline) return "Online"
        if (lastSeen == 0L) return "Offline"

        val now = System.currentTimeMillis()
        val diff = now - lastSeen

        return when {
            diff < 60_000 -> "Just now"
            diff < 3600_000 -> "${diff / 60_000} min ago"
            diff < 86400_000 -> "${diff / 3600_000} hours ago"
            diff < 604800_000 -> "${diff / 86400_000} days ago"
            else -> "A while ago"
        }
    }
}
