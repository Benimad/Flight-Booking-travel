@file:OptIn(ExperimentalMaterial3Api::class)

package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.chatway.data.model.CallData
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.CallViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomingCallScreen(
    callData: CallData,
    onAcceptCall: () -> Unit,
    onRejectCall: () -> Unit,
    onToggleMute: () -> Unit,
    viewModel: CallViewModel = viewModel()
) {
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(false) }
    
    // Pulsing animation for the avatar
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    
    // Ripple animation for call button
    val rippleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_scale"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.9f),
                        IndigoDeep.copy(alpha = 0.8f),
                        DeepIndigo.copy(alpha = 0.7f)
                    )
                )
            )
    ) {
        // Background blur effect (if avatar image is available)
        if (callData.callerPhoto != null) {
            AsyncImage(
                model = callData.callerPhoto,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(radius = 20.dp),
                contentScale = ContentScale.Crop,
                alpha = 0.3f
            )
        }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))
            
            // Call type indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = if (callData.isVideo) Icons.Default.Videocam else Icons.Default.Call,
                    contentDescription = "Call type",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Incoming ${if (callData.isVideo) "video" else "audio"} call",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Caller avatar with pulsing animation
            Box(
                contentAlignment = Alignment.Center
            ) {
                // Pulsing background rings
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .size((150 + index * 20).dp)
                            .scale(pulseScale + index * 0.1f)
                            .background(
                                color = Color.White.copy(alpha = 0.1f - index * 0.03f),
                                shape = CircleShape
                            )
                    )
                }
                
                // Main avatar
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(
                            brush = if (callData.callerPhoto == null) {
                                Brush.linearGradient(
                                    colors = listOf(IndigoLight, SoftCyan)
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent)
                                )
                            },
                            shape = CircleShape
                        )
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (callData.callerPhoto != null) {
                        AsyncImage(
                            model = callData.callerPhoto,
                            contentDescription = "Caller photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = callData.callerName.take(2).uppercase(),
                            color = Color.White,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Caller name
            Text(
                text = callData.callerName,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Caller phone/status
            Text(
                text = callData.callerPhone ?: "ChatWay",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Call action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mute button (only for video calls)
                if (callData.isVideo) {
                    CallActionButton(
                        icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        iconTint = if (isMuted) ErrorRed else Color.White,
                        backgroundColor = Color.White.copy(alpha = 0.2f),
                        onClick = {
                            isMuted = !isMuted
                            onToggleMute()
                        }
                    )
                }
                
                // Reject call button
                CallActionButton(
                    icon = Icons.Default.CallEnd,
                    iconTint = Color.White,
                    backgroundColor = ErrorRed,
                    size = 70.dp,
                    onClick = onRejectCall
                )
                
                // Accept call button with ripple animation
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    // Ripple effect
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .scale(rippleScale)
                            .background(
                                color = OnlineGreen.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    )
                    
                    CallActionButton(
                        icon = if (callData.isVideo) Icons.Default.Videocam else Icons.Default.Call,
                        iconTint = Color.White,
                        backgroundColor = OnlineGreen,
                        size = 70.dp,
                        onClick = onAcceptCall
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Quick response options
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickResponseButton(
                    icon = Icons.Default.Message,
                    text = "Message",
                    onClick = { /* Send quick message */ }
                )
                
                QuickResponseButton(
                    icon = Icons.Default.Schedule,
                    text = "Remind me",
                    onClick = { /* Set reminder */ }
                )
            }
        }
    }
}

@Composable
private fun CallActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    backgroundColor: Color,
    onClick: () -> Unit,
    size: Dp = 56.dp
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = iconTint
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(size * 0.4f)
        )
    }
}

@Composable
private fun QuickResponseButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp
        )
    }
}