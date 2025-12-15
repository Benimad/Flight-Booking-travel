package com.chatway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp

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

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey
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
    val localImagePath: String = "" // For offline images
)

// Firestore model
data class MessageFirestore(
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
    val type: String = MessageType.TEXT.name,
    val timestamp: Timestamp? = null,
    val status: String = MessageStatus.PENDING.name,
    val replyToMessageId: String = "",
    val replyToText: String = "",
    val isDeleted: Boolean = false
)

// Extension functions
fun Message.toFirestore(): MessageFirestore {
    return MessageFirestore(
        id = id,
        conversationId = conversationId,
        senderId = senderId,
        senderName = senderName,
        senderPhotoUrl = senderPhotoUrl,
        text = text,
        content = content,
        imageUrl = imageUrl,
        mediaUrl = mediaUrl,
        audioUrl = audioUrl,
        videoUrl = videoUrl,
        documentUrl = documentUrl,
        replyToContent = replyToContent,
        type = type.name,
        timestamp = Timestamp(timestamp / 1000, 0),
        status = status.name,
        replyToMessageId = replyToMessageId,
        replyToText = replyToText,
        isDeleted = isDeleted
    )
}

fun MessageFirestore.toLocal(): Message {
    return Message(
        id = id,
        conversationId = conversationId,
        senderId = senderId,
        senderName = senderName,
        senderPhotoUrl = senderPhotoUrl,
        text = text,
        content = content,
        imageUrl = imageUrl,
        mediaUrl = mediaUrl,
        audioUrl = audioUrl,
        videoUrl = videoUrl,
        documentUrl = documentUrl,
        replyToContent = replyToContent,
        type = try { MessageType.valueOf(type) } catch (e: Exception) { MessageType.TEXT },
        timestamp = timestamp?.seconds?.times(1000) ?: System.currentTimeMillis(),
        status = try { MessageStatus.valueOf(status) } catch (e: Exception) { MessageStatus.PENDING },
        replyToMessageId = replyToMessageId,
        replyToText = replyToText,
        isDeleted = isDeleted
    )
}

// Extension function to convert data.model.Message to domain.model.Message
fun Message.toDomain(): com.chatway.domain.model.Message {
    return com.chatway.domain.model.Message(
        id = id,
        conversationId = conversationId,
        senderId = senderId,
        senderName = senderName,
        senderPhotoUrl = senderPhotoUrl,
        text = text,
        content = content,
        imageUrl = imageUrl,
        mediaUrl = mediaUrl,
        audioUrl = audioUrl,
        videoUrl = videoUrl,
        documentUrl = documentUrl,
        replyToContent = replyToContent,
        type = com.chatway.domain.model.MessageType.valueOf(type.name),
        timestamp = timestamp,
        status = com.chatway.domain.model.MessageStatus.valueOf(status.name),
        replyToMessageId = replyToMessageId,
        replyToText = replyToText,
        isDeleted = isDeleted,
        localImagePath = localImagePath
    )
}

// Extension function to convert domain.model.Message to data.model.Message
fun com.chatway.domain.model.Message.toData(): Message {
    return Message(
        id = id,
        conversationId = conversationId,
        senderId = senderId,
        senderName = senderName,
        senderPhotoUrl = senderPhotoUrl,
        text = text,
        content = content,
        imageUrl = imageUrl,
        mediaUrl = mediaUrl,
        audioUrl = audioUrl,
        videoUrl = videoUrl,
        documentUrl = documentUrl,
        replyToContent = replyToContent,
        type = MessageType.valueOf(type.name),
        timestamp = timestamp,
        status = MessageStatus.valueOf(status.name),
        replyToMessageId = replyToMessageId,
        replyToText = replyToText,
        isDeleted = isDeleted,
        localImagePath = localImagePath
    )
}