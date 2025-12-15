package com.chatway.di

import com.chatway.data.repository.AuthRepositoryImpl
import com.chatway.data.repository.AutoTranslationRepository
import com.chatway.data.repository.AutoTranslationRepositoryImpl
import com.chatway.data.repository.ChatRepositoryImpl
import com.chatway.data.repository.UserRepositoryImpl
import com.chatway.data.repository.DataChatRepositoryAdapter
import com.chatway.data.repository.DataUserRepositoryAdapter
import com.chatway.domain.repository.AuthRepository as DomainAuthRepository
import com.chatway.domain.repository.ChatRepository as DomainChatRepository
import com.chatway.domain.repository.UserRepository as DomainUserRepository
import com.chatway.data.repository.ChatRepository as DataChatRepository
import com.chatway.data.repository.UserRepository as DataUserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDomainAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): DomainAuthRepository
    
    @Binds
    @Singleton
    abstract fun bindDomainChatRepository(
        chatRepositoryImpl: ChatRepositoryImpl
    ): DomainChatRepository
    
    @Binds
    @Singleton
    abstract fun bindDomainUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): DomainUserRepository

    @Binds
    @Singleton
    abstract fun bindAutoTranslationRepository(
        autoTranslationRepositoryImpl: AutoTranslationRepositoryImpl
    ): AutoTranslationRepository

    @Binds
    @Singleton
    abstract fun bindDataChatRepository(
        adapter: DataChatRepositoryAdapter
    ): DataChatRepository
    
    @Binds
    @Singleton
    abstract fun bindDataUserRepository(
        adapter: DataUserRepositoryAdapter
    ): DataUserRepository
}