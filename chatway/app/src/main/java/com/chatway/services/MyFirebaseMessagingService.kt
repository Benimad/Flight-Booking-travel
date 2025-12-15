package com.chatway.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.graphics.drawable.IconCompat
import com.chatway.MainActivity
import com.chatway.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.net.URL
import javax.inject.Inject

/**
 * Firebase Cloud Messaging Service for ChatWay
 * Handles:
 * - New message notifications
 * - Incoming call notifications (future-ready)
 * - Token refresh and management
 * - Background and foreground message handling
 */
@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var firestore: FirebaseFirestore

    @Inject
    lateinit var auth: FirebaseAuth

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "FCMService"

        // Notification Channels
        private const val CHANNEL_MESSAGES = "chatway_messages"
        private const val CHANNEL_CALLS = "chatway_calls"
        private const val CHANNEL_GENERAL = "chatway_general"

        // Notification IDs
        private const val NOTIFICATION_GROUP_KEY = "chatway_messages_group"
        private const val SUMMARY_ID = 0

        // Intent Keys
        const val KEY_REPLY = "key_reply"
        const val KEY_CHAT_ID = "chat_id"
        const val KEY_SENDER_ID = "sender_id"

        // Notification Types
        const val TYPE_MESSAGE = "message"
        const val TYPE_CALL = "call"
        const val TYPE_GROUP_MESSAGE = "group_message"

        /**
         * Get current FCM token
         */
        suspend fun getToken(): String? {
            return try {
                FirebaseMessaging.getInstance().token.await()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to get FCM token: ${e.message}")
                null
            }
        }

        /**
         * Subscribe to topic for broadcast messages
         */
        fun subscribeToTopic(topic: String) {
            FirebaseMessaging.getInstance().subscribeToTopic(topic)
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.e(TAG, "Failed to subscribe to topic: $topic")
                    }
                }
        }

        /**
         * Unsubscribe from topic
         */
        fun unsubscribeFromTopic(topic: String) {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.e(TAG, "Failed to unsubscribe from topic: $topic")
                    }
                }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📬 MESSAGE HANDLING
    // ═══════════════════════════════════════════════════════════════════════

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "Message received from: ${remoteMessage.from}")
        Log.d(TAG, "Message data: ${remoteMessage.data}")

        // Get notification type
        val type = remoteMessage.data["type"] ?: TYPE_MESSAGE

        when (type) {
            TYPE_MESSAGE -> handleMessageNotification(remoteMessage.data)
            TYPE_CALL -> handleCallNotification(remoteMessage.data)
            TYPE_GROUP_MESSAGE -> handleGroupMessageNotification(remoteMessage.data)
            else -> handleMessageNotification(remoteMessage.data)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token: $token")

        // Save token to Firestore
        serviceScope.launch {
            saveTokenToFirestore(token)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔔 NOTIFICATION HANDLING
    // ═══════════════════════════════════════════════════════════════════════

    private fun handleMessageNotification(data: Map<String, String>) {
        val chatId = data["chatId"] ?: return
        val senderId = data["senderId"] ?: return
        val senderName = data["senderName"] ?: "Unknown"
        val senderPhoto = data["senderPhoto"]
        val message = data["message"] ?: data["body"] ?: ""
        val messageType = data["messageType"] ?: "text"
        val timestamp = data["timestamp"]?.toLongOrNull() ?: System.currentTimeMillis()

        // Don't show notification if sender is current user
        if (senderId == auth.currentUser?.uid) return

        // Build notification content based on message type
        val notificationContent = when (messageType) {
            "image" -> "\uD83D\uDCF7 Photo"
            "voice" -> "\uD83C\uDFA4 Voice message"
            "video" -> "\uD83C\uDFA5 Video"
            "document" -> "\uD83D\uDCC4 Document"
            else -> message
        }

        showMessageNotification(
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            senderPhoto = senderPhoto,
            message = notificationContent,
            timestamp = timestamp
        )
    }

    private fun handleGroupMessageNotification(data: Map<String, String>) {
        val chatId = data["chatId"] ?: return
        val groupName = data["groupName"] ?: "Group"
        val senderId = data["senderId"] ?: return
        val senderName = data["senderName"] ?: "Unknown"
        val message = data["message"] ?: ""

        // Don't show notification if sender is current user
        if (senderId == auth.currentUser?.uid) return

        showGroupMessageNotification(
            chatId = chatId,
            groupName = groupName,
            senderName = senderName,
            message = message
        )
    }

    private fun handleCallNotification(data: Map<String, String>) {
        val callerId = data["callerId"] ?: return
        val callerName = data["callerName"] ?: "Unknown"
        val callerPhoto = data["callerPhoto"]
        val isVideoCall = data["isVideo"]?.toBoolean() ?: false
        val callId = data["callId"] ?: return

        showIncomingCallNotification(
            callerId = callerId,
            callerName = callerName,
            callerPhoto = callerPhoto,
            isVideoCall = isVideoCall,
            callId = callId
        )
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 📱 NOTIFICATION DISPLAY
    // ═══════════════════════════════════════════════════════════════════════

    private fun showMessageNotification(
        chatId: String,
        senderId: String,
        senderName: String,
        senderPhoto: String?,
        message: String,
        timestamp: Long
    ) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create intent for opening chat
        val chatIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(KEY_CHAT_ID, chatId)
            putExtra(KEY_SENDER_ID, senderId)
        }

        val chatPendingIntent = PendingIntent.getActivity(
            this,
            chatId.hashCode(),
            chatIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Create reply action
        val replyIntent = Intent(this, NotificationReplyReceiver::class.java).apply {
            action = "com.chatway.REPLY"
            putExtra(KEY_CHAT_ID, chatId)
            putExtra(KEY_SENDER_ID, senderId)
        }

        val replyPendingIntent = PendingIntent.getBroadcast(
            this,
            chatId.hashCode(),
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        val remoteInput = RemoteInput.Builder(KEY_REPLY)
            .setLabel("Reply")
            .build()

        val replyAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notification,
            "Reply",
            replyPendingIntent
        )
            .addRemoteInput(remoteInput)
            .setAllowGeneratedReplies(true)
            .build()

        // Load sender photo
        val senderIcon = loadProfileBitmap(senderPhoto)

        // Create person for messaging style
        val person = Person.Builder()
            .setName(senderName)
            .apply {
                senderIcon?.let { setIcon(IconCompat.createWithBitmap(it)) }
            }
            .build()

        // Build messaging style notification
        val messagingStyle = NotificationCompat.MessagingStyle(person)
            .setConversationTitle(senderName)
            .addMessage(message, timestamp, person)

        val notification = NotificationCompat.Builder(this, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_notification)
            .setStyle(messagingStyle)
            .setContentIntent(chatPendingIntent)
            .addAction(replyAction)
            .setAutoCancel(true)
            .setGroup(NOTIFICATION_GROUP_KEY)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setVibrate(longArrayOf(0, 250, 250, 250))
            .apply {
                senderIcon?.let { setLargeIcon(it) }
            }
            .build()

        // Show notification
        notificationManager.notify(chatId.hashCode(), notification)

        // Show summary notification for grouping
        showSummaryNotification(notificationManager)
    }

    private fun showGroupMessageNotification(
        chatId: String,
        groupName: String,
        senderName: String,
        message: String
    ) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val chatIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(KEY_CHAT_ID, chatId)
        }

        val chatPendingIntent = PendingIntent.getActivity(
            this,
            chatId.hashCode(),
            chatIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(groupName)
            .setContentText("$senderName: $message")
            .setContentIntent(chatPendingIntent)
            .setAutoCancel(true)
            .setGroup(NOTIFICATION_GROUP_KEY)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .build()

        notificationManager.notify(chatId.hashCode(), notification)
        showSummaryNotification(notificationManager)
    }

    private fun showIncomingCallNotification(
        callerId: String,
        callerName: String,
        callerPhoto: String?,
        isVideoCall: Boolean,
        callId: String
    ) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Accept call intent
        val acceptIntent = Intent(this, MainActivity::class.java).apply {
            action = "ACCEPT_CALL"
            putExtra("callId", callId)
            putExtra("callerId", callerId)
            putExtra("isVideo", isVideoCall)
        }
        val acceptPendingIntent = PendingIntent.getActivity(
            this,
            callId.hashCode(),
            acceptIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Decline call intent
        val declineIntent = Intent(this, MainActivity::class.java).apply {
            action = "DECLINE_CALL"
            putExtra("callId", callId)
        }
        val declinePendingIntent = PendingIntent.getActivity(
            this,
            callId.hashCode() + 1,
            declineIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val callType = if (isVideoCall) "Video call" else "Voice call"

        val notification = NotificationCompat.Builder(this, CHANNEL_CALLS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(callerName)
            .setContentText("Incoming $callType")
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(acceptPendingIntent, true)
            .addAction(R.drawable.ic_notification, "Decline", declinePendingIntent)
            .addAction(R.drawable.ic_notification, "Accept", acceptPendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .setTimeoutAfter(60000) // Auto dismiss after 60 seconds
            .build()

        notificationManager.notify(callId.hashCode(), notification)
    }

    private fun showSummaryNotification(notificationManager: NotificationManager) {
        val summaryNotification = NotificationCompat.Builder(this, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("ChatWay")
            .setContentText("New messages")
            .setGroup(NOTIFICATION_GROUP_KEY)
            .setGroupSummary(true)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(SUMMARY_ID, summaryNotification)
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 🔧 HELPER METHODS
    // ═══════════════════════════════════════════════════════════════════════

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Messages channel
            val messagesChannel = NotificationChannel(
                CHANNEL_MESSAGES,
                "Messages",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Chat message notifications"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }

            // Calls channel
            val callsChannel = NotificationChannel(
                CHANNEL_CALLS,
                "Calls",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Incoming call notifications"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }

            // General channel
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "General",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General notifications"
            }

            notificationManager.createNotificationChannels(
                listOf(messagesChannel, callsChannel, generalChannel)
            )
        }
    }

    private fun loadProfileBitmap(photoUrl: String?): Bitmap? {
        if (photoUrl.isNullOrEmpty()) return null

        return try {
            val url = URL(photoUrl)
            BitmapFactory.decodeStream(url.openConnection().getInputStream())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load profile photo: ${e.message}")
            null
        }
    }

    private suspend fun saveTokenToFirestore(token: String) {
        try {
            val userId = auth.currentUser?.uid ?: return

            firestore.collection("users")
                .document(userId)
                .update("fcmToken", token)
                .await()

            Log.d(TAG, "FCM token saved to Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save FCM token: ${e.message}")
        }
    }

    /**
     * Cancel all notifications for a specific chat
     */
    fun cancelNotificationsForChat(chatId: String) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(chatId.hashCode())
    }

    /**
     * Cancel all ChatWay notifications
     */
    fun cancelAllNotifications() {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancelAll()
    }
}
