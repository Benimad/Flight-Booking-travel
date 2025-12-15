package com.chatway.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val audioUrl: String = "",
    val videoUrl: String = "",
    val documentUrl: String = "",
    val type: String = "TEXT",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING",
    val replyToMessageId: String = "",
    val replyToText: String = "",
    val isDeleted: Boolean = false,
    val localImagePath: String = ""
)