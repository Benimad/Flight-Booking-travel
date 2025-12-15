package com.chatway.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ═══════════════════════════════════════════════════════════════════════════
// 🎨 CHATWAY PREMIUM DESIGN SYSTEM - GRADIENTS & EFFECTS
// ═══════════════════════════════════════════════════════════════════════════

object ChatwayGradients {

    // ═══════════════════════════════════════════════════════════════════════
    // 💬 MESSAGE BUBBLE GRADIENTS
    // ═══════════════════════════════════════════════════════════════════════

    val MessageSentGradient = Brush.linearGradient(
        colors = listOf(ElectricBlue, ElectricBlueLight, SoftCyan),
        start = Offset(0f, 0f),
        end = Offset(800f, 800f)
    )

    val MessageSentGradientAlt = Brush.linearGradient(
        colors = listOf(ElectricBlue, RoyalBlue),
        start = Offset(0f, 0f),
        end = Offset(500f, 500f)
    )

    val MessageSentVertical = Brush.verticalGradient(
        colors = listOf(ElectricBlue, ElectricBlueLight)
    )

    val MessageSentHorizontal = Brush.horizontalGradient(
        colors = listOf(ElectricBlue, SoftCyan)
    )

    // ═══════════════════════════════════════════════════════════════════════
    // 🌈 ACCENT GRADIENTS
    // ═══════════════════════════════════════════════════════════════════════

    val CyanGradient = Brush.linearGradient(
        colors = listOf(SoftCyan, MintGreen),
        start = Offset(0f, 0f),
        end = Offset(800f, 800f)
    )

    val AuroraGradient = Brush.linearGradient(
        colors = listOf(ElectricBlue, SoftCyan, MintGreen),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    val OceanGradient = Brush.linearGradient(
        colors = listOf(IndigoDeep, ElectricBlue, SoftCyan),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1500f)
    )

    // ═══════════════════════════════════════════════════════════════════════
    // 💎 PREMIUM FEATURE GRADIENTS
    // ═══════════════════════════════════════════════════════════════════════

