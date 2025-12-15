package com.chatway.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun SplashScreen(
    onNavigateToNext: () -> Unit = {}
) {
    var startAnimation by remember { mutableStateOf(false) }

    // Scale animation for logo entrance
    val scaleAnimation by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.3f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "scale"
    )

    // Alpha animation for fade in
    val alphaAnimation by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "alpha"
    )

    // Continuous wave animation
    val infiniteTransition = rememberInfiniteTransition(label = "waves")
    val waveAnimation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    // Pulse animation for logo glow
    val pulseAnimation by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Gradient background animation
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2500)
        onNavigateToNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        IndigoDeep,
                        ElectricBlueDark,
                        ElectricBlue.copy(alpha = 0.8f)
                    ),
                    start = Offset(0f, gradientOffset * 500f),
                    end = Offset(1000f, gradientOffset * 500f + 1500f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Background decorative circles
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (-150).dp, y = (-200).dp)
                .blur(80.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricBlue.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 150.dp)
                .blur(60.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SoftCyan.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Animated wave background
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            drawWave(waveAnimation, size.width, size.height)
            drawSecondWave(waveAnimation, size.width, size.height)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Premium logo with animated glow
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(scaleAnimation)
                    .alpha(alphaAnimation),
                contentAlignment = Alignment.Center
            ) {
                // Outer glow ring (pulsing)
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .scale(pulseAnimation)
                        .blur(30.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SoftCyan.copy(alpha = 0.6f),
                                    ElectricBlue.copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Main logo circle with gradient
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    SoftCyan,
                                    ElectricBlue,
                                    MintGreen
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "C",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App name with gradient effect
            Text(
                text = "ChatWay",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.alpha(alphaAnimation)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Connect • Chat • Share",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = SoftCyan.copy(alpha = 0.9f),
                modifier = Modifier.alpha(alphaAnimation)
            )
        }

        // Footer text
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
                .alpha(alphaAnimation),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "from",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ChatWay Team",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

private fun DrawScope.drawWave(
    animationProgress: Float,
    width: Float,
    height: Float
) {
    val waveHeight = 80f
    val waveLength = width / 2.5f
    val path = Path()

    path.moveTo(0f, height * 0.75f)

    for (x in 0..width.toInt()) {
        val y =
            height * 0.75f + sin((x / waveLength + animationProgress * 4) * Math.PI).toFloat() * waveHeight
        path.lineTo(x.toFloat(), y)
    }

    path.lineTo(width, height)
    path.lineTo(0f, height)
    path.close()

    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                SoftCyan.copy(alpha = 0.25f),
                ElectricBlueLight.copy(alpha = 0.1f),
                Color.Transparent
            )
        )
    )
}

private fun DrawScope.drawSecondWave(
    animationProgress: Float,
    width: Float,
    height: Float
) {
    val waveHeight = 60f
    val waveLength = width / 3f
    val path = Path()

    path.moveTo(0f, height * 0.8f)

    for (x in 0..width.toInt()) {
        val y =
            height * 0.8f + sin((x / waveLength + (animationProgress + 0.5f) * 3) * Math.PI).toFloat() * waveHeight
        path.lineTo(x.toFloat(), y)
    }

    path.lineTo(width, height)
    path.lineTo(0f, height)
    path.close()

    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                MintGreen.copy(alpha = 0.15f),
                SoftCyan.copy(alpha = 0.08f),
                Color.Transparent
            )
        )
    )
}
