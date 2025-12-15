package com.example.kidslearning.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.data.models.Letter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Repository for managing alphabet data
 */
class AlphabetRepository(private val context: Context) {

    private val gson = Gson()
    
    /**
     * Get all letters for a specific alphabet type
     */
    suspend fun getLetters(type: AlphabetType): List<Letter> = withContext(Dispatchers.IO) {
        val fileName = when (type) {
            AlphabetType.ARABIC -> "arabic_alphabet.json"
            AlphabetType.FRENCH -> "french_alphabet.json"
        }
        
        try {
            val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<Letter>>() {}.type
            gson.fromJson<List<Letter>>(jsonString, listType)
        } catch (e: IOException) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Get a specific letter by ID
     */
    suspend fun getLetterById(id: String, type: AlphabetType): Letter? = 
        getLetters(type).find { it.id == id }
    
    /**
     * Get letter colors (rainbow pattern)
     */
    fun getLetterColor(index: Int): Long {
        val colors = listOf(
            0xFFFF6B6B, // Red
            0xFFFFA500, // Orange
            0xFFFFD93D, // Yellow
            0xFF6BCB77, // Green
            0xFF4D96FF, // Blue
            0xFF9B59B6, // Purple
            0xFFFF85B3, // Pink
            0xFF1ABC9C  // Teal
        )
        return colors[index % colors.size]
    }
}
