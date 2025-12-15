package com.chatway.data.model

data class ImageEnhancementSettings(
    val autoEnhance: Boolean = true,
    val noiseReduction: Boolean = true,
    val upscaling: Boolean = true,
    val brightnessOptimization: Boolean = true,
    val qualityLevel: EnhancementQuality = EnhancementQuality.HIGH
)

enum class EnhancementQuality {
    LOW, MEDIUM, HIGH, ULTRA
}

data class EnhancementResult(
    val originalPath: String,
    val enhancedPath: String,
    val improvements: List<Enhancement>,
    val processingTimeMs: Long,
    val fileSizeReduction: Float // Pourcentage
)

data class Enhancement(
    val type: EnhancementType,
    val applied: Boolean,
    val improvement: Float // 0.0 à 1.0
)

enum class EnhancementType {
    NOISE_REDUCTION,
    UPSCALING,
    BRIGHTNESS,
    CONTRAST,
    SHARPNESS,
    COLOR_CORRECTION
}