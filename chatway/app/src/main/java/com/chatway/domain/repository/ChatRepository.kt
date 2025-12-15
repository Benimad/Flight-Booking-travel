package com.chatway.domain.repository

import com.chatway.domain.model.Conversation
import com.chatway.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun createConversation(conversation: Conversation): Result<String>
    fun getUserConversations(userId: String): Flow<List<Conversation>>
    suspend fun sendMessage(message: Message): Result<String>
    fun getMessages(conversationId: String): Flow<List<Message>>
    suspend fun updateMessageStatus(conversationId: String, messageId: String, status: String): Result<Unit>
    suspend fun getPendingMessages(): List<Message>
    suspend fun markMessagesAsRead(conversationId: String, userId: String): Result<Unit>
    suspend fun updateTypingStatus(conversationId: String, isTyping: Boolean)
    fun getTypingUsers(conversationId: String): Flow<List<String>>
}