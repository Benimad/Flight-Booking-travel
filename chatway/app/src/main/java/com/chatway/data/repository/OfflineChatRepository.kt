package com.chatway.data.repository

import android.net.Uri
import com.chatway.data.local.dao.ConversationDao
import com.chatway.data.local.dao.MessageDao
import com.chatway.data.local.entities.ConversationEntity
import com.chatway.data.local.entities.MessageEntity
import com.chatway.data.model.Conversation
import com.chatway.data.model.Message
import com.chatway.data.model.MessageStatus
import com.chatway.data.remote.FirestoreDataSource
import com.chatway.data.remote.StorageDataSource
import com.chatway.data.sync.SyncManager
import com.chatway.utils.NetworkMonitor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineChatRepository @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource,
    private val storageDataSource: StorageDataSource,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val networkMonitor: NetworkMonitor,
    private val syncManager: SyncManager
) {

    fun getConversations(userId: String): Flow<List<Conversation>> {
        return conversationDao.getUserConversations(userId).map { entities ->
            entities.map { entity ->
                Conversation(
                    id = entity.id,
                    participants = entity.participants,
                    participantNames = entity.participantNames,
                    participantPhotos = entity.participantPhotos,
                    lastMessage = entity.lastMessage,
                    lastMessageSenderId = entity.lastMessageSenderId,
                    lastMessageTime = entity.lastMessageTime,
                    lastMessageType = try { com.chatway.data.model.MessageType.valueOf(entity.lastMessageType) } catch (e: Exception) { com.chatway.data.model.MessageType.TEXT },
                    unreadCount = entity.unreadCount,
                    isGroup = entity.isGroup,
                    groupName = entity.groupName,
                    groupPhotoUrl = entity.groupPhotoUrl,
                    groupAdmins = entity.groupAdmins,
                    createdAt = entity.createdAt,
                    updatedAt = entity.updatedAt
                )
            }
        }
    }

    fun getMessages(conversationId: String): Flow<List<Message>> {
        return messageDao.getMessagesForConversation(conversationId).map { entities ->
            entities.map { entity ->
                Message(
                    id = entity.id,
                    conversationId = entity.conversationId,
                    senderId = entity.senderId,
                    senderName = entity.senderName,
                    senderPhotoUrl = entity.senderPhotoUrl,
                    text = entity.text,
                    imageUrl = entity.imageUrl,
                    audioUrl = entity.audioUrl,
                    videoUrl = entity.videoUrl,
                    documentUrl = entity.documentUrl,
                    type = try { com.chatway.data.model.MessageType.valueOf(entity.type) } catch (e: Exception) { com.chatway.data.model.MessageType.TEXT },
                    timestamp = entity.timestamp,
                    status = try { MessageStatus.valueOf(entity.status) } catch (e: Exception) { MessageStatus.PENDING },
                    replyToMessageId = entity.replyToMessageId,
                    replyToText = entity.replyToText,
                    isDeleted = entity.isDeleted,
                    localImagePath = entity.localImagePath
                )
            }
        }
    }

    suspend fun sendMessage(message: Message): Result<String> {
        return try {
            val messageId = message.id.ifEmpty { UUID.randomUUID().toString() }
            val localMessage = message.copy(
                id = messageId,
                status = if (networkMonitor.isConnected.first()) MessageStatus.SENT else MessageStatus.PENDING
            )

            // Convert to entity and save locally first
            val entity = MessageEntity(
                id = localMessage.id,
                conversationId = localMessage.conversationId,
                senderId = localMessage.senderId,
                senderName = localMessage.senderName,
                senderPhotoUrl = localMessage.senderPhotoUrl,
                text = localMessage.text,
                imageUrl = localMessage.imageUrl,
                audioUrl = localMessage.audioUrl,
                videoUrl = localMessage.videoUrl,
                documentUrl = localMessage.documentUrl,
                type = localMessage.type.name,
                timestamp = localMessage.timestamp,
                status = localMessage.status.name,
                replyToMessageId = localMessage.replyToMessageId,
                replyToText = localMessage.replyToText,
                isDeleted = localMessage.isDeleted,
                localImagePath = localMessage.localImagePath
            )
            messageDao.insertMessage(entity)

            if (networkMonitor.isConnected.first()) {
                // Queue for sync
                syncManager.queueMessageForSync(localMessage)
            } else {
                // Queue for sync when online
                syncManager.queueMessageForSync(localMessage)
            }
            
            Result.success(messageId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendImageMessage(
        conversationId: String,
        senderId: String,
        imageUri: Uri
    ): Result<String> {
        return try {
            val messageId = UUID.randomUUID().toString()
            
            if (networkMonitor.isConnected.first()) {
                // Upload image if online
                val uploadResult = storageDataSource.uploadChatImage(conversationId, senderId, imageUri)
                if (uploadResult.isSuccess) {
                    val imageUrl = uploadResult.getOrNull()!!
                    val message = Message(
                        id = messageId,
                        conversationId = conversationId,
                        senderId = senderId,
                        text = "",
                        imageUrl = imageUrl,
                        timestamp = System.currentTimeMillis(),
                        status = MessageStatus.SENT
                    )
                    sendMessage(message)
                } else {
                    uploadResult.map { "" }
                }
            } else {
                // Save locally with local URI, will upload when online
                val message = Message(
                    id = messageId,
                    conversationId = conversationId,
                    senderId = senderId,
                    text = "",
                    imageUrl = imageUri.toString(), // Local URI for now
                    timestamp = System.currentTimeMillis(),
                    status = MessageStatus.PENDING
                )
                val entity = MessageEntity(
                    id = message.id,
                    conversationId = message.conversationId,
                    senderId = message.senderId,
                    senderName = message.senderName,
                    senderPhotoUrl = message.senderPhotoUrl,
                    text = message.text,
                    imageUrl = message.imageUrl,
                    audioUrl = message.audioUrl,
                    videoUrl = message.videoUrl,
                    documentUrl = message.documentUrl,
                    type = message.type.name,
                    timestamp = message.timestamp,
                    status = message.status.name,
                    replyToMessageId = message.replyToMessageId,
                    replyToText = message.replyToText,
                    isDeleted = message.isDeleted,
                    localImagePath = message.localImagePath
                )
                messageDao.insertMessage(entity)
                syncManager.queueMessageForSync(message)
                Result.success(messageId)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createConversation(conversation: Conversation): Result<String> {
        return try {
            val conversationId = conversation.id.ifEmpty { UUID.randomUUID().toString() }
            val localConversation = conversation.copy(id = conversationId)

            // Convert to entity and save locally first
            val entity = ConversationEntity(
                id = localConversation.id,
                participants = localConversation.participants,
                participantNames = localConversation.participantNames,
                participantPhotos = localConversation.participantPhotos,
                lastMessage = localConversation.lastMessage,
                lastMessageSenderId = localConversation.lastMessageSenderId,
                lastMessageTime = localConversation.lastMessageTime,
                lastMessageType = localConversation.lastMessageType.name,
                unreadCount = localConversation.unreadCount,
                isGroup = localConversation.isGroup,
                groupName = localConversation.groupName,
                groupPhotoUrl = localConversation.groupPhotoUrl,
                groupAdmins = localConversation.groupAdmins,
                createdAt = localConversation.createdAt,
                updatedAt = localConversation.updatedAt
            )
            conversationDao.insertConversation(entity)

            Result.success(conversationId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markMessagesAsRead(conversationId: String, userId: String) {
        try {
            // Update locally - mark all messages in conversation as READ
            messageDao.updateMessageStatus(conversationId, MessageStatus.READ.name)
        } catch (e: Exception) {
            // Handle silently
        }
    }

    suspend fun deleteMessage(conversationId: String, messageId: String): Result<Unit> {
        return try {
            // Delete locally
            messageDao.deleteMessageById(messageId)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMessageStatus(
        conversationId: String,
        messageId: String,
        status: MessageStatus
    ) {
        try {
            // Update locally
            messageDao.updateMessageStatus(messageId, status.name)

            if (networkMonitor.isConnected.first()) {
                // Queue for sync
                syncManager.queueMessageUpdate(messageId, mapOf("status" to status.name))
            }
        } catch (e: Exception) {
            // Handle silently
        }
    }

    suspend fun getPendingMessages(): List<Message> {
        return messageDao.getPendingMessages().map { entity ->
            Message(
                id = entity.id,
                conversationId = entity.conversationId,
                senderId = entity.senderId,
                senderName = entity.senderName,
                senderPhotoUrl = entity.senderPhotoUrl,
                text = entity.text,
                imageUrl = entity.imageUrl,
                audioUrl = entity.audioUrl,
                videoUrl = entity.videoUrl,
                documentUrl = entity.documentUrl,
                type = try { com.chatway.data.model.MessageType.valueOf(entity.type) } catch (e: Exception) { com.chatway.data.model.MessageType.TEXT },
                timestamp = entity.timestamp,
                status = try { MessageStatus.valueOf(entity.status) } catch (e: Exception) { MessageStatus.PENDING },
                replyToMessageId = entity.replyToMessageId,
                replyToText = entity.replyToText,
                isDeleted = entity.isDeleted,
                localImagePath = entity.localImagePath
            )
        }
    }

    suspend fun syncPendingMessages() {
        // This is now handled by SyncManager
        syncManager.getPendingCount()
    }
}