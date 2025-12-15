package com.chatway.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val about: String = "Hey there! I am using ChatWay.",
    val phoneNumber: String = "",
    val isOnline: Boolean = false,
    val lastSeen: Long = System.currentTimeMillis(),
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val age: Int = 0
)