    val PremiumGradient = Brush.linearGradient(
        colors = listOf(ElectricBlueVibrant, PurpleAccent),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    val PremiumGradientAlt = Brush.horizontalGradient(
        colors = listOf(PurpleAccent, PurpleLight)
    )

    val SunsetGradient = Brush.horizontalGradient(
        colors = listOf(CoralAccent, SunsetOrange, GoldenYellow)
    )

    val NeonGradient = Brush.linearGradient(
        colors = listOf(MintGreen, SoftCyan, ElectricBlue),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    // ═══════════════════════════════════════════════════════════════════════
    // 📱 STATUS RING GRADIENTS
    // ═══════════════════════════════════════════════════════════════════════

    val StatusRingGradient = Brush.sweepGradient(
        colors = listOf(
            ElectricBlue,
            SoftCyan,
            MintGreen,
            SoftCyan,
            ElectricBlue
        )
    )

    val StatusRingUnread = Brush.sweepGradient(
        colors = listOf(
            MintGreen,
            SoftCyan,
            MintGreen
        )
    )

    val StatusRingViewed = Brush.sweepGradient(
        colors = listOf(
            OfflineGray,
            TextSecondaryLight,
            OfflineGray
        )
    )

    val OnlineRing = Brush.sweepGradient(
        colors = listOf(
            OnlineGreen,
            OnlineGreenLight,
            OnlineGreen
        )
    )

    // ═══════════════════════════════════════════════════════════════════════
    // 🖼️ BACKGROUND GRADIENTS
    // ═══════════════════════════════════════════════════════════════════════

    val SplashGradient = Brush.verticalGradient(
        colors = listOf(IndigoDeep, ElectricBlueDark, ElectricBlue)
    )

    val OnboardingGradient = Brush.linearGradient(
        colors = listOf(ElectricBlue, SoftCyan, MintGreen.copy(alpha = 0.8f)),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1500f)
    )

    val BackgroundLightGradient = Brush.verticalGradient(
        colors = listOf(GradientBgLightStart, GradientBgLightEnd)
    )

    val BackgroundDarkGradient = Brush.verticalGradient(
        colors = listOf(GradientBgDarkStart, GradientBgDarkEnd)
    )

    val ChatBackgroundLight = Brush.verticalGradient(
        colors = listOf(
            BackgroundLight,
            SurfaceVariantLight.copy(alpha = 0.5f),
            BackgroundLight
        )
    )

    val ChatBackgroundDark = Brush.verticalGradient(
        colors = listOf(
            BackgroundDark,
            SurfaceVariantDark.copy(alpha = 0.5f),
            BackgroundDark
        )
    )

    // ═══════════════════════════════════════════════════════════════════════
    // 🔘 FAB & BUTTON GRADIENTS
    // ═══════════════════════════════════════════════════════════════════════

    val FABGradient = Brush.linearGradient(
        colors = listOf(ElectricBlue, ElectricBlueVibrant),
        start = Offset(0f, 0f),
        end = Offset(300f, 300f)
    )

    val FABGradientAlt = Brush.linearGradient(
        colors = listOf(ElectricBlue, SoftCyan),
        start = Offset(0f, 0f),
        end = Offset(300f, 300f)
    )

    val ButtonPrimaryGradient = Brush.horizontalGradient(
        colors = listOf(ElectricBlue, ElectricBlueLight)
    )

    val ButtonPrimaryGradientFull = Brush.horizontalGradient(
        colors = listOf(ElectricBlue, SoftCyan)
    )

    val ButtonSecondaryGradient = Brush.horizontalGradient(
        colors = listOf(SoftCyan, MintGreen)
    )

    val ButtonDisabledGradient = Brush.horizontalGradient(
        colors = listOf(DividerLight, DividerLight)
    )

    // ═══════════════════════════════════════════════════════════════════════
    // ✨ SHIMMER & GLOW EFFECTS
    // ═══════════════════════════════════════════════════════════════════════

    val ShimmerGradient = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            ShimmerLight,
            Color.Transparent
        )
    )

    val ShimmerBlueGradient = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            ShimmerBlue,
            Color.Transparent
        )
    )

    val GlowGradient = Brush.radialGradient(
        colors = listOf(
            GlowIndigo,
            GlowIndigo.copy(alpha = 0.3f),
            Color.Transparent
        )
    )

    val GlowCyanGradient = Brush.radialGradient(
        colors = listOf(
            GlowCyan,
            GlowCyan.copy(alpha = 0.3f),
            Color.Transparent
        )
    )

    // ═══════════════════════════════════════════════════════════════════════
    // 🔲 CARD & SURFACE GRADIENTS
    // ═══════════════════════════════════════════════════════════════════════

    val CardGradientLight = Brush.verticalGradient(
        colors = listOf(SurfaceLight, SurfaceVariantLight.copy(alpha = 0.3f))
    )

    val CardGradientDark = Brush.verticalGradient(
        colors = listOf(SurfaceDark, SurfaceVariantDark.copy(alpha = 0.3f))
    )

    // ═══════════════════════════════════════════════════════════════════════
    // 🔝 TOP BAR GRADIENT
    // ═══════════════════════════════════════════════════════════════════════

    val TopBarGradient = Brush.horizontalGradient(
        colors = listOf(ElectricBlue, RoyalBlue)
    )

    val TopBarGradientAlt = Brush.verticalGradient(
        colors = listOf(ElectricBlue, ElectricBlueDark)
    )
}

// ═══════════════════════════════════════════════════════════════════════════
// 📏 SPACING SYSTEM
// ═══════════════════════════════════════════════════════════════════════════

object ChatwaySpacing {
    val none: Dp = 0.dp
    val extraSmall: Dp = 4.dp
    val small: Dp = 8.dp
    val medium: Dp = 12.dp
    val large: Dp = 16.dp
    val extraLarge: Dp = 24.dp
    val huge: Dp = 32.dp
    val massive: Dp = 48.dp
    val gigantic: Dp = 64.dp
}

