package com.chatway.di

import android.content.Context
import com.chatway.data.network.FirebaseService
import com.chatway.data.network.StorageService
import com.chatway.data.repository.CallRepository
import com.chatway.data.repository.ContactsRepository
import com.chatway.services.MessageStatusService
import com.chatway.services.PresenceService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 🔧 SERVICE MODULE
 * ═══════════════════════════════════════════════════════════════════════════════
 * Provides service-level dependencies for the application:
 * - FirebaseService for centralized Firebase operations
 * - StorageService for file uploads/downloads
 * - PresenceService for online status
 * - CallRepository for call history
 * - ContactsRepository for contact syncing
 */
@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {

    @Provides
    @Singleton
    fun provideFirebaseService(
        firestore: FirebaseFirestore,
        storage: FirebaseStorage,
        auth: FirebaseAuth
    ): FirebaseService {
        return FirebaseService(firestore, storage, auth)
    }

    @Provides
    @Singleton
    fun provideStorageService(
        storage: FirebaseStorage
    ): StorageService {
        return StorageService(storage)
    }

    @Provides
    @Singleton
    fun providePresenceService(
        auth: FirebaseAuth,
        realtimeDatabase: FirebaseDatabase,
        firestore: FirebaseFirestore
    ): PresenceService {
        return PresenceService(auth, realtimeDatabase, firestore)
    }

    @Provides
    @Singleton
    fun provideCallRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): CallRepository {
        return CallRepository(firestore, auth)
    }

    @Provides
    @Singleton
    fun provideContactsRepository(
        @ApplicationContext context: Context,
        firestore: FirebaseFirestore,
        firebaseService: FirebaseService
    ): ContactsRepository {
        return ContactsRepository(context, firestore, firebaseService)
    }

    @Provides
    @Singleton
    fun provideMessageStatusService(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): MessageStatusService {
        return MessageStatusService(firestore, auth)
    }
}
