package com.chatway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val profileImageUrl: String = "",
    val bio: String = "Hey there! I am using ChatWay.",
    val about: String = "Hey there! I am using ChatWay.",
    val phoneNumber: String = "",
    val isOnline: Boolean = false,
    val lastSeen: Long = System.currentTimeMillis(),
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// Firestore model (without Room annotations)
data class UserFirestore(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val profileImageUrl: String = "",
    val bio: String = "Hey there! I am using ChatWay.",
    val about: String = "Hey there! I am using ChatWay.",
    val phoneNumber: String = "",
    val isOnline: Boolean = false,
    val lastSeen: Timestamp? = null,
    val fcmToken: String = "",
    val createdAt: Timestamp? = null
)

// Extension functions for conversion
fun User.toFirestore(): UserFirestore {
    return UserFirestore(
        uid = uid,
        name = name,
        email = email,
        photoUrl = photoUrl,
        profileImageUrl = profileImageUrl,
        bio = bio,
        about = about,
        phoneNumber = phoneNumber,
        isOnline = isOnline,
        lastSeen = Timestamp(lastSeen / 1000, 0),
        fcmToken = fcmToken,
        createdAt = Timestamp(createdAt / 1000, 0)
    )
}

fun UserFirestore.toLocal(): User {
    return User(
        uid = uid,
        name = name,
        email = email,
        photoUrl = photoUrl,
        profileImageUrl = profileImageUrl,
        bio = bio,
        about = about,
        phoneNumber = phoneNumber,
        isOnline = isOnline,
        lastSeen = lastSeen?.seconds?.times(1000) ?: System.currentTimeMillis(),
        fcmToken = fcmToken,
        createdAt = createdAt?.seconds?.times(1000) ?: System.currentTimeMillis()
    )
}

// Extension function to convert data.model.User to domain.model.User
fun User.toDomain(): com.chatway.domain.model.User {
    return com.chatway.domain.model.User(
        uid = uid,
        name = name,
        email = email,
        photoUrl = photoUrl,
        profileImageUrl = profileImageUrl,
        bio = bio,
        about = about,
        phoneNumber = phoneNumber,
        phone = phoneNumber,
        status = bio,
        isOnline = isOnline,
        lastSeen = lastSeen,
        fcmToken = fcmToken,
        createdAt = createdAt
    )
}

// Extension function to convert domain.model.User to data.model.User
fun com.chatway.domain.model.User.toData(): User {
    return User(
        uid = uid,
        name = name,
        email = email,
        photoUrl = photoUrl,
        profileImageUrl = profileImageUrl,
        bio = bio,
        about = about,
        phoneNumber = phoneNumber,
        isOnline = isOnline,
        lastSeen = lastSeen,
        fcmToken = fcmToken,
        createdAt = createdAt
    )
}