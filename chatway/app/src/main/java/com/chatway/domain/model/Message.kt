package com.chatway.domain.model

enum class MessageStatus {
    PENDING,
    SENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED
}

enum class MessageType {
    TEXT,
    IMAGE,
    AUDIO,
    VIDEO,
    DOCUMENT,
    VOICE
}

data class Message(
    val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val text: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val mediaUrl: String = "",
    val audioUrl: String = "",
    val videoUrl: String = "",
    val documentUrl: String = "",
    val replyToContent: String? = null,
    val type: MessageType = MessageType.TEXT,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.PENDING,
    val replyToMessageId: String = "",
    val replyToText: String = "",
    val isDeleted: Boolean = false,
    val localImagePath: String = ""
) {
    fun isFromMe(currentUserId: String): Boolean = senderId == currentUserId
}