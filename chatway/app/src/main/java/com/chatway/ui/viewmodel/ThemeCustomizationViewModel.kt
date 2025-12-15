package com.chatway.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatway.ui.screens.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeCustomizationViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ThemeCustomizationUiState())
    val uiState: StateFlow<ThemeCustomizationUiState> = _uiState.asStateFlow()

    fun selectColorTheme(theme: ColorTheme) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedColorTheme = theme,
                currentTheme = _uiState.value.currentTheme.copy(
                    primaryColor = theme.primaryColor,
                    accentColor = theme.accentColor
                )
            )
        }
    }

    fun selectWallpaper(wallpaper: ChatWallpaper) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedWallpaper = wallpaper,
                currentTheme = _uiState.value.currentTheme.copy(
                    wallpaper = wallpaper
                )
            )
        }
    }

    fun selectBubbleStyle(style: BubbleStyle) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedBubbleStyle = style,
                currentTheme = _uiState.value.currentTheme.copy(
                    bubbleStyle = style
                )
            )
        }
    }

    fun selectFont(font: FontFamily) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedFont = font,
                currentTheme = _uiState.value.currentTheme.copy(
                    font = font
                )
            )
        }
    }

    fun selectEmojiPack(pack: EmojiPack) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedEmojiPack = pack
            )
        }
    }

    fun updateAdvancedSetting(setting: String, value: Any) {
        viewModelScope.launch {
            val currentSettings = _uiState.value.advancedSettings
            val updatedSettings = when (setting) {
                "isDarkMode" -> currentSettings.copy(isDarkMode = value as Boolean)
                "animationSpeed" -> currentSettings.copy(animationSpeed = value as Float)
                "transparency" -> currentSettings.copy(transparency = value as Float)
                "enableHapticFeedback" -> currentSettings.copy(enableHapticFeedback = value as Boolean)
                else -> currentSettings
            }
            _uiState.value = _uiState.value.copy(advancedSettings = updatedSettings)
        }
    }

    fun resetToDefault() {
        viewModelScope.launch {
            _uiState.value = ThemeCustomizationUiState()
        }
    }
}

data class ThemeCustomizationUiState(
    val currentTheme: CustomTheme = CustomTheme(
        name = "WhatsApp Classic",
        primaryColor = Color(0xFF075E54),
        accentColor = Color(0xFF25D366)
    ),
    val selectedColorTheme: ColorTheme = ColorTheme(
        name = "WhatsApp Classic",
        primaryColor = Color(0xFF075E54),
        accentColor = Color(0xFF25D366)
    ),
    val selectedWallpaper: ChatWallpaper = ChatWallpaper(
        name = "None",
        resourceName = null,
        type = WallpaperType.SOLID
    ),
    val selectedBubbleStyle: BubbleStyle = BubbleStyle(
        name = "Classic",
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ),
    val selectedFont: FontFamily = FontFamily.Default,
    val selectedEmojiPack: EmojiPack = EmojiPack(
        name = "Default",
        preview = "😀😍🎉"
    ),
    val advancedSettings: AdvancedThemeSettings = AdvancedThemeSettings()
)
