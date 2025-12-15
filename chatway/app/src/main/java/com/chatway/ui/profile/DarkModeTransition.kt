package com.chatway.ui.profile

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun DarkModeTransition(
    isDarkMode: Boolean,
    content: @Composable () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            Color(0xFF121212) // Dark background
        } else {
            Color.White // Light background
        },
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "background_color"
    )

    val surfaceColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            Color(0xFF1E1E1E) // Dark surface
        } else {
            Color.White // Light surface
        },
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "surface_color"
    )

    val textColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            Color.White // Dark mode text
        } else {
            Color.Black // Light mode text
        },
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "text_color"
    )

    // Provide animated colors through CompositionLocal or theme
    CompositionLocalProvider(
        LocalAnimatedColors provides AnimatedColors(
            background = backgroundColor,
            surface = surfaceColor,
            onSurface = textColor
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
        ) {
            content()
        }
    }
}

data class AnimatedColors(
    val background: Color,
    val surface: Color,
    val onSurface: Color
)

val LocalAnimatedColors = compositionLocalOf {
    AnimatedColors(
        background = Color.White,
        surface = Color.White,
        onSurface = Color.Black
    )
}

@Composable
fun ThemePreview(
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isDarkMode) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "preview_scale"
    )

    Card(
        modifier = modifier
            .size(width = 120.dp, height = 80.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Simulated top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .background(
                        if (isDarkMode) Color(0xFF2D2D2D) else Color(0xFFF5F5F5),
                        androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
                    )
            )

            // Simulated content
            repeat(2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            if (isDarkMode) Color(0xFF404040) else Color(0xFFE0E0E0),
                            androidx.compose.foundation.shape.RoundedCornerShape(1.dp)
                        )
                )
            }
        }
    }
}