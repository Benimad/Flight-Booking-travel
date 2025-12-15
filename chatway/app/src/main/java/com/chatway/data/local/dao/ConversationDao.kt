package com.chatway.data.local.dao

import androidx.room.*
import com.chatway.data.local.entities.ConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {

    @Query("SELECT * FROM conversations WHERE participants LIKE '%' || :userId || '%' ORDER BY lastMessageTime DESC")
    fun getUserConversations(userId: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :conversationId")
    suspend fun getConversationById(conversationId: String): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity)

    @Update
    suspend fun updateConversation(conversation: ConversationEntity)

    @Delete
    suspend fun deleteConversation(conversation: ConversationEntity)

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversationById(conversationId: String)

    @Query("UPDATE conversations SET lastMessage = :lastMessage, lastMessageTime = :lastMessageTime, lastMessageSenderId = :lastMessageSenderId WHERE id = :conversationId")
    suspend fun updateLastMessage(
        conversationId: String,
        lastMessage: String,
        lastMessageTime: Long,
        lastMessageSenderId: String
    )
}