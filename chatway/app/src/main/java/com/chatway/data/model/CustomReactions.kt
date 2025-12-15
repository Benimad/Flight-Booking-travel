package com.chatway.data.model

data class CustomReaction(
    val id: String,
    val messageId: String,
    val userId: String,
    val type: ReactionType,
    val content: String, // Emoji, sticker ID, GIF URL, ou texte audio
    val timestamp: Long = System.currentTimeMillis(),
    val vibrationPattern: List<Long>? = null
)

enum class ReactionType {
    EMOJI,
    ANIMATED_EMOJI,
    STICKER,
    GIF,
    VOICE_REACTION,
    HAPTIC_REACTION,
    CUSTOM_ANIMATION
}

data class VoiceReaction(
    val id: String,
    val audioPath: String,
    val duration: Long,
    val waveform: List<Float>,
    val text: String // Transcription pour affichage
)

data class HapticReaction(
    val id: String,
    val name: String,
    val pattern: List<Long>,
    val intensity: HapticIntensity
)

enum class HapticIntensity {
    LIGHT, MEDIUM, STRONG
}

data class ReactionPack(
    val id: String,
    val name: String,
    val description: String,
    val reactions: List<ReactionItem>,
    val isPremium: Boolean = false,
    val downloadUrl: String? = null
)

data class ReactionItem(
    val id: String,
    val type: ReactionType,
    val content: String,
    val preview: String,
    val name: String
)