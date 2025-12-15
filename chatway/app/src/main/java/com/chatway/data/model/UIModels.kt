package com.chatway.data.model

data class Story(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val mediaUrl: String = "",
    val timestamp: String = "",
    val isViewed: Boolean = false,
    val isMyStory: Boolean = false
)

data class CallLog(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val timestamp: String = "",
    val duration: String = "",
    val isIncoming: Boolean = true,
    val isMissed: Boolean = false,
    val isVideoCall: Boolean = false
)

data class NetworkState(
    val isConnected: Boolean = true
)