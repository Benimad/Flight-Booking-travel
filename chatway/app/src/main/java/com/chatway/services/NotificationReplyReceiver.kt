package com.chatway.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.chatway.data.repository.ChatRepository
import com.chatway.data.repository.UserRepository
import com.chatway.data.model.Message
import com.chatway.data.model.MessageType
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReplyReceiver : BroadcastReceiver() {

    @Inject
    lateinit var chatRepository: ChatRepository
    
    @Inject
    lateinit var userRepository: UserRepository

    override fun onReceive(context: Context, intent: Intent) {
        val conversationId = intent.getStringExtra("conversationId") ?: return
        
        val remoteInput = RemoteInput.getResultsFromIntent(intent)
        val replyText = remoteInput?.getCharSequence(MyFirebaseMessagingService.KEY_REPLY)?.toString()

        if (!replyText.isNullOrBlank()) {
            val pendingResult = goAsync()
            
            kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                try {
                    val currentUser = FirebaseAuth.getInstance().currentUser
                    if (currentUser != null) {
                        val user = userRepository.getUserById(currentUser.uid)
                        
                        val message = Message(
                            id = UUID.randomUUID().toString(),
                            conversationId = conversationId,
                            senderId = currentUser.uid,
                            senderName = user?.name ?: currentUser.displayName ?: "Vous",
                            senderPhotoUrl = user?.photoUrl ?: currentUser.photoUrl?.toString() ?: "",
                            text = replyText,
                            type = MessageType.TEXT,
                            timestamp = System.currentTimeMillis()
                        )
                        
                        chatRepository.sendMessage(message)
                        
                        // Annuler la notification
                        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) 
                            as android.app.NotificationManager
                        notificationManager.cancel(conversationId.hashCode())
                    }
                } catch (e: Exception) {
                    android.util.Log.e("NotificationReply", "Failed to send reply message", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}