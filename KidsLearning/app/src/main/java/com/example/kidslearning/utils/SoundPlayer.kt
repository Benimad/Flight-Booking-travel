package com.example.kidslearning.utils

import android.content.Context
import android.media.MediaPlayer
import android.util.Log

/**
 * Utility class for playing sound effects and letter pronunciations
 */
class SoundPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    
    /**
     * Play sound from raw resources
     */
    fun playSound(resourceName: String) {
        try {
            releasePlayer()
            
            val resourceId = context.resources.getIdentifier(
                resourceName.replace(".mp3", ""),
                "raw",
                context.packageName
            )
            
            if (resourceId != 0) {
                mediaPlayer = MediaPlayer.create(context, resourceId)
                mediaPlayer?.setOnCompletionListener {
                    releasePlayer()
                }
                mediaPlayer?.start()
            } else {
                Log.w("SoundPlayer", "Sound resource not found: $resourceName")
                // Fallback: play default sound or show visual feedback
            }
        } catch (e: Exception) {
            Log.e("SoundPlayer", "Error playing sound: ${e.message}")
        }
    }
    
    /**
     * Play letter sound by ID
     */
    fun playLetterSound(letterId: String) {
        val resourceName = "letter_${letterId.lowercase()}"
        playSound(resourceName)
    }
    
    /**
     * Play UI sound effect
     */
    fun playUISound(soundType: UISoundType) {
        val resourceName = when (soundType) {
            UISoundType.BUTTON_CLICK -> "ui_button_click"
            UISoundType.SUCCESS -> "ui_success"
            UISoundType.ERROR -> "ui_error"
            UISoundType.CELEBRATION -> "ui_celebration"
        }
        playSound(resourceName)
    }
    
    /**
     * Stop currently playing sound
     */
    fun stopSound() {
        mediaPlayer?.stop()
        releasePlayer()
    }
    
    /**
     * Release media player resources
     */
    private fun releasePlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
    
    /**
     * Cleanup when done
     */
    fun cleanup() {
        releasePlayer()
    }
}

/**
 * Enum for UI sound types
 */
enum class UISoundType {
    BUTTON_CLICK,
    SUCCESS,
    ERROR,
    CELEBRATION
}
