package com.chatway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp

@Entity(tableName = "conversations")
data class Conversation(
    @PrimaryKey
    val id: String = "",
    val participants: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val participantPhotos: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val lastMessageType: MessageType = MessageType.TEXT,
    val unreadCount: Int = 0,
    val isGroup: Boolean = false,
    val groupName: String = "",
    val groupPhotoUrl: String = "",
    val groupAdmins: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    // UI helper properties
    fun getOtherUserId(currentUserId: String): String {
        return participants.firstOrNull { it != currentUserId } ?: ""
    }
    
    fun getOtherUserName(currentUserId: String): String {
        if (isGroup) return groupName
        val otherUserIndex = participants.indexOfFirst { it != currentUserId }
        return if (otherUserIndex >= 0 && otherUserIndex < participantNames.size) {
            participantNames[otherUserIndex]
        } else ""
    }
    
    fun getOtherUserPhotoUrl(currentUserId: String): String {
        if (isGroup) return groupPhotoUrl
        val otherUserIndex = participants.indexOfFirst { it != currentUserId }
        return if (otherUserIndex >= 0 && otherUserIndex < participantPhotos.size) {
            participantPhotos[otherUserIndex]
        } else ""
    }
    
    fun getFormattedTime(): String {
        val now = System.currentTimeMillis()
        val diff = now - lastMessageTime
        
        return when {
            diff < 60000 -> "now"
            diff < 3600000 -> "${diff / 60000}m"
            diff < 86400000 -> "${diff / 3600000}h"
            diff < 604800000 -> "${diff / 86400000}d"
            else -> "${diff / 604800000}w"
        }
    }
    
    fun isLastMessageFromMe(currentUserId: String): Boolean {
        return lastMessageSenderId == currentUserId
    }
}

// Firestore model
data class ConversationFirestore(
    val id: String = "",
    val participants: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val participantPhotos: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    val lastMessageTime: Timestamp? = null,
    val lastMessageType: String = MessageType.TEXT.name,
    val unreadCount: Map<String, Int> = emptyMap(), // userId -> unreadCount
    val isGroup: Boolean = false,
    val groupName: String = "",
    val groupPhotoUrl: String = "",
    val groupAdmins: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

// Extension functions
fun Conversation.toFirestore(currentUserId: String): ConversationFirestore {
    return ConversationFirestore(
        id = id,
        participants = participants,
        participantNames = participantNames,
        participantPhotos = participantPhotos,
        lastMessage = lastMessage,
        lastMessageSenderId = lastMessageSenderId,
        lastMessageTime = Timestamp(lastMessageTime / 1000, 0),
        lastMessageType = lastMessageType.name,
        unreadCount = mapOf(currentUserId to unreadCount),
        isGroup = isGroup,
        groupName = groupName,
        groupPhotoUrl = groupPhotoUrl,
        groupAdmins = groupAdmins,
        createdAt = Timestamp(createdAt / 1000, 0),
        updatedAt = Timestamp(updatedAt / 1000, 0)
    )
}

fun ConversationFirestore.toLocal(currentUserId: String): Conversation {
    return Conversation(
        id = id,
        participants = participants,
        participantNames = participantNames,
        participantPhotos = participantPhotos,
        lastMessage = lastMessage,
        lastMessageSenderId = lastMessageSenderId,
        lastMessageTime = lastMessageTime?.seconds?.times(1000) ?: System.currentTimeMillis(),
        lastMessageType = try { MessageType.valueOf(lastMessageType) } catch (e: Exception) { MessageType.TEXT },
        unreadCount = unreadCount[currentUserId] ?: 0,
        isGroup = isGroup,
        groupName = groupName,
        groupPhotoUrl = groupPhotoUrl,
        groupAdmins = groupAdmins,
        createdAt = createdAt?.seconds?.times(1000) ?: System.currentTimeMillis(),
        updatedAt = updatedAt?.seconds?.times(1000) ?: System.currentTimeMillis()
    )
}

// Extension function to convert data.model.Conversation to domain.model.Conversation
fun Conversation.toDomain(): com.chatway.domain.model.Conversation {
    return com.chatway.domain.model.Conversation(
        id = id,
        participants = participants,
        participantNames = participantNames,
        participantPhotos = participantPhotos,
        lastMessage = lastMessage,
        lastMessageSenderId = lastMessageSenderId,
        lastMessageTime = lastMessageTime,
        lastMessageType = com.chatway.domain.model.MessageType.valueOf(lastMessageType.name),
        unreadCount = unreadCount,
        isGroup = isGroup,
        groupName = groupName,
        groupPhotoUrl = groupPhotoUrl,
        groupAdmins = groupAdmins,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

// Extension function to convert domain.model.Conversation to data.model.Conversation
fun com.chatway.domain.model.Conversation.toData(): Conversation {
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