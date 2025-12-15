package com.chatway.data.mapper

import com.chatway.data.model.User as DataUser
import com.chatway.domain.model.User as DomainUser
import com.chatway.data.model.Message as DataMessage
import com.chatway.domain.model.Message as DomainMessage
import com.chatway.data.model.Conversation as DataConversation
import com.chatway.domain.model.Conversation as DomainConversation
import com.chatway.data.model.MessageType as DataMessageType
import com.chatway.domain.model.MessageType as DomainMessageType
import com.chatway.data.model.MessageStatus as DataMessageStatus
import com.chatway.domain.model.MessageStatus as DomainMessageStatus

fun DataUser.toDomain(): DomainUser = DomainUser(
    uid = uid,
    name = name,
    email = email,
    photoUrl = photoUrl,
    profileImageUrl = profileImageUrl,
    bio = bio,
    about = about,
    phoneNumber = phoneNumber,
    phone = phoneNumber,
    status = about,
    isOnline = isOnline,
    lastSeen = lastSeen,
    fcmToken = fcmToken,
    createdAt = createdAt
)

fun DomainUser.toData(): DataUser = DataUser(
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

fun DataMessage.toDomain(): DomainMessage = DomainMessage(
    id = id,
    conversationId = conversationId,
    senderId = senderId,
    senderName = senderName,
    senderPhotoUrl = senderPhotoUrl,
    text = text,
    content = content,
    imageUrl = imageUrl,
    mediaUrl = mediaUrl,
    audioUrl = audioUrl,
    videoUrl = videoUrl,
    documentUrl = documentUrl,
    replyToContent = replyToContent,
    type = type.toDomain(),
    timestamp = timestamp,
    status = status.toDomain(),
    replyToMessageId = replyToMessageId,
    replyToText = replyToText,
    isDeleted = isDeleted,
    localImagePath = localImagePath
)

fun DomainMessage.toData(): DataMessage = DataMessage(
    id = id,
    conversationId = conversationId,
    senderId = senderId,
    senderName = senderName,
    senderPhotoUrl = senderPhotoUrl,
    text = text,
    content = content,
    imageUrl = imageUrl,
    mediaUrl = mediaUrl,
    audioUrl = audioUrl,
    videoUrl = videoUrl,
    documentUrl = documentUrl,
    replyToContent = replyToContent,
    type = type.toData(),
    timestamp = timestamp,
    status = status.toData(),
    replyToMessageId = replyToMessageId,
    replyToText = replyToText,
    isDeleted = isDeleted,
    localImagePath = localImagePath
)

fun DataConversation.toDomain(): DomainConversation = DomainConversation(
    id = id,
    participants = participants,
    participantNames = participantNames,
    participantPhotos = participantPhotos,
    lastMessage = lastMessage,
    lastMessageSenderId = lastMessageSenderId,
    lastMessageTime = lastMessageTime,
    lastMessageType = lastMessageType.toDomain(),
    unreadCount = unreadCount,
    isGroup = isGroup,
    groupName = groupName,
    groupPhotoUrl = groupPhotoUrl,
    groupAdmins = groupAdmins,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun DomainConversation.toData(): DataConversation = DataConversation(
    id = id,
    participants = participants,
    participantNames = participantNames,
    participantPhotos = participantPhotos,
    lastMessage = lastMessage,
    lastMessageSenderId = lastMessageSenderId,
    lastMessageTime = lastMessageTime,
    lastMessageType = lastMessageType.toData(),
    unreadCount = unreadCount,
    isGroup = isGroup,
    groupName = groupName,
    groupPhotoUrl = groupPhotoUrl,
    groupAdmins = groupAdmins,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun DataMessageType.toDomain(): DomainMessageType = when (this) {
    DataMessageType.TEXT -> DomainMessageType.TEXT
    DataMessageType.IMAGE -> DomainMessageType.IMAGE
    DataMessageType.AUDIO -> DomainMessageType.AUDIO
    DataMessageType.VIDEO -> DomainMessageType.VIDEO
    DataMessageType.DOCUMENT -> DomainMessageType.DOCUMENT
    DataMessageType.VOICE -> DomainMessageType.VOICE
}

fun DomainMessageType.toData(): DataMessageType = when (this) {
    DomainMessageType.TEXT -> DataMessageType.TEXT
    DomainMessageType.IMAGE -> DataMessageType.IMAGE
    DomainMessageType.AUDIO -> DataMessageType.AUDIO
    DomainMessageType.VIDEO -> DataMessageType.VIDEO
    DomainMessageType.DOCUMENT -> DataMessageType.DOCUMENT
    DomainMessageType.VOICE -> DataMessageType.VOICE
}

fun DataMessageStatus.toDomain(): DomainMessageStatus = when (this) {
    DataMessageStatus.PENDING -> DomainMessageStatus.PENDING
    DataMessageStatus.SENDING -> DomainMessageStatus.SENDING
    DataMessageStatus.SENT -> DomainMessageStatus.SENT
    DataMessageStatus.DELIVERED -> DomainMessageStatus.DELIVERED
    DataMessageStatus.READ -> DomainMessageStatus.READ
    DataMessageStatus.FAILED -> DomainMessageStatus.FAILED
}

fun DomainMessageStatus.toData(): DataMessageStatus = when (this) {
    DomainMessageStatus.PENDING -> DataMessageStatus.PENDING
    DomainMessageStatus.SENDING -> DataMessageStatus.SENDING
    DomainMessageStatus.SENT -> DataMessageStatus.SENT
    DomainMessageStatus.DELIVERED -> DataMessageStatus.DELIVERED
    DomainMessageStatus.READ -> DataMessageStatus.READ
    DomainMessageStatus.FAILED -> DataMessageStatus.FAILED
}
