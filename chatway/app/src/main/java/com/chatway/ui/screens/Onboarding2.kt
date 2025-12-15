package com.chatway.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.ui.theme.WhatsAppGreen
import com.chatway.ui.theme.WhatsAppGreenLight
import com.chatway.ui.theme.WhatsAppTeal

@Composable
fun OnboardingPage2() {
    var startAnimation by remember { mutableStateOf(false) }
    
    val rotationAnimation by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    
    val pulseAnimation by rememberInfiniteTransition().animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    val scaleAnimation by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.8f,
        animationSpec = tween(800, easing = FastOutSlowInEasing)
    )
    
    LaunchedEffect(Unit) {
        startAnimation = true
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Security illustration
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(scaleAnimation),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                drawSecurityIllustration(rotationAnimation, size.width, size.height)
            }
            
            // Main shield icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(pulseAnimation),
                contentAlignment = Alignment.Center
            ) {
                // Glow effect
                Canvas(
                    modifier = Modifier.size(140.dp)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                WhatsAppGreen.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Security",
                    modifier = Modifier.size(80.dp),
                    tint = WhatsAppGreen
                )
                
                // Lock icon overlay
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock",
                    modifier = Modifier
                        .size(30.dp)
                        .offset(y = 10.dp),
                    tint = Color.White
                )
            }
            
            // Floating security icons
            SecurityIcon(
                icon = Icons.Default.Security,
                modifier = Modifier
                    .offset(x = (-80).dp, y = (-60).dp)
                    .rotate(rotationAnimation / 4)
                    .alpha(0.7f)
            )
            
            SecurityIcon(
                icon = Icons.Default.Lock,
                modifier = Modifier
                    .offset(x = 90.dp, y = (-40).dp)
                    .rotate(-rotationAnimation / 3)
                    .alpha(0.6f)
            )
            
            SecurityIcon(
                icon = Icons.Default.Shield,
                modifier = Modifier
                    .offset(x = (-70).dp, y = 80.dp)
                    .rotate(rotationAnimation / 5)
                    .alpha(0.5f)
            )
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Title
        Text(
            text = "Secure & Private",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Subtitle
        Text(
            text = "Your messages are protected with end-to-end encryption. Only you and the recipient can read them.",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun SecurityIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = WhatsAppTeal.copy(alpha = 0.8f)
    )
}

private fun DrawScope.drawSecurityIllustration(
    rotationProgress: Float,
    width: Float,
    height: Float
) {
    val centerX = width / 2f
    val centerY = height / 2f
    
    // Draw rotating security rings
    for (i in 1..3) {
        val radius = 60f + i * 30f
        val strokeWidth = 3f
        val alpha = 0.3f - i * 0.1f
        
        drawCircle(
            color = WhatsAppGreenLight.copy(alpha = alpha),
            radius = radius,
            center = androidx.compose.ui.geometry.Offset(centerX, centerY),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
        )
    }
    
    // Draw animated dots around the shield
    for (i in 0..7) {
        val angle = (rotationProgress * Math.PI / 180 + i * Math.PI / 4).toFloat()
        val radius = 100f
        val x = centerX + kotlin.math.cos(angle.toDouble()).toFloat() * radius
        val y = centerY + kotlin.math.sin(angle.toDouble()).toFloat() * radius
        
        drawCircle(
            color = WhatsAppTeal.copy(alpha = 0.6f),
            radius = 4f,
            center = androidx.compose.ui.geometry.Offset(x, y)
        )
    }
}