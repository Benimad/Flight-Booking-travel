package com.chatway.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chatway.ui.theme.*

// ═══════════════════════════════════════════════════════════════════════════
// 💬 MODERN MESSAGE BUBBLE
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun ModernMessageBubble(
    message: String,
    isSent: Boolean,
    timestamp: String,
    modifier: Modifier = Modifier,
    onLongPress: () -> Unit = {}
) {
    val bubbleShape = if (isSent) ChatShapes.MessageBubbleSent else ChatShapes.MessageBubbleReceived
    val bubbleColor = if (isSent) {
        Brush.linearGradient(listOf(GradientIndigoStart, GradientIndigoEnd))
    } else {
        Brush.linearGradient(listOf(MessageReceivedLight, MessageReceivedLight))
    }
    
    Box(
        modifier = modifier
            .clip(bubbleShape)
            .background(bubbleColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSent) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = timestamp,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSent) Color.White.copy(alpha = 0.7f) 
                       else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// 👤 MODERN AVATAR WITH ONLINE INDICATOR
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun ModernAvatar(
    imageUrl: String? = null,
    name: String,
    isOnline: Boolean = false,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size)) {
        // Avatar
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = DeepIndigo
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = name.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // Online indicator
        if (isOnline) {
            Surface(
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.BottomEnd)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                shape = CircleShape,
                color = OnlineGreen
            ) {}
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// 🔔 MODERN UNREAD BADGE
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun ModernUnreadBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    if (count > 0) {
        Surface(
            modifier = modifier.size(24.dp),
            shape = CircleShape,
            color = UnreadBadge
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (count > 99) "99+" else count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// 🎯 MODERN FAB
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun ModernFAB(
    icon: ImageVector = Icons.Default.Add,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fab_scale"
    )
    
    FloatingActionButton(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = modifier.scale(scale),
        shape = ChatShapes.FAB,
        containerColor = DeepIndigo,
        contentColor = Color.White
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Action",
            modifier = Modifier.size(24.dp)
        )
    }
    
    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// 🔍 MODERN SEARCH BAR
// ═══════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search...",
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ChatwaySpacing.large),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        shape = ChatShapes.SearchBar,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}

// ═══════════════════════════════════════════════════════════════════════════
// 📊 MODERN STATUS RING
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun ModernStatusRing(
    imageUrl: String? = null,
    name: String,
    hasUnseenStatus: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clickable(onClick = onClick)
    ) {
        // Gradient ring for unseen status
        if (hasUnseenStatus) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = ChatwayGradients.StatusRingGradient,
                        shape = CircleShape
                    )
            )
        }
        
        // Avatar
        ModernAvatar(
            imageUrl = imageUrl,
            name = name,
            size = 64.dp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// 🎨 MODERN CHAT CARD
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun ModernChatCard(
    name: String,
    lastMessage: String,
    timestamp: String,
    unreadCount: Int = 0,
    isOnline: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = ChatShapes.ChatCard
    ) {
        Row(
            modifier = Modifier
                .padding(ChatwaySpacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            ModernAvatar(
                name = name,
                isOnline = isOnline,
                size = 56.dp
            )
            
            Spacer(modifier = Modifier.width(ChatwaySpacing.medium))
            
            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lastMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            
            Spacer(modifier = Modifier.width(ChatwaySpacing.small))
            
            // Timestamp and badge
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unreadCount > 0) UnreadBadge 
                           else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (unreadCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    ModernUnreadBadge(count = unreadCount)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// ⌨️ MODERN MESSAGE INPUT BAR
// ═══════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernMessageInputBar(
    message: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = ChatwayElevation.small
    ) {
        Row(
            modifier = Modifier
                .padding(ChatwaySpacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Input field
            TextField(
                value = message,
                onValueChange = onMessageChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Type a message...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                shape = ChatShapes.MessageInput,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 4
            )
            
            Spacer(modifier = Modifier.width(ChatwaySpacing.small))
            
            // Send button
            FloatingActionButton(
                onClick = onSendClick,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                containerColor = DeepIndigo,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// ⚡ TYPING INDICATOR
// ═══════════════════════════════════════════════════════════════════════════

@Composable
fun TypingIndicator(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(ChatShapes.MessageBubbleReceived)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(3) { index ->
            val infiniteTransition = rememberInfiniteTransition(label = "typing")
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = index * 200),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )
            
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .scale(scale)
                    .background(TypingIndicator, CircleShape)
            )
        }
    }
}