// ═══════════════════════════════════════════════════════════════════════════
// 🔲 CORNER RADIUS SYSTEM
// ═══════════════════════════════════════════════════════════════════════════

object ChatwayCorners {
    val none: Dp = 0.dp
    val extraSmall: Dp = 4.dp
    val small: Dp = 8.dp
    val medium: Dp = 12.dp
    val large: Dp = 16.dp
    val extraLarge: Dp = 20.dp
    val huge: Dp = 24.dp
    val pill: Dp = 50.dp // For pill-shaped buttons
    val circle: Dp = 100.dp
}

// ═══════════════════════════════════════════════════════════════════════════
// 🎭 ELEVATION SYSTEM
// ═══════════════════════════════════════════════════════════════════════════

object ChatwayElevation {
    val none: Dp = 0.dp
    val extraSmall: Dp = 1.dp
    val small: Dp = 2.dp
    val medium: Dp = 4.dp
    val large: Dp = 8.dp
    val extraLarge: Dp = 16.dp
    val massive: Dp = 24.dp
}

// ═══════════════════════════════════════════════════════════════════════════
// ⚡ ANIMATION SPECS
// ═══════════════════════════════════════════════════════════════════════════

object ChatwayAnimations {
    val instantAnimation = tween<Float>(
        durationMillis = 100,
        easing = LinearEasing
    )

    val fastAnimation = tween<Float>(
        durationMillis = 150,
        easing = FastOutSlowInEasing
    )

    val normalAnimation = tween<Float>(
        durationMillis = 300,
        easing = FastOutSlowInEasing
    )

    val slowAnimation = tween<Float>(
        durationMillis = 500,
        easing = FastOutSlowInEasing
    )

    val smoothAnimation = tween<Float>(
        durationMillis = 400,
        easing = EaseInOutCubic
    )

    val bounceAnimation = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    val gentleBounceAnimation = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val typingAnimation = infiniteRepeatable<Float>(
        animation = tween(800, easing = EaseInOutSine),
        repeatMode = RepeatMode.Reverse
    )

    val pulseAnimation = infiniteRepeatable<Float>(
        animation = tween(1200, easing = EaseInOutSine),
        repeatMode = RepeatMode.Reverse
    )

    val shimmerAnimation = infiniteRepeatable<Float>(
        animation = tween(1500, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
    )
}

// ═══════════════════════════════════════════════════════════════════════════
// 🎨 GLASSMORPHISM MODIFIERS
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun Modifier.glassmorphism(
    isDark: Boolean = isSystemInDarkTheme(),
    strength: GlassStrength = GlassStrength.NORMAL,
    shape: Shape = RoundedCornerShape(ChatwayCorners.large)
): Modifier {
    val glassColor = when (strength) {
        GlassStrength.SUBTLE -> if (isDark) GlassDarkSubtle else GlassLightSubtle
        GlassStrength.NORMAL -> if (isDark) GlassDark else GlassLight
        GlassStrength.STRONG -> if (isDark) GlassDarkStrong else GlassLightStrong
    }
    return this
        .clip(shape)
        .background(glassColor)
}

@Composable
fun Modifier.glassmorphismBlue(
    strength: GlassStrength = GlassStrength.NORMAL,
    shape: Shape = RoundedCornerShape(ChatwayCorners.large)
): Modifier {
    val blueGlass = when (strength) {
        GlassStrength.SUBTLE -> GlassBlue.copy(alpha = 0.15f)
        GlassStrength.NORMAL -> GlassBlue
        GlassStrength.STRONG -> GlassBlue.copy(alpha = 0.4f)
    }
    return this
        .clip(shape)
        .background(blueGlass)
}

enum class GlassStrength {
    SUBTLE, NORMAL, STRONG
}

// ═══════════════════════════════════════════════════════════════════════════
// 🌈 GRADIENT BACKGROUND MODIFIERS
// ═══════════════════════════════════════════════════════════════════════════

fun Modifier.gradientBackground(gradient: Brush): Modifier {
    return this.background(gradient)
}

fun Modifier.messageBubbleGradient(isSent: Boolean): Modifier {
    val gradient = if (isSent) {
        ChatwayGradients.MessageSentGradient
    } else {
        Brush.linearGradient(colors = listOf(Color.Transparent, Color.Transparent))
    }
    return this.background(gradient)
}

@Composable
fun Modifier.premiumBackground(
    isDark: Boolean = isSystemInDarkTheme()
): Modifier {
    return this.background(
        if (isDark) ChatwayGradients.BackgroundDarkGradient
        else ChatwayGradients.BackgroundLightGradient
    )
}

// ═══════════════════════════════════════════════════════════════════════════
// ✨ GLOW EFFECT MODIFIER
// ═══════════════════════════════════════════════════════════════════════════

fun Modifier.glowEffect(
    color: Color = GlowIndigo,
    radius: Dp = 8.dp
): Modifier {
    return this.drawBehind {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, Color.Transparent),
                radius = radius.toPx() * 2
            ),
            radius = size.minDimension / 2 + radius.toPx()
        )
    }
}

