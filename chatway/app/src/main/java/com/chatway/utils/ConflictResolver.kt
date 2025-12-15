package com.chatway.utils

import com.chatway.data.model.Message
import com.chatway.data.model.MessageStatus

object ConflictResolver {
    
    fun resolveMessageConflict(localMessage: Message, remoteMessage: Message): Message {
        return when {
            // Remote message is newer
            remoteMessage.timestamp > localMessage.timestamp -> remoteMessage
            
            // Local message is newer
            localMessage.timestamp > remoteMessage.timestamp -> localMessage
            
            // Same timestamp, prefer higher status
            else -> {
                val localStatusPriority = getStatusPriority(localMessage.status)
                val remoteStatusPriority = getStatusPriority(remoteMessage.status)
                
                when {
                    remoteStatusPriority > localStatusPriority -> remoteMessage
                    localStatusPriority > remoteStatusPriority -> localMessage
                    // Same status priority, use message ID as tie-breaker for consistency
                    else -> if (remoteMessage.id > localMessage.id) remoteMessage else localMessage
                }
            }
        }
    }
    
    private fun getStatusPriority(status: MessageStatus): Int {
        return when (status) {
            MessageStatus.PENDING -> 0
            MessageStatus.SENDING -> 0
            MessageStatus.SENT -> 1
            MessageStatus.DELIVERED -> 2
            MessageStatus.READ -> 3
            MessageStatus.FAILED -> -1
        }
    }
    
    fun shouldSyncMessage(localMessage: Message, remoteMessage: Message?): Boolean {
        return when {
            remoteMessage == null -> true // New message, should sync
            localMessage.timestamp > remoteMessage.timestamp -> true // Local is newer
            localMessage.status != remoteMessage.status -> true // Status changed
            else -> false // No sync needed
        }
    }
}