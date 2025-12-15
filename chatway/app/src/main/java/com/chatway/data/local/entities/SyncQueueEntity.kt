package com.chatway.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey val id: String,
    val type: String, // MESSAGE, CONVERSATION, USER_STATUS
    val action: String, // CREATE, UPDATE, DELETE
    val data: String, // JSON data
    val timestamp: Long,
    val retryCount: Int = 0,
    val maxRetries: Int = 3
)