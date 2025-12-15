package com.chatway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "auto_translation_settings")
data class AutoTranslationSettings(
    @PrimaryKey val conversationId: String,
    val isEnabled: Boolean = false,
    val myLanguage: String = "en",
    val partnerLanguage: String = "auto",
    val translateIncoming: Boolean = true,
    val translateOutgoing: Boolean = true
)

data class TranslatedMessagePair(
    val messageId: String,
    val originalText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val isOutgoing: Boolean
)