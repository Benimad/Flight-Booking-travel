package com.chatway.data.model

import com.google.firebase.firestore.PropertyName

data class CallHistoryItem(
    @PropertyName("id")
    val id: String = "",
    
    @PropertyName("contactId")
    val contactId: String = "",
    
    @PropertyName("contactName")
    val contactName: String = "",
    
    @PropertyName("contactPhoto")
    val contactPhoto: String? = null,
    
    @PropertyName("isVideo")
    val isVideo: Boolean = false,
    
    @PropertyName("isIncoming")
    val isIncoming: Boolean = true,
    
    @PropertyName("isMissed")
    val isMissed: Boolean = false,
    
    @PropertyName("duration")
    val duration: Long = 0L, // in milliseconds
    
    @PropertyName("timestamp")
    val timestamp: Long = System.currentTimeMillis(),
    
    @PropertyName("callQuality")
    val callQuality: String = "good" // good, poor, fair
) {
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        contactId = "",
        contactName = "",
        contactPhoto = null,
        isVideo = false,
        isIncoming = true,
        isMissed = false,
        duration = 0L,
        timestamp = System.currentTimeMillis(),
        callQuality = "good"
    )
}

data class CallData(
    val callId: String = "",
    val callerName: String = "",
    val callerPhoto: String? = null,
    val callerPhone: String? = null,
    val remoteUserName: String = "",
    val remoteUserPhoto: String? = null,
    val isVideo: Boolean = false,
    val isIncoming: Boolean = true
)