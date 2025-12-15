package com.chatway.data.repository

import com.chatway.data.model.Conversation
import com.chatway.data.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getConversations(userId: String): Flow<List<Conversation>>
    fun getMessages(conversationId: String): Flow<List<Message>>
    suspend fun sendMessage(message: Message): Boolean
    suspend fun sendImageMessage(conversationId: String, imageUri: String, text: String): Boolean
    suspend fun markMessagesAsRead(conversationId: String, userId: String)
    suspend fun deleteMessage(messageId: String)
    suspend fun createConversation(participants: List<String>): String?
    suspend fun updateTypingStatus(conversationId: String, isTyping: Boolean)
    fun getTypingUsers(conversationId: String): Flow<List<String>>
    suspend fun uploadImage(imageUri: String): String?
    suspend fun syncPendingMessages()
    suspend fun getOrCreateConversation(currentUserId: String, otherUserId: String): Conversation
}