package com.chatway.data.repository

import com.chatway.data.model.Conversation
import com.chatway.data.model.Message
import com.chatway.data.model.MessageStatus
import com.chatway.data.model.MessageType
import com.chatway.domain.repository.ChatRepository as DomainChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataChatRepositoryAdapter @Inject constructor(
    private val domainChatRepository: DomainChatRepository
) : ChatRepository {

    override fun getConversations(userId: String): Flow<List<Conversation>> {
        return domainChatRepository.getUserConversations(userId).map { domainConversations ->
            domainConversations.map { it.toDataConversation() }
        }
    }

    override fun getMessages(conversationId: String): Flow<List<Message>> {
        return domainChatRepository.getMessages(conversationId).map { domainMessages ->
            domainMessages.map { it.toDataMessage() }
        }
    }

    override suspend fun sendMessage(message: Message): Boolean {
        return try {
            val domainMessage = message.toDomainMessage()
            val result = domainChatRepository.sendMessage(domainMessage)
            result.isSuccess
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun sendImageMessage(conversationId: String, imageUri: String, text: String): Boolean {
        return true // TODO: Implement
    }

    override suspend fun markMessagesAsRead(conversationId: String, userId: String) {
        domainChatRepository.markMessagesAsRead(conversationId, userId)
    }

    override suspend fun deleteMessage(messageId: String) {
        // TODO: Implement
    }

    override suspend fun createConversation(participants: List<String>): String? {
        return try {
            val conversation = com.chatway.domain.model.Conversation(
                participants = participants
            )
            val result = domainChatRepository.createConversation(conversation)
            result.getOrNull()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun updateTypingStatus(conversationId: String, isTyping: Boolean) {
        domainChatRepository.updateTypingStatus(conversationId, isTyping)
    }

    override fun getTypingUsers(conversationId: String): Flow<List<String>> {
        return domainChatRepository.getTypingUsers(conversationId)
    }

    override suspend fun uploadImage(imageUri: String): String? {
        return null // TODO: Implement
    }

    override suspend fun syncPendingMessages() {
        // TODO: Implement
    }

    override suspend fun getOrCreateConversation(currentUserId: String, otherUserId: String): Conversation {
        return Conversation(id = "temp_id") // TODO: Implement
    }

    private fun com.chatway.domain.model.Conversation.toDataConversation(): Conversation {
        return Conversation(
            id = id,
            participants = participants,
            participantNames = participantNames,
            participantPhotos = participantPhotos,
            lastMessage = lastMessage,
            lastMessageSenderId = lastMessageSenderId,
            lastMessageTime = lastMessageTime,
            lastMessageType = MessageType.valueOf(lastMessageType.name),
            unreadCount = unreadCount,
            isGroup = isGroup,
            groupName = groupName,
            groupPhotoUrl = groupPhotoUrl,
            groupAdmins = groupAdmins,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun com.chatway.domain.model.Message.toDataMessage(): Message {
        return Message(
            id = id,
            conversationId = conversationId,
            senderId = senderId,
            senderName = senderName,
            senderPhotoUrl = senderPhotoUrl,
            text = text,
            imageUrl = imageUrl,
            audioUrl = audioUrl,
            videoUrl = videoUrl,
            documentUrl = documentUrl,
            type = MessageType.valueOf(type.name),
            timestamp = timestamp,
            status = MessageStatus.valueOf(status.name),
            replyToMessageId = replyToMessageId,
            replyToText = replyToText,
            isDeleted = isDeleted,
            localImagePath = localImagePath
        )
    }

    private fun Message.toDomainMessage(): com.chatway.domain.model.Message {
        return com.chatway.domain.model.Message(
            id = id,
            conversationId = conversationId,
            senderId = senderId,
            senderName = senderName,
            senderPhotoUrl = senderPhotoUrl,
            text = text,
            imageUrl = imageUrl,
            audioUrl = audioUrl,
            videoUrl = videoUrl,
            documentUrl = documentUrl,
            type = com.chatway.domain.model.MessageType.valueOf(type.name),
            timestamp = timestamp,
            status = com.chatway.domain.model.MessageStatus.valueOf(status.name),
            replyToMessageId = replyToMessageId,
            replyToText = replyToText,
            isDeleted = isDeleted,
            localImagePath = localImagePath
        )
    }
}
