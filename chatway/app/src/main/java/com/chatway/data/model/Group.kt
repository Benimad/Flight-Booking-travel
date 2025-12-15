package com.chatway.data.model

import com.google.firebase.firestore.PropertyName

data class Group(
    @PropertyName("id")
    val id: String = "",
    
    @PropertyName("name") 
    val name: String = "",
    
    @PropertyName("description")
    val description: String = "",
    
    @PropertyName("photoUrl")
    val photoUrl: String? = null,
    
    @PropertyName("createdBy")
    val createdBy: String = "",
    
    @PropertyName("createdAt")
    val createdAt: Long = 0L,
    
    @PropertyName("lastMessageTime")
    val lastMessageTime: Long = 0L,
    
    @PropertyName("lastMessage")
    val lastMessage: String = "",
    
    @PropertyName("lastMessageSenderId")
    val lastMessageSenderId: String = "",
    
    @PropertyName("members")
    val members: List<String> = emptyList(),
    
    @PropertyName("admins")
    val admins: List<String> = emptyList(),
    
    @PropertyName("isActive")
    val isActive: Boolean = true,
    
    @PropertyName("settings")
    val settings: GroupSettings = GroupSettings()
) {
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        name = "",
        description = "",
        photoUrl = null,
        createdBy = "",
        createdAt = 0L,
        lastMessageTime = 0L,
        lastMessage = "",
        lastMessageSenderId = "",
        members = emptyList(),
        admins = emptyList(),
        isActive = true,
        settings = GroupSettings()
    )
}

data class GroupSettings(
    @PropertyName("onlyAdminsCanMessage")
    val onlyAdminsCanMessage: Boolean = false,
    
    @PropertyName("onlyAdminsCanEditInfo")
    val onlyAdminsCanEditInfo: Boolean = true,
    
    @PropertyName("disappearingMessagesEnabled")
    val disappearingMessagesEnabled: Boolean = false,
    
    @PropertyName("disappearingMessagesDuration")
    val disappearingMessagesDuration: Long = 604800000L, // 7 days
    
    @PropertyName("muteNotifications")
    val muteNotifications: Boolean = false,
    
    @PropertyName("customWallpaper")
    val customWallpaper: String? = null
) {
    // No-argument constructor for Firestore
    constructor() : this(
        onlyAdminsCanMessage = false,
        onlyAdminsCanEditInfo = true,
        disappearingMessagesEnabled = false,
        disappearingMessagesDuration = 604800000L,
        muteNotifications = false,
        customWallpaper = null
    )
}