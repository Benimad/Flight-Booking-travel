package com.chatway.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ═══════════════════════════════════════════════════════════════════════════
// 🌙 DARK THEME COLOR SCHEME - PREMIUM ELECTRIC BLUE
// ═══════════════════════════════════════════════════════════════════════════
private val DarkColorScheme = darkColorScheme(
    // Primary Colors - Electric Blue
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueDark,
    onPrimaryContainer = TextPrimaryDark,

    // Secondary Colors - Cyan
    secondary = SoftCyan,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextSecondaryDark,

    // Tertiary Colors - Purple (Premium)
    tertiary = PurpleAccent,
    onTertiary = Color.White,
    tertiaryContainer = PurpleDark,
    onTertiaryContainer = Color.White,

    // Background & Surface
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,

    // Error & Outline
    outline = DividerDark,
    outlineVariant = OutlineDark,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = CoralLight,
    onErrorContainer = Color.White,

    // Inverse Colors
    inversePrimary = ElectricBlueLight,
    inverseSurface = SurfaceLight,
    inverseOnSurface = TextPrimaryLight,

    // Scrim
    scrim = OverlayDark
)

// ═══════════════════════════════════════════════════════════════════════════
// 🌞 LIGHT THEME COLOR SCHEME - PREMIUM ELECTRIC BLUE
// ═══════════════════════════════════════════════════════════════════════════
private val LightColorScheme = lightColorScheme(
    // Primary Colors - Electric Blue
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueLight,
    onPrimaryContainer = TextPrimaryLight,

    // Secondary Colors - Cyan
    secondary = SoftCyan,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = TextSecondaryLight,

    // Tertiary Colors - Purple (Premium)
    tertiary = PurpleAccent,
    onTertiary = Color.White,
    tertiaryContainer = PurpleLight,
    onTertiaryContainer = Color.White,

    // Background & Surface
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,

    // Error & Outline
    outline = DividerLight,
    outlineVariant = OutlineLight,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = CoralLight.copy(alpha = 0.1f),
    onErrorContainer = ErrorRed,

    // Inverse Colors
    inversePrimary = ElectricBlueDark,
    inverseSurface = SurfaceDark,
    inverseOnSurface = TextPrimaryDark,

    // Scrim
    scrim = OverlayLight
)

// ═══════════════════════════════════════════════════════════════════════════
// 🎨 CHATWAY THEME COMPOSABLE
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun ChatwayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    // Set to false to maintain brand consistency
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Use Electric Blue for status bar in light mode, dark blue in dark mode
            window.statusBarColor = if (darkTheme) {
                BackgroundDark.toArgb()
            } else {
                ElectricBlue.toArgb()
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

// ═══════════════════════════════════════════════════════════════════════════
// 🎨 CHATWAY COLORS OBJECT - Easy Access to Theme Colors
// ═══════════════════════════════════════════════════════════════════════════
object ChatwayColors {
    // Primary Brand
    val primary = ElectricBlue
    val primaryLight = ElectricBlueLight
    val primaryDark = ElectricBlueDark
    val primaryVibrant = ElectricBlueVibrant

    // Accent Colors
    val accent = SoftCyan
    val accentSecondary = MintGreen
    val premium = PurpleAccent

    // Semantic Colors
    val success = SuccessGreen
    val error = ErrorRed
    val warning = WarningAmber
    val info = InfoBlue

    // Status Colors
    val online = OnlineGreen
    val offline = OfflineGray
    val typing = TypingIndicator
    val seen = SeenBlue
    val delivered = DeliveredGray

    // UI Elements
    val unreadBadge = UnreadBadge
    val notificationBadge = NotificationBadge

    @Composable
    fun getBackgroundColor(isDark: Boolean = isSystemInDarkTheme()): Color =
        if (isDark) BackgroundDark else BackgroundLight

    @Composable
    fun getSurfaceColor(isDark: Boolean = isSystemInDarkTheme()): Color =
        if (isDark) SurfaceDark else SurfaceLight

    @Composable
    fun getTextPrimaryColor(isDark: Boolean = isSystemInDarkTheme()): Color =
        if (isDark) TextPrimaryDark else TextPrimaryLight

    @Composable
    fun getTextSecondaryColor(isDark: Boolean = isSystemInDarkTheme()): Color =
        if (isDark) TextSecondaryDark else TextSecondaryLight
}
