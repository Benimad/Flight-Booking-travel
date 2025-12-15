package com.example.kidslearning.data.models

/**
 * Data class representing a letter in the alphabet
 */
data class Letter(
    val id: String,
    val character: String,
    val soundFile: String,
    val category: AlphabetType,
    val strokeCount: Int = 1,
    val example: String? = null
)

/**
 * Enum representing the type of alphabet
 */
enum class AlphabetType {
    ARABIC,
    FRENCH
}

/**
 * Data class representing drawing path data
 */
data class DrawingPath(
    val points: List<Offset>,
    val strokeWidth: Float = 12f,
    val color: Long = 0xFFF5A623
)

/**
 * Data class representing offset point
 */
data class Offset(
    val x: Float,
    val y: Float
)

/**
 * Data class for letter progress tracking
 */
data class LetterProgress(
    val letterId: String,
    val completed: Boolean = false,
    val attempts: Int = 0,
    val lastAttemptTimestamp: Long = 0L
)
