package com.chatway.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.chatway.R

private enum class FontPack {
    JakartaInter,
    ManropeInter,
    SoraInter
}

/**
 * Change this to switch the whole app typography.
 */
private val activeFontPack: FontPack = FontPack.JakartaInter

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private fun googleFamily(name: String): FontFamily {
    val font = GoogleFont(name)
    return FontFamily(
        Font(googleFont = font, fontProvider = googleFontProvider, weight = FontWeight.Normal),
        Font(googleFont = font, fontProvider = googleFontProvider, weight = FontWeight.Medium),
        Font(googleFont = font, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
        Font(googleFont = font, fontProvider = googleFontProvider, weight = FontWeight.Bold)
    )
}

private val InterFamily = googleFamily("Inter")
private val JakartaFamily = googleFamily("Plus Jakarta Sans")
private val ManropeFamily = googleFamily("Manrope")
private val SoraFamily = googleFamily("Sora")

private val TitleFamily = when (activeFontPack) {
    FontPack.JakartaInter -> JakartaFamily
    FontPack.ManropeInter -> ManropeFamily
    FontPack.SoraInter -> SoraFamily
}

private val BodyFamily = InterFamily

// Material3 typography tuned for chat UI: readable body, expressive titles.
val Typography = Typography(
    // App bar title / large headings
    headlineLarge = TextStyle(
        fontFamily = TitleFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),

    // Section titles / chat names
    headlineMedium = TextStyle(
        fontFamily = TitleFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),

    // Message text / primary body (keep it light for long reading)
    bodyLarge = TextStyle(
        fontFamily = BodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),

    // Secondary body (previews, descriptions)
    bodyMedium = TextStyle(
        fontFamily = BodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),

    // Meta info (timestamps, status)
    bodySmall = TextStyle(
        fontFamily = BodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    ),

    // Buttons / chips
    labelLarge = TextStyle(
        fontFamily = TitleFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),

    // Field labels / tab text
    labelMedium = TextStyle(
        fontFamily = TitleFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),

    // Captions / helper text
    labelSmall = TextStyle(
        fontFamily = BodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)
