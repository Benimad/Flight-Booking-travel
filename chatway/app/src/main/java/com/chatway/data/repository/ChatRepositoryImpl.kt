package com.chatway.data.repository

import com.chatway.data.local.dao.ConversationDao
import com.chatway.data.local.dao.MessageDao
import com.chatway.data.local.entities.ConversationEntity
import com.chatway.data.local.entities.MessageEntity
import com.chatway.data.remote.FirestoreDataSource
import com.chatway.data.model.Conversation as DataConversation
import com.chatway.data.model.Message as DataMessage
import com.chatway.data.model.MessageStatus
import com.chatway.data.model.MessageType
import com.chatway.domain.model.Conversation
import com.chatway.domain.model.Message
import com.chatway.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource,
    private val messageDao: MessageDao,
    private val conversationDao: ConversationDao
) : ChatRepository {

    override suspend fun createConversation(conversation: Conversation): Result<String> {
        return try {
            val conversationMap = mapOf(
                "id" to conversation.id,
                "participants" to conversation.participants,
                "participantNames" to conversation.participantNames,
                "participantPhotos" to conversation.participantPhotos,
                "lastMessage" to conversation.lastMessage,
                "lastMessageSenderId" to conversation.lastMessageSenderId,
                "lastMessageTime" to conversation.lastMessageTime,
                "lastMessageType" to conversation.lastMessageType.name,
                "unreadCount" to conversation.unreadCount,
                "isGroup" to conversation.isGroup,
                "groupName" to conversation.groupName,
                "groupPhotoUrl" to conversation.groupPhotoUrl,
                "groupAdmins" to conversation.groupAdmins,
                "createdAt" to conversation.createdAt,
                "updatedAt" to conversation.updatedAt
            )
            val result = firestoreDataSource.createConversation(conversationMap)
            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserConversations(userId: String): Flow<List<Conversation>> {
        return firestoreDataSource.getUserConversations(userId).map { documents ->
            documents.map { it.toDomainConversation() }
        }
    }

    override suspend fun sendMessage(message: Message): Result<String> {
        return try {
            val messageMap = mapOf(
                "conversationId" to message.conversationId,
                "senderId" to message.senderId,
                "senderName" to message.senderName,
                "senderPhotoUrl" to message.senderPhotoUrl,
                "text" to message.text,
                "imageUrl" to message.imageUrl,
                "audioUrl" to message.audioUrl,
                "videoUrl" to message.videoUrl,
                "documentUrl" to message.documentUrl,
                "type" to message.type.name,
                "timestamp" to message.timestamp,
                "status" to message.status.name,
                "replyToMessageId" to message.replyToMessageId,
                "replyToText" to message.replyToText,
                "isDeleted" to message.isDeleted
            )
            firestoreDataSource.sendMessage(message.conversationId, messageMap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMessages(conversationId: String): Flow<List<Message>> {
        return firestoreDataSource.getMessages(conversationId).map { documents ->
            documents.map { it.toDomainMessage() }
        }
    }

    override suspend fun updateMessageStatus(conversationId: String, messageId: String, status: String): Result<Unit> {
        return try {
            firestoreDataSource.updateMessageStatus(conversationId, messageId, status)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPendingMessages(): List<Message> {
        return emptyList() // TODO: Implement with local database
    }

    override suspend fun markMessagesAsRead(conversationId: String, userId: String): Result<Unit> {
        return try {
            firestoreDataSource.markMessagesAsRead(conversationId, userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTypingStatus(conversationId: String, isTyping: Boolean) {
        val currentUserId = "" // TODO: Get from auth
        firestoreDataSource.updateTypingStatus(conversationId, currentUserId, isTyping)
    }

    override fun getTypingUsers(conversationId: String): Flow<List<String>> {
        return firestoreDataSource.getTypingUsers(conversationId)
    }

    // Extension functions
    private fun com.google.firebase.firestore.DocumentSnapshot.toDomainConversation(): Conversation {
        return Conversation(
            id = id,
            participants = get("participants") as? List<String> ?: emptyList(),
            participantNames = get("participantNames") as? List<String> ?: emptyList(),
            participantPhotos = get("participantPhotos") as? List<String> ?: emptyList(),
            lastMessage = getString("lastMessage") ?: "",
            lastMessageSenderId = getString("lastMessageSenderId") ?: "",
            lastMessageTime = getLong("lastMessageTime") ?: System.currentTimeMillis(),
            lastMessageType = try {
                com.chatway.domain.model.MessageType.valueOf(getString("lastMessageType") ?: "TEXT")
            } catch (e: Exception) { com.chatway.domain.model.MessageType.TEXT },
            unreadCount = getLong("unreadCount")?.toInt() ?: 0,
            isGroup = getBoolean("isGroup") ?: false,
            groupName = getString("groupName") ?: "",
            groupPhotoUrl = getString("groupPhotoUrl") ?: "",
            groupAdmins = get("groupAdmins") as? List<String> ?: emptyList(),
            createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
        )
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toDomainMessage(): Message {
        return Message(
            id = id,
            conversationId = getString("conversationId") ?: "",
            senderId = getString("senderId") ?: "",
            senderName = getString("senderName") ?: "",
            senderPhotoUrl = getString("senderPhotoUrl") ?: "",
            text = getString("text") ?: "",
            imageUrl = getString("imageUrl") ?: "",
            audioUrl = getString("audioUrl") ?: "",
            videoUrl = getString("videoUrl") ?: "",
            documentUrl = getString("documentUrl") ?: "",
            type = try {
                com.chatway.domain.model.MessageType.valueOf(getString("type") ?: "TEXT")
            } catch (e: Exception) { com.chatway.domain.model.MessageType.TEXT },
            timestamp = getLong("timestamp") ?: System.currentTimeMillis(),
            status = try {
                com.chatway.domain.model.MessageStatus.valueOf(getString("status") ?: "PENDING")
            } catch (e: Exception) { com.chatway.domain.model.MessageStatus.PENDING },
            replyToMessageId = getString("replyToMessageId") ?: "",
            replyToText = getString("replyToText") ?: "",
            isDeleted = getBoolean("isDeleted") ?: false,
            localImagePath = getString("localImagePath") ?: ""
        )
    }
}