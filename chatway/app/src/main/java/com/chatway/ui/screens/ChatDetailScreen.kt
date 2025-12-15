@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chatway.domain.model.*
import com.chatway.ui.components.*
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.*
import com.chatway.utils.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    conversationId: String,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: (String) -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val networkState by viewModel.networkState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    
    LaunchedEffect(conversationId) {
        viewModel.loadConversation(conversationId)
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Network Status
        AnimatedVisibility(
            visible = !networkState.isConnected,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            NetworkStatusBar()
        }
        
        // Chat Header
        ChatHeader(
            conversation = uiState.currentConversation,
            onNavigateBack = onNavigateBack,
            onProfileClick = { uiState.currentConversation?.let { onNavigateToProfile(it.getOtherUserId("current_user_id")) } },
            onCallClick = { /* Voice call */ },
            onVideoCallClick = { /* Video call */ }
        )
        
        // Messages List
        Box(modifier = Modifier.weight(1f)) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DeepIndigo)
                }
            } else {
                MessagesList(
                    messages = uiState.messages,
                    onMessageLongPress = { /* Show context menu */ }
                )
            }
            
            // Typing Indicator
            if (uiState.isOtherUserTyping) {
                TypingIndicator(
                    userName = uiState.currentConversation?.getOtherUserName("current_user_id") ?: ""
                )
            }
        }
        
        // Message Input
        MessageInputBar(
            message = uiState.currentMessage,
            onMessageChange = viewModel::updateCurrentMessage,
            onSendMessage = viewModel::sendMessage,
            onAttachClick = { /* Show attachment options */ },
            onCameraClick = { /* Open camera */ },
            onVoiceRecordStart = { /* Start voice recording */ },
            onVoiceRecordEnd = { /* End voice recording */ }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatHeader(
    conversation: Conversation?,
    onNavigateBack: () -> Unit,
    onProfileClick: () -> Unit,
    onCallClick: () -> Unit,
    onVideoCallClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    
    TopAppBar(
        navigationIcon = {
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNavigateBack() 
                }
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { 
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onProfileClick() 
                }
            ) {
                AsyncImage(
                    model = conversation?.getOtherUserPhotoUrl("current_user_id"),
                    contentDescription = conversation?.getOtherUserName("current_user_id"),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = conversation?.getOtherUserName("current_user_id") ?: "",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1
                    )
                    
                    Text(
                        text = "online", // Placeholder - implement online status
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onVideoCallClick() 
                }
            ) {
                Icon(
                    Icons.Default.Videocam,
                    contentDescription = "Video Call",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCallClick() 
                }
            ) {
                Icon(
                    Icons.Default.Call,
                    contentDescription = "Voice Call",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    /* More options */ 
                }
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "More",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun MessagesList(
    messages: List<Message>,
    onMessageLongPress: (Message) -> Unit
) {
    val listState = rememberLazyListState()
    
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }
    
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        reverseLayout = false
    ) {
        items(messages) { message ->
            MessageBubble(
                message = message,
                onLongPress = { onMessageLongPress(message) }
            )
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

@Composable
fun MessageBubble(
    message: Message,
    onLongPress: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isFromMe = message.senderId == "current_user_id" // Replace with actual current user ID
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .combinedClickable(
                    onClick = { },
                    onLongClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress() 
                    }
                )
                .then(
                    if (isFromMe) {
                        Modifier.gradientBackground(ChatwayGradients.MessageSentGradient)
                    } else {
                        Modifier
                    }
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (isFromMe) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = if (isFromMe) ChatShapes.MessageBubbleSent else ChatShapes.MessageBubbleReceived
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Message content
                if (message.imageUrl != null) {
                    AsyncImage(
                        model = message.imageUrl,
                        contentDescription = "Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    
                    if (message.text.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                
                if (message.text.isNotEmpty()) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isFromMe) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Message info (time and status)
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formatTime(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFromMe) Color.White.copy(alpha = 0.7f) 
                               else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    
                    if (isFromMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            when (message.status) {
                                MessageStatus.SENT -> Icons.Default.Done
                                MessageStatus.DELIVERED -> Icons.Default.DoneAll
                                MessageStatus.READ -> Icons.Default.DoneAll
                                MessageStatus.SENDING -> Icons.Default.Schedule
                                MessageStatus.FAILED -> Icons.Default.Error
                                MessageStatus.PENDING -> Icons.Default.Schedule
                            },
                            contentDescription = "Message Status",
                            modifier = Modifier.size(16.dp),
                            tint = when (message.status) {
                                MessageStatus.READ -> Color(0xFF4FC3F7)
                                MessageStatus.FAILED -> Color.Red
                                MessageStatus.PENDING -> Color.White.copy(alpha = 0.7f)
                                else -> Color.White.copy(alpha = 0.7f)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TypingIndicator(userName: String) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .widthIn(max = 200.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$userName is typing",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
            
            // Animated dots
            Row {
                repeat(3) { index ->
                    val alpha by animateFloatAsState(
                        targetValue = if ((System.currentTimeMillis() / 500) % 3 == index.toLong()) 1f else 0.3f,
                        animationSpec = tween(500),
                        label = "typing_dot_$index"
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                                CircleShape
                            )
                    )
                    
                    if (index < 2) {
                        Spacer(modifier = Modifier.width(2.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageInputBar(
    message: String,
    onMessageChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onAttachClick: () -> Unit,
    onCameraClick: () -> Unit,
    onVoiceRecordStart: () -> Unit,
    onVoiceRecordEnd: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var isRecording by remember { mutableStateOf(false) }
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Attachment button
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAttachClick() 
                }
            ) {
                Icon(
                    Icons.Default.AttachFile,
                    contentDescription = "Attach",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Message input field
            OutlinedTextField(
                value = message,
                onValueChange = onMessageChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message") },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepIndigo,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                trailingIcon = {
                    IconButton(
                        onClick = { 
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCameraClick() 
                        }
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "Camera",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Send/Voice button with gradient
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (message.isNotEmpty()) {
                        onSendMessage()
                    } else {
                        if (isRecording) {
                            onVoiceRecordEnd()
                            isRecording = false
                        } else {
                            onVoiceRecordStart()
                            isRecording = true
                        }
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .gradientBackground(ChatwayGradients.FABGradient),
                containerColor = Color.Transparent,
                contentColor = Color.White,
                shape = ChatShapes.SendButton
            ) {
                Icon(
                    if (message.isNotEmpty()) Icons.Default.Send else Icons.Default.Mic,
                    contentDescription = if (message.isNotEmpty()) "Send" else "Voice Message"
                )
            }
        }
    }
}