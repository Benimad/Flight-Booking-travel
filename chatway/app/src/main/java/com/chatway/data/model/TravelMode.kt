package com.chatway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "travel_settings")
data class TravelSettings(
    @PrimaryKey val id: String = "travel_mode",
    val isEnabled: Boolean = false,
    val targetLanguage: String = "en",
    val targetCurrency: String = "USD", 
    val targetTimezone: String = "UTC",
    val autoTranslate: Boolean = true,
    val autoCurrency: Boolean = true,
    val autoTimezone: Boolean = true
)

data class TranslatedMessage(
    val originalText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val confidence: Float
)

data class CurrencyConversion(
    val originalAmount: Double,
    val originalCurrency: String,
    val convertedAmount: Double,
    val targetCurrency: String,
    val exchangeRate: Double,
    val timestamp: Long
)