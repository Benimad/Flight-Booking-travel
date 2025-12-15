package com.chatway.domain.model

data class Contact(
    val id: String = "",
    val name: String = "",
    val photoUrl: String? = null,
    val isOnline: Boolean = false,
    val isSelected: Boolean = false,
    val email: String = "",
    val phoneNumber: String = "",
    val phone: String = "",
    val status: String = "",
    val lastSeen: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromUser(user: User): Contact = Contact(
            id = user.uid,
            name = user.name,
            photoUrl = user.photoUrl,
            isOnline = user.isOnline,
            email = user.email,
            phoneNumber = user.phoneNumber
        )
    }
}

