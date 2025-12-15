package com.chatway.data.repository

import com.chatway.data.local.dao.UserDao
import com.chatway.data.local.entities.UserEntity
import com.chatway.data.remote.FirestoreDataSource
import com.chatway.data.model.User as DataUser
import com.chatway.domain.model.User
import com.chatway.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource,
    private val userDao: UserDao
) : UserRepository {

    override suspend fun createUser(user: User): Result<Unit> {
        return try {
            val userMap = mapOf(
                "uid" to user.uid,
                "name" to user.name,
                "email" to user.email,
                "photoUrl" to user.photoUrl,
                "about" to user.about,
                "phoneNumber" to user.phoneNumber,
                "isOnline" to user.isOnline,
                "lastSeen" to user.lastSeen,
                "fcmToken" to user.fcmToken,
                "createdAt" to user.createdAt,
                "age" to user.age
            )
            firestoreDataSource.createUser(user.uid, userMap)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUser(uid: String): Result<User> {
        return try {
            val result = firestoreDataSource.getUser(uid)
            result.map { it.toDomainUser() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUser(uid: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            firestoreDataSource.updateUser(uid, updates)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllUsers(): Flow<List<User>> = flow {
        val result = firestoreDataSource.getAllUsersOnce()
        result.onSuccess { documents ->
            emit(documents.map { it.toDomainUser() })
        }.onFailure {
            emit(emptyList())
        }
    }

    override suspend fun searchUsers(query: String): Result<List<User>> {
        return try {
            val result = firestoreDataSource.searchUsers(query)
            result.map { documents -> documents.map { it.toDomainUser() } }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUserOnlineStatus(uid: String, isOnline: Boolean, lastSeen: Long): Result<Unit> {
        return try {
            val updates = mapOf(
                "isOnline" to isOnline,
                "lastSeen" to lastSeen
            )
            firestoreDataSource.updateUser(uid, updates)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserOnlineStatus(uid: String): Flow<User?> = flow {
        val result = firestoreDataSource.getUser(uid)
        result.onSuccess { document ->
            emit(document.toDomainUser())
        }.onFailure {
            emit(null)
        }
    }

    // Extension functions for conversion
    private fun com.google.firebase.firestore.DocumentSnapshot.toDomainUser(): User {
        return User(
            uid = getString("uid") ?: id,
            name = getString("name") ?: "",
            email = getString("email") ?: "",
            photoUrl = getString("photoUrl") ?: "",
            about = getString("about") ?: "Hey there! I am using ChatWay.",
            phoneNumber = getString("phoneNumber") ?: "",
            isOnline = getBoolean("isOnline") ?: false,
            lastSeen = getLong("lastSeen") ?: System.currentTimeMillis(),
            fcmToken = getString("fcmToken") ?: "",
            createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
            age = getLong("age")?.toInt() ?: 0
        )
    }
}
