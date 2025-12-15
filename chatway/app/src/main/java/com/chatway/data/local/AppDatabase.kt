package com.chatway.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.chatway.data.local.dao.ConversationDao
import com.chatway.data.local.dao.MessageDao
import com.chatway.data.local.dao.SyncQueueDao
import com.chatway.data.local.dao.UserDao
import com.chatway.data.local.entities.MessageEntity
import com.chatway.data.local.entities.UserEntity
import com.chatway.data.local.entities.ConversationEntity
import com.chatway.data.local.entities.SyncQueueEntity
import com.chatway.data.local.converters.Converters

@Database(
    entities = [
        UserEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun syncQueueDao(): SyncQueueDao
}