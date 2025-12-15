package com.chatway.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.ui.theme.WhatsAppGreen
import com.chatway.ui.theme.WhatsAppGreenLight
import kotlin.math.sin

@Composable
fun OnboardingPage1() {
    var startAnimation by remember { mutableStateOf(false) }
    
    val floatAnimation by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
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
        // Animated illustration
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(scaleAnimation),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                drawChatIllustration(floatAnimation, size.width, size.height)
            }
            
            // Chat bubbles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Person 1
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = WhatsAppGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ChatBubble(
                        text = "Hello!",
                        isFromMe = false,
                        animationDelay = floatAnimation * 1000
                    )
                }
                
                // Person 2
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = WhatsAppGreenLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ChatBubble(
                        text = "Hi there!",
                        isFromMe = true,
                        animationDelay = floatAnimation * 1000 + 500
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Title
        Text(
            text = "Instant Messaging",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Subtitle
        Text(
            text = "Connect instantly with your friends and family around the world",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun ChatBubble(
    text: String,
    isFromMe: Boolean,
    animationDelay: Float
) {
    val alpha by animateFloatAsState(
        targetValue = if (animationDelay > 0) 1f else 0f,
        animationSpec = tween(500)
    )
    
    Box(
        modifier = Modifier
            .alpha(alpha)
            .padding(4.dp),
        contentAlignment = if (isFromMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp, 8.dp),
            color = if (isFromMe) Color.White else MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp
        )
    }
}

private fun DrawScope.drawChatIllustration(
    animationProgress: Float,
    width: Float,
    height: Float
) {
    // Draw floating chat icons
    val centerX = width / 2f
    val centerY = height / 2f
    
    for (i in 0..5) {
        val angle = (animationProgress * 2 * Math.PI + i * Math.PI / 3).toFloat()
        val radius = 80f + sin(animationProgress * 4 * Math.PI + i).toFloat() * 20f
        val x = centerX + kotlin.math.cos(angle.toDouble()).toFloat() * radius
        val y = centerY + kotlin.math.sin(angle.toDouble()).toFloat() * radius
        
        drawCircle(
            color = WhatsAppGreenLight.copy(alpha = 0.3f),
            radius = 15f,
            center = androidx.compose.ui.geometry.Offset(x, y)
        )
    }
}