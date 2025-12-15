package com.example.kidslearning.utils

import android.graphics.Color

object ColorUtils {
    
    private val rainbowColors = intArrayOf(
        Color.parseColor("#FF5722"), // Red
        Color.parseColor("#FF9800"), // Orange
        Color.parseColor("#FFEB3B"), // Yellow
        Color.parseColor("#4CAF50"), // Green
        Color.parseColor("#2196F3"), // Blue
        Color.parseColor("#3F51B5"), // Indigo
        Color.parseColor("#9C27B0"), // Violet
        Color.parseColor("#E91E63"), // Pink
        Color.parseColor("#00BCD4"), // Turquoise
        Color.parseColor("#CDDC39")  // Lime
    )
    
    /**
     * Get rainbow color by index for letter tiles
     * Creates a colorful, engaging visual pattern
     */
    fun getRainbowColor(index: Int): Int {
        return rainbowColors[index % rainbowColors.size]
    }
    
    /**
     * Get color for letter state
     */
    fun getLetterStateColor(isLearned: Boolean, isMastered: Boolean): Int {
        return when {
            isMastered -> Color.parseColor("#FFD700") // Gold
            isLearned -> Color.parseColor("#C8E6C9")  // Light Green
            else -> Color.parseColor("#ECEFF1")       // Light Gray
        }
    }
    
    /**
     * Darken color for pressed state
     */
    fun darkenColor(color: Int, factor: Float = 0.8f): Int {
        val a = Color.alpha(color)
        val r = (Color.red(color) * factor).toInt()
        val g = (Color.green(color) * factor).toInt()
        val b = (Color.blue(color) * factor).toInt()
        return Color.argb(a, r, g, b)
    }
}
