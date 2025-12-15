package com.chatway.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import kotlin.math.sin

@Composable
fun OnboardingPage3() {
    var startAnimation by remember { mutableStateOf(false) }
    
    val floatAnimation by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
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
        // Media sharing illustration
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(scaleAnimation),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                drawMediaIllustration(floatAnimation, size.width, size.height)
            }
            
            // Central sharing icon
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    modifier = Modifier.size(60.dp),
                    tint = WhatsAppGreen
                )
            }
            
            // Floating media icons
            MediaIcon(
                icon = Icons.Default.Photo,
                modifier = Modifier
                    .offset(
                        x = (sin(floatAnimation * 2 * Math.PI) * 80).dp,
                        y = (-100).dp
                    )
                    .scale(1f + sin(floatAnimation * 3 * Math.PI).toFloat() * 0.2f)
            )
            
            MediaIcon(
                icon = Icons.Default.Videocam,
                modifier = Modifier
                    .offset(
                        x = 90.dp,
                        y = (sin(floatAnimation * 2 * Math.PI + Math.PI / 2) * 60).dp
                    )
                    .scale(1f + sin(floatAnimation * 3 * Math.PI + Math.PI / 3).toFloat() * 0.2f)
            )
            
            MediaIcon(
                icon = Icons.Default.Mic,
                modifier = Modifier
                    .offset(
                        x = (sin(floatAnimation * 2 * Math.PI + Math.PI) * 80).dp,
                        y = 100.dp
                    )
                    .scale(1f + sin(floatAnimation * 3 * Math.PI + 2 * Math.PI / 3).toFloat() * 0.2f)
            )
            
            MediaIcon(
                icon = Icons.Default.Description,
                modifier = Modifier
                    .offset(
                        x = (-90).dp,
                        y = (sin(floatAnimation * 2 * Math.PI + 3 * Math.PI / 2) * 60).dp
                    )
                    .scale(1f + sin(floatAnimation * 3 * Math.PI + Math.PI).toFloat() * 0.2f)
            )
            
            MediaIcon(
                icon = Icons.Default.AttachFile,
                modifier = Modifier
                    .offset(
                        x = (sin(floatAnimation * 2 * Math.PI + Math.PI / 4) * 110).dp,
                        y = (sin(floatAnimation * 2 * Math.PI + Math.PI / 4) * 110).dp
                    )
                    .rotate(floatAnimation * 360f)
            )
            
            MediaIcon(
                icon = Icons.Default.LocationOn,
                modifier = Modifier
                    .offset(
                        x = (sin(floatAnimation * 2 * Math.PI + 5 * Math.PI / 4) * 110).dp,
                        y = (sin(floatAnimation * 2 * Math.PI + 5 * Math.PI / 4) * 110).dp
                    )
                    .alpha(0.7f + sin(floatAnimation * 4 * Math.PI).toFloat() * 0.3f)
            )
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Title
        Text(
            text = "Share Anything",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Subtitle
        Text(
            text = "Share photos, videos, documents, voice messages and your location in one place",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun MediaIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Glow effect
        Canvas(
            modifier = Modifier.size(50.dp)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WhatsAppTeal.copy(alpha = 0.3f),
                        Color.Transparent
                    )
                )
            )
        }
        
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = WhatsAppGreenLight
        )
    }
}

private fun DrawScope.drawMediaIllustration(
    animationProgress: Float,
    width: Float,
    height: Float
) {
    val centerX = width / 2f
    val centerY = height / 2f
    
    // Draw animated connection lines
    for (i in 0..5) {
        val angle1 = (animationProgress * 2 * Math.PI + i * Math.PI / 3).toFloat()
        val angle2 = (animationProgress * 2 * Math.PI + (i + 1) * Math.PI / 3).toFloat()
        
        val radius = 120f
        val x1 = centerX + kotlin.math.cos(angle1.toDouble()).toFloat() * radius
        val y1 = centerY + kotlin.math.sin(angle1.toDouble()).toFloat() * radius
        val x2 = centerX + kotlin.math.cos(angle2.toDouble()).toFloat() * radius
        val y2 = centerY + kotlin.math.sin(angle2.toDouble()).toFloat() * radius
        
        drawLine(
            color = WhatsAppTeal.copy(alpha = 0.3f),
            start = androidx.compose.ui.geometry.Offset(x1, y1),
            end = androidx.compose.ui.geometry.Offset(x2, y2),
            strokeWidth = 2f
        )
    }
    
    // Draw pulsing circles
    for (i in 1..3) {
        val radius = 40f + i * 20f + sin(animationProgress * 4 * Math.PI + i).toFloat() * 10f
        drawCircle(
            color = WhatsAppGreen.copy(alpha = 0.1f),
            radius = radius,
            center = androidx.compose.ui.geometry.Offset(centerX, centerY),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
        )
    }
}