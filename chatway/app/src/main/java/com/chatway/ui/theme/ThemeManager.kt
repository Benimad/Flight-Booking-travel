package com.chatway.ui.theme

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import android.content.Context

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")
private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")

class ThemeManager(private val context: Context) {
    val isDarkMode = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE_KEY] ?: false
    }

    suspend fun toggleDarkMode() {
        context.dataStore.edit { preferences ->
            val currentMode = preferences[DARK_MODE_KEY] ?: false
            preferences[DARK_MODE_KEY] = !currentMode
        }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = isDark
        }
    }
}

@Composable
fun ChatWayTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = DeepIndigo,
            onPrimary = Color.White,
            primaryContainer = IndigoDark,
            onPrimaryContainer = Color.White,
            secondary = SoftCyan,
            onSecondary = Color.White,
            secondaryContainer = CyanDark,
            onSecondaryContainer = Color.White,
            tertiary = MintGreen,
            onTertiary = Color.White,
            tertiaryContainer = TealAccent,
            onTertiaryContainer = Color.White,
            error = ErrorRed,
            onError = Color.White,
            errorContainer = CoralAccent,
            onErrorContainer = Color.White,
            background = BackgroundDark,
            onBackground = TextPrimaryDark,
            surface = SurfaceDark,
            onSurface = TextPrimaryDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = TextSecondaryDark,
            outline = DividerDark,
            outlineVariant = DividerDark.copy(alpha = 0.5f),
            scrim = Color.Black,
            inverseSurface = SurfaceLight,
            inverseOnSurface = TextPrimaryLight,
            inversePrimary = DeepIndigo,
            surfaceDim = SurfaceDark.copy(alpha = 0.8f),
            surfaceBright = SurfaceVariantDark,
            surfaceContainerLowest = BackgroundDark,
            surfaceContainerLow = SurfaceDark,
            surfaceContainer = SurfaceVariantDark,
            surfaceContainerHigh = SurfaceVariantDark.copy(alpha = 1.2f),
            surfaceContainerHighest = TextSecondaryDark.copy(alpha = 0.1f)
        )
    } else {
        lightColorScheme(
            primary = DeepIndigo,
            onPrimary = Color.White,
            primaryContainer = IndigoLight,
            onPrimaryContainer = Color.White,
            secondary = SoftCyan,
            onSecondary = Color.White,
            secondaryContainer = CyanLight,
            onSecondaryContainer = Color.White,
            tertiary = MintGreen,
            onTertiary = Color.White,
            tertiaryContainer = TealAccent,
            onTertiaryContainer = Color.White,
            error = ErrorRed,
            onError = Color.White,
            errorContainer = CoralLight,
            onErrorContainer = Color.White,
            background = BackgroundLight,
            onBackground = TextPrimaryLight,
            surface = SurfaceLight,
            onSurface = TextPrimaryLight,
            surfaceVariant = SurfaceVariantLight,
            onSurfaceVariant = TextSecondaryLight,
            outline = DividerLight,
            outlineVariant = DividerLight.copy(alpha = 0.5f),
            scrim = Color.Black,
            inverseSurface = SurfaceDark,
            inverseOnSurface = TextPrimaryDark,
            inversePrimary = IndigoLight,
            surfaceDim = SurfaceLight.copy(alpha = 0.8f),
            surfaceBright = Color.White,
            surfaceContainerLowest = BackgroundLight,
            surfaceContainerLow = SurfaceLight,
            surfaceContainer = SurfaceVariantLight,
            surfaceContainerHigh = Color.White,
            surfaceContainerHighest = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun AnimatedThemeTransition(
    isDarkTheme: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedContent(
        targetState = isDarkTheme,
        transitionSpec = {
            fadeIn(
                animationSpec = tween(300, easing = EaseInOut)
            ) with fadeOut(
                animationSpec = tween(300, easing = EaseInOut)
            )
        }
    ) { darkTheme ->
        ChatWayTheme(
            isDarkTheme = darkTheme,
            content = content
        )
    }
}