package com.chatway.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String? = null,
    val profilePhoto: String? = null,
    val info: String = "<CODE BLOODED/>",
    val isOnline: Boolean = false,
    val lastSeen: Long = 0L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val privacySettings: Map<String, Boolean> = getDefaultPrivacySettings(),
    val notificationSettings: Map<String, Boolean> = getDefaultNotificationSettings(),
    val chatSettings: Map<String, Any> = getDefaultChatSettings(),
    val fcmToken: String? = null,
    val isActive: Boolean = true
) {
    companion object {
        fun getDefaultPrivacySettings(): Map<String, Boolean> = mapOf(
            "showLastSeen" to true,
            "showOnlineStatus" to true,
            "showProfilePhoto" to true,
            "showAbout" to true,
            "readReceipts" to true,
            "allowGroupInvites" to true,
            "allowCallsFromContacts" to true
        )

        fun getDefaultNotificationSettings(): Map<String, Boolean> = mapOf(
            "messageNotifications" to true,
            "groupNotifications" to true,
            "callNotifications" to true,
            "showPreviews" to true,
            "soundEnabled" to true,
            "vibrationEnabled" to true,
            "ledNotifications" to true,
            "inAppSounds" to true,
            "inAppVibration" to true,
            "inAppPreview" to true
        )

        fun getDefaultChatSettings(): Map<String, Any> = mapOf(
            "fontSize" to "medium",
            "wallpaper" to "default",
            "enterIsSend" to false,
            "mediaVisibility" to true,
            "archiveAllChats" to false,
            "keepChatsArchived" to false,
            "backupFrequency" to "daily",
            "autoDownloadPhotos" to true,
            "autoDownloadVideos" to false,
            "autoDownloadAudio" to true,
            "autoDownloadDocuments" to false
        )
    }
}

// Additional data classes for settings management
data class PrivacySettings(
    val showLastSeen: Boolean = true,
    val showOnlineStatus: Boolean = true,
    val showProfilePhoto: Boolean = true,
    val showAbout: Boolean = true,
    val readReceipts: Boolean = true,
    val allowGroupInvites: Boolean = true,
    val allowCallsFromContacts: Boolean = true
)

data class NotificationSettings(
    val messageNotifications: Boolean = true,
    val groupNotifications: Boolean = true,
    val callNotifications: Boolean = true,
    val showPreviews: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val ledNotifications: Boolean = true,
    val inAppSounds: Boolean = true,
    val inAppVibration: Boolean = true,
    val inAppPreview: Boolean = true
)

data class ChatSettings(
    val fontSize: String = "medium", // small, medium, large, extra_large
    val wallpaper: String = "default",
    val enterIsSend: Boolean = false,
    val mediaVisibility: Boolean = true,
    val archiveAllChats: Boolean = false,
    val keepChatsArchived: Boolean = false,
    val backupFrequency: String = "daily", // never, daily, weekly, monthly
    val autoDownloadPhotos: Boolean = true,
    val autoDownloadVideos: Boolean = false,
    val autoDownloadAudio: Boolean = true,
    val autoDownloadDocuments: Boolean = false
)

// Profile update request models
data class ProfileUpdateRequest(
    val name: String? = null,
    val info: String? = null,
    val profilePhoto: String? = null,
    val phoneNumber: String? = null
)

data class PrivacyUpdateRequest(
    val setting: String,
    val value: Boolean
)

data class NotificationUpdateRequest(
    val setting: String,
    val value: Boolean
)

data class ChatUpdateRequest(
    val setting: String,
    val value: Any
)