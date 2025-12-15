package com.chatway.domain.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val profileImageUrl: String = "",
    val bio: String = "Hey there! I am using ChatWay.",
    val about: String = "Hey there! I am using ChatWay.",
    val phoneNumber: String = "",
    val phone: String = "",
    val status: String = "Hey there! I am using ChatWay.",
    val isOnline: Boolean = false,
    val lastSeen: Long = System.currentTimeMillis(),
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val age: Int = 0
) {
    fun isAdult(): Boolean = age >= 18
}