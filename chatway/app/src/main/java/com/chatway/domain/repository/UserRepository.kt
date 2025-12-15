package com.chatway.domain.repository

import com.chatway.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun createUser(user: User): Result<Unit>
    suspend fun getUser(uid: String): Result<User>
    suspend fun updateUser(uid: String, updates: Map<String, Any>): Result<Unit>
    fun getAllUsers(): Flow<List<User>>
    suspend fun searchUsers(query: String): Result<List<User>>
    suspend fun updateUserOnlineStatus(uid: String, isOnline: Boolean, lastSeen: Long): Result<Unit>
    fun getUserOnlineStatus(uid: String): Flow<User?>
}