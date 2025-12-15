package com.chatway.data.repository

import com.chatway.domain.model.Contact
import com.chatway.data.model.Group
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    companion object {
        private const val GROUPS_COLLECTION = "groups"
        private const val USERS_COLLECTION = "users"
    }

    suspend fun getContacts(): List<Contact> {
        return try {
            val currentUserId = auth.currentUser?.uid ?: return emptyList()
            val snapshot = firestore.collection(USERS_COLLECTION)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                if (doc.id != currentUserId) {
                    Contact(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        photoUrl = doc.getString("photoUrl"),
                        isOnline = doc.getBoolean("isOnline") ?: false,
                        email = doc.getString("email") ?: "",
                        phoneNumber = doc.getString("phoneNumber") ?: "",
                        phone = doc.getString("phoneNumber") ?: "",
                        status = doc.getString("bio") ?: "",
                        lastSeen = doc.getLong("lastSeen") ?: System.currentTimeMillis()
                    )
                } else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createGroup(group: Group): Result<String> {
        return try {
            val groupRef = firestore.collection(GROUPS_COLLECTION).document()
            val groupWithId = group.copy(id = groupRef.id)
            groupRef.set(groupWithId).await()
            Result.success(groupRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGroup(groupId: String): Group? {
        return try {
            val doc = firestore.collection(GROUPS_COLLECTION)
                .document(groupId)
                .get()
                .await()
            doc.toObject(Group::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateGroup(group: Group): Result<Unit> {
        return try {
            firestore.collection(GROUPS_COLLECTION)
                .document(group.id)
                .set(group)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGroup(groupId: String): Result<Unit> {
        return try {
            firestore.collection(GROUPS_COLLECTION)
                .document(groupId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
