package com.chatway.ui.composable

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.chatway.domain.model.MessageType
import com.chatway.ui.theme.WhatsAppGreen

/**
 * Enhanced message input bar with camera, gallery, and emoji support
 */
@Composable
fun EnhancedMessageInputBar(
    onSendMessage: (String, MessageType, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var messageText by remember { mutableStateOf("") }
    var showAttachMenu by remember { mutableStateOf(false) }
    
    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            onSendMessage(messageText.ifEmpty { "" }, MessageType.IMAGE, it.toString())
            messageText = ""
        }
    }
    
    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            // Handle camera result
            // You'll need to create a temp file URI first
        }
    }
    
    // Video picker
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            onSendMessage(messageText.ifEmpty { "" }, MessageType.VIDEO, it.toString())
            messageText = ""
        }
    }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        tonalElevation = 3.dp
    ) {
        Column {
            // Attach menu
            AnimatedVisibility(
                visible = showAttachMenu,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                AttachmentMenu(
                    onGalleryClick = { imagePickerLauncher.launch("image/*") },
                    onCameraClick = { /* Launch camera */ },
                    onVideoClick = { videoPickerLauncher.launch("video/*") },
                    onDocumentClick = { /* Launch document picker */ },
                    onLocationClick = { /* Share location */ },
                    onContactClick = { /* Share contact */ }
                )
            }
            
            // Input row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Emoji button
                IconButton(
                    onClick = { /* Show emoji picker */ },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.EmojiEmotions,
                        contentDescription = "Emoji",
                        tint = Color.Gray
                    )
                }
                
                // Text field
                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    placeholder = { Text("Message", color = Color.Gray) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF0F0F0),
                        unfocusedContainerColor = Color(0xFFF0F0F0),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4
                )
                
                // Attach or Send button
                AnimatedContent(
                    targetState = messageText.isNotBlank(),
                    transitionSpec = {
                        fadeIn() + scaleIn() togetherWith fadeOut() + scaleOut()
                    },
                    label = "button_animation"
                ) { hasText ->
                    if (hasText) {
                        // Send button
                        FloatingActionButton(
                            onClick = {
                                if (messageText.isNotBlank()) {
                                    onSendMessage(messageText, MessageType.TEXT, "")
                                    messageText = ""
                                }
                            },
                            modifier = Modifier.size(48.dp),
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send"
                            )
                        }
                    } else {
                        // Attach button
                        IconButton(
                            onClick = { showAttachMenu = !showAttachMenu },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                if (showAttachMenu) Icons.Default.Close else Icons.Default.AttachFile,
                                contentDescription = "Attach",
                                tint = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Attachment menu with various options
 */
@Composable
fun AttachmentMenu(
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onVideoClick: () -> Unit,
    onDocumentClick: () -> Unit,
    onLocationClick: () -> Unit,
    onContactClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AttachmentOption(
                    icon = Icons.Default.Image,
                    label = "Gallery",
                    color = Color(0xFF9C27B0),
                    onClick = onGalleryClick
                )
                AttachmentOption(
                    icon = Icons.Default.Camera,
                    label = "Camera",
                    color = Color(0xFFE91E63),
                    onClick = onCameraClick
                )
                AttachmentOption(
                    icon = Icons.Default.Videocam,
                    label = "Video",
                    color = Color(0xFFF44336),
                    onClick = onVideoClick
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AttachmentOption(
                    icon = Icons.Default.Description,
                    label = "Document",
                    color = Color(0xFF3F51B5),
                    onClick = onDocumentClick
                )
                AttachmentOption(
                    icon = Icons.Default.LocationOn,
                    label = "Location",
                    color = Color(0xFF4CAF50),
                    onClick = onLocationClick
                )
                AttachmentOption(
                    icon = Icons.Default.Person,
                    label = "Contact",
                    color = Color(0xFF2196F3),
                    onClick = onContactClick
                )
            }
        }
    }
}

/**
 * Single attachment option button
 */
@Composable
fun AttachmentOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.size(56.dp),
            containerColor = color,
            contentColor = Color.White
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}

/**
 * Voice recording button with animation
 */
@Composable
fun VoiceRecordButton(
    isRecording: Boolean,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "recording")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    IconButton(
        onClick = {
            if (isRecording) onStopRecording() else onStartRecording()
        },
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isRecording) Color.Red else WhatsAppGreen)
    ) {
        Icon(
            Icons.Default.Mic,
            contentDescription = if (isRecording) "Stop recording" else "Start recording",
            tint = Color.White,
            modifier = if (isRecording) Modifier.size((24 * scale).dp) else Modifier.size(24.dp)
        )
    }
}

/**
 * Recording timer display
 */
@Composable
fun RecordingTimer(
    durationSeconds: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFEBEE))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.Red)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = formatRecordingTime(durationSeconds),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Red
        )
    }
}

private fun formatRecordingTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}