fun Modifier.blueGlow(intensity: Float = 0.6f): Modifier {
    return this.drawBehind {
        drawCircle(
            color = ElectricBlue.copy(alpha = intensity),
            radius = size.minDimension / 2 + 16f
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// ✨ SHIMMER EFFECT COMPOSABLE
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun ShimmerEffect(
    modifier: Modifier = Modifier,
    isDark: Boolean = isSystemInDarkTheme()
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = -200f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val shimmerColor = if (isDark) ShimmerDark else ShimmerLight
    val brush = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            shimmerColor,
            Color.Transparent
        ),
        start = Offset(translateAnim, translateAnim),
        end = Offset(translateAnim + 300f, translateAnim + 300f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(brush)
    )
}

// ═══════════════════════════════════════════════════════════════════════════
// 🔄 LOADING PLACEHOLDER MODIFIER
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun Modifier.shimmerPlaceholder(
    visible: Boolean = true,
    isDark: Boolean = isSystemInDarkTheme(),
    shape: Shape = RoundedCornerShape(ChatwayCorners.small)
): Modifier {
    if (!visible) return this

    val transition = rememberInfiniteTransition(label = "shimmer_placeholder")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val baseColor = if (isDark) SurfaceVariantDark else SurfaceVariantLight
    val shimmerColor = if (isDark) ShimmerDark else ShimmerLight

    return this
        .clip(shape)
        .background(baseColor)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    shimmerColor,
                    Color.Transparent
                ),
                start = Offset(translateAnim, 0f),
                end = Offset(translateAnim + 200f, 100f)
            )
        )
}

// ═══════════════════════════════════════════════════════════════════════════
// 🎨 BUTTON STYLE PRESETS
// ═══════════════════════════════════════════════════════════════════════════

object ChatwayButtonStyles {
    val primaryShape = RoundedCornerShape(ChatwayCorners.pill)
    val secondaryShape = RoundedCornerShape(ChatwayCorners.large)
    val smallShape = RoundedCornerShape(ChatwayCorners.medium)

    val primaryHeight: Dp = 56.dp
    val secondaryHeight: Dp = 48.dp
    val smallHeight: Dp = 40.dp
}

// ═══════════════════════════════════════════════════════════════════════════
// 📦 CARD STYLE PRESETS
// ═══════════════════════════════════════════════════════════════════════════

object ChatwayCardStyles {
    val defaultShape = RoundedCornerShape(ChatwayCorners.large)
    val elevatedShape = RoundedCornerShape(ChatwayCorners.extraLarge)
    val chatBubbleShape = RoundedCornerShape(ChatwayCorners.huge)

    val defaultPadding: Dp = ChatwaySpacing.large
    val compactPadding: Dp = ChatwaySpacing.medium
}
