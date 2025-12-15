package com.chatway.data.repository

import com.chatway.data.remote.FirestoreDataSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource,
    private val firebaseAuth: FirebaseAuth,
    private val firebaseMessaging: FirebaseMessaging
) {

    suspend fun updateFcmToken() {
        try {
            val token = firebaseMessaging.token.await()
            val currentUser = firebaseAuth.currentUser
            
            if (currentUser != null && token.isNotEmpty()) {
                firestoreDataSource.updateUserFcmToken(currentUser.uid, token).getOrNull()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun subscribeToChatNotifications(conversationId: String) {
        try {
            firebaseMessaging.subscribeToTopic("chat_$conversationId").await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun unsubscribeFromChatNotifications(conversationId: String) {
        try {
            firebaseMessaging.unsubscribeFromTopic("chat_$conversationId").await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun enableNotifications(enabled: Boolean) {
        try {
            val currentUser = firebaseAuth.currentUser ?: return
            
            if (enabled) {
                val token = firebaseMessaging.token.await()
                firestoreDataSource.updateUserFcmToken(currentUser.uid, token).getOrNull()
            } else {
                firestoreDataSource.updateUserFcmToken(currentUser.uid, "").getOrNull()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun sendNotificationToUser(
        recipientId: String,
        senderName: String,
        senderPhoto: String?,
        messageText: String,
        conversationId: String
    ) {
        try {
            val recipientToken = firestoreDataSource.getUserFcmToken(recipientId)
            
            if (recipientToken.isNotEmpty()) {
                val notificationData = mapOf(
                    "senderId" to (firebaseAuth.currentUser?.uid ?: ""),
                    "senderName" to senderName,
                    "senderPhoto" to (senderPhoto ?: ""),
                    "messageText" to messageText,
                    "conversationId" to conversationId,
                    "timestamp" to System.currentTimeMillis().toString()
                )
                
                // Ici vous devriez appeler votre Cloud Function
                // ou utiliser un service backend pour envoyer la notification
                // firestoreDataSource.sendFcmNotification(recipientToken, notificationData)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}