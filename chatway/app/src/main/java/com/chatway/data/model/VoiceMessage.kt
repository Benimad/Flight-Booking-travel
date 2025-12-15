package com.chatway.data.model

data class VoiceMessage(
    val id: String,
    val audioPath: String,
    val duration: Long, // en millisecondes
    val waveform: List<Float>, // Données pour affichage waveform
    val transcription: String? = null,
    val translation: String? = null,
    val isTranscribing: Boolean = false,
    val isTranslating: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val isNoiseReduced: Boolean = false
)

data class VoiceSettings(
    val autoTranscribe: Boolean = true,
    val autoTranslate: Boolean = false,
    val noiseReduction: Boolean = true,
    val defaultPlaybackSpeed: Float = 1.0f,
    val transcriptionLanguage: String = "auto",
    val translationLanguage: String = "en"
)

data class AudioProcessingResult(
    val originalPath: String,
    val processedPath: String,
    val transcription: String?,
    val translation: String?,
    val waveformData: List<Float>,
    val processingTimeMs: Long
)

enum class PlaybackSpeed(val value: Float, val label: String) {
    SLOW(0.75f, "0.75x"),
    NORMAL(1.0f, "1x"),
    FAST(1.25f, "1.25x"),
    FASTER(1.5f, "1.5x"),
    FASTEST(2.0f, "2x"),
    ULTRA_FAST(3.0f, "3x")
}