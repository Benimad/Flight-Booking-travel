package com.chatway.data.repository

import com.chatway.data.model.User
import com.chatway.domain.repository.UserRepository as DomainUserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataUserRepositoryAdapter @Inject constructor(
    private val domainUserRepository: DomainUserRepository
) : UserRepository {

    override fun searchUsers(query: String): Flow<List<User>> {
        return domainUserRepository.getAllUsers().map { domainUsers ->
            domainUsers.filter { it.name.contains(query, ignoreCase = true) }
                .map { it.toDataUser() }
        }
    }

    override suspend fun getUserById(userId: String): User? {
        return try {
            val result = domainUserRepository.getUser(userId)
            result.getOrNull()?.toDataUser()
        } catch (e: Exception) {
            null
        }
    }

    override fun getUserByIdFlow(userId: String): Flow<User?> {
        return domainUserRepository.getUserOnlineStatus(userId).map { it?.toDataUser() }
    }

    override suspend fun updateFcmToken(token: String) {
        // TODO: Implement
    }

    override suspend fun updateOnlineStatus(isOnline: Boolean) {
        // TODO: Implement
    }

    override fun getCurrentUser(): Flow<User?> {
        return domainUserRepository.getAllUsers().map { it.firstOrNull()?.toDataUser() }
    }

    override suspend fun updateUser(user: User) {
        val updates = mapOf(
            "name" to user.name,
            "email" to user.email,
            "photoUrl" to user.photoUrl,
            "about" to user.about,
            "phoneNumber" to user.phoneNumber,
            "isOnline" to user.isOnline,
            "lastSeen" to user.lastSeen,
            "fcmToken" to user.fcmToken
        )
        domainUserRepository.updateUser(user.uid, updates)
    }

    private fun com.chatway.domain.model.User.toDataUser(): User {
        return User(
            uid = uid,
            name = name,
            email = email,
            photoUrl = photoUrl,
            about = about,
            phoneNumber = phoneNumber,
            isOnline = isOnline,
            lastSeen = lastSeen,
            fcmToken = fcmToken,
            createdAt = createdAt
        )
    }
}
