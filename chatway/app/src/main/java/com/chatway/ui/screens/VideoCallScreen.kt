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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.chatway.data.model.CallData
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.CallViewModel
import org.webrtc.RendererCommon
import org.webrtc.SurfaceViewRenderer
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoCallScreen(
    callData: CallData,
    onEndCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleCamera: () -> Unit,
    onSwitchCamera: () -> Unit,
    onToggleVideo: () -> Unit,
    viewModel: CallViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    
    var showControls by remember { mutableStateOf(true) }
    var callDuration by remember { mutableStateOf(0L) }
    
    // Auto-hide controls after 5 seconds
    LaunchedEffect(showControls) {
        if (showControls) {
            kotlinx.coroutines.delay(5000)
            showControls = false
        }
    }
    
    // Call duration timer
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            callDuration++
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showControls = !showControls }
    ) {
        // Remote video view (main)
        if (uiState.isVideoEnabled) {
            AndroidView(
                factory = { ctx ->
                    SurfaceViewRenderer(ctx).apply {
                        setScalingType(org.webrtc.RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                        setEnableHardwareScaler(true)
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) { view ->
                // Bind remote video stream to view
                viewModel.bindRemoteVideoView(view)
            }
        } else {
            // Audio call background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                IndigoDeep,
                                DeepIndigo,
                                IndigoDark
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Remote user avatar
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .background(
                                brush = if (callData.remoteUserPhoto == null) {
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
                        if (callData.remoteUserPhoto != null) {
                            AsyncImage(
                                model = callData.remoteUserPhoto,
                                contentDescription = "Remote user photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = callData.remoteUserName.take(2).uppercase(),
                                color = Color.White,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = callData.remoteUserName,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        // Local video view (Picture-in-Picture)
        if (uiState.isVideoEnabled && uiState.isCameraEnabled) {
            AndroidView(
                factory = { ctx ->
                    SurfaceViewRenderer(ctx).apply {
                        setScalingType(org.webrtc.RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                        setEnableHardwareScaler(true)
                        setZOrderMediaOverlay(true)
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(120.dp, 160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
            ) { view ->
                // Bind local video stream to view
                viewModel.bindLocalVideoView(view)
            }
        }
        
        // Top bar with call info
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            TopCallBar(
                remoteUserName = callData.remoteUserName,
                callDuration = callDuration,
                isVideoCall = callData.isVideo,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.7f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(16.dp)
            )
        }
        
        // Bottom controls
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            BottomCallControls(
                isMuted = uiState.isMuted,
                isCameraEnabled = uiState.isCameraEnabled,
                isVideoEnabled = uiState.isVideoEnabled,
                isSpeakerEnabled = uiState.isSpeakerEnabled,
                onToggleMute = onToggleMute,
                onToggleCamera = onToggleCamera,
                onSwitchCamera = onSwitchCamera,
                onToggleVideo = onToggleVideo,
                onEndCall = onEndCall,
                onToggleSpeaker = { viewModel.toggleSpeaker() },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
                    .padding(24.dp)
            )
        }
    }
}

@Composable
private fun TopCallBar(
    remoteUserName: String,
    callDuration: Long,
    isVideoCall: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = remoteUserName,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isVideoCall) Icons.Default.Videocam else Icons.Default.Call,
                    contentDescription = "Call type",
                    tint = OnlineGreen,
                    modifier = Modifier.size(12.dp)
                )
                
                Spacer(modifier = Modifier.width(4.dp))
                
                Text(
                    text = formatCallDuration(callDuration),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Connection quality indicator
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height((8 + index * 4).dp)
                        .background(
                            color = OnlineGreen,
                            shape = RoundedCornerShape(1.dp)
                        )
                )
                if (index < 2) Spacer(modifier = Modifier.width(2.dp))
            }
        }
    }
}

@Composable
private fun BottomCallControls(
    isMuted: Boolean,
    isCameraEnabled: Boolean,
    isVideoEnabled: Boolean,
    isSpeakerEnabled: Boolean,
    onToggleMute: () -> Unit,
    onToggleCamera: () -> Unit,
    onSwitchCamera: () -> Unit,
    onToggleVideo: () -> Unit,
    onEndCall: () -> Unit,
    onToggleSpeaker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Primary controls row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mute button
            CallControlButton(
                icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                isEnabled = !isMuted,
                onClick = onToggleMute
            )
            
            // Video toggle button
            if (isVideoEnabled) {
                CallControlButton(
                    icon = if (isCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    isEnabled = isCameraEnabled,
                    onClick = onToggleCamera
                )
            }
            
            // End call button
            CallControlButton(
                icon = Icons.Default.CallEnd,
                isEnabled = false,
                backgroundColor = ErrorRed,
                size = 64.dp,
                onClick = onEndCall
            )
            
            // Speaker button
            CallControlButton(
                icon = if (isSpeakerEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                isEnabled = isSpeakerEnabled,
                onClick = onToggleSpeaker
            )
            
            // Switch camera button (only for video calls)
            if (isVideoEnabled) {
                CallControlButton(
                    icon = Icons.Default.Flip,
                    isEnabled = true,
                    onClick = onSwitchCamera
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Secondary controls row
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SecondaryControlButton(
                icon = Icons.Default.Chat,
                label = "Chat",
                onClick = { /* Open chat */ }
            )
            
            SecondaryControlButton(
                icon = Icons.Default.PersonAdd,
                label = "Add",
                onClick = { /* Add participant */ }
            )
            
            SecondaryControlButton(
                icon = Icons.Default.MoreVert,
                label = "More",
                onClick = { /* More options */ }
            )
        }
    }
}

@Composable
private fun CallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isEnabled: Boolean,
    onClick: () -> Unit,
    size: Dp = 56.dp,
    backgroundColor: Color? = null
) {
    val bgColor = backgroundColor ?: if (isEnabled) {
        Color.White.copy(alpha = 0.2f)
    } else {
        ErrorRed.copy(alpha = 0.8f)
    }
    
    Button(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = Color.White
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
private fun SecondaryControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp
        )
    }
}

private fun formatCallDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    
    return when {
        hours > 0 -> String.format("%02d:%02d:%02d", hours, minutes, secs)
        else -> String.format("%02d:%02d", minutes, secs)
    }
}