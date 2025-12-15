package com.chatway.data.repository

import com.chatway.data.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun searchUsers(query: String): Flow<List<User>>
    suspend fun getUserById(userId: String): User?
    fun getUserByIdFlow(userId: String): Flow<User?>
    suspend fun updateFcmToken(token: String)
    suspend fun updateOnlineStatus(isOnline: Boolean)
    fun getCurrentUser(): Flow<User?>
    suspend fun updateUser(user: User)
}