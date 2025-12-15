package com.chatway.di

import android.content.Context
import androidx.room.Room
import com.chatway.data.local.AppDatabase
import com.chatway.data.local.dao.ConversationDao
import com.chatway.data.local.dao.MessageDao
import com.chatway.data.local.dao.SyncQueueDao
import com.chatway.data.local.dao.UserDao
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

// NOTE: This module is deprecated - all bindings are in AppModule
// Keeping it for reference only - NOT installed in Hilt
// @Module
// @InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    // @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "chatway_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
    
    // @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }
    
    // @Provides
    fun provideConversationDao(database: AppDatabase): ConversationDao {
        return database.conversationDao()
    }
    
    // @Provides
    fun provideMessageDao(database: AppDatabase): MessageDao {
        return database.messageDao()
    }

    // @Provides
    fun provideSyncQueueDao(database: AppDatabase): SyncQueueDao {
        return database.syncQueueDao()
    }
}