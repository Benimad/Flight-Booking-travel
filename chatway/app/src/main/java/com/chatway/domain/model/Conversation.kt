package com.chatway.domain.model

data class Conversation(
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