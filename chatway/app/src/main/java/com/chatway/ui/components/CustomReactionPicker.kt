package com.chatway.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.data.model.ReactionType
import com.chatway.data.model.ReactionItem
import com.chatway.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomReactionPicker(
    onReactionSelected: (ReactionItem) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(ReactionType.EMOJI) }
    val haptic = LocalHapticFeedback.current
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .background(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        RoundedCornerShape(2.dp)
                    )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Text(
                "Réactions personnalisées",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tabs pour types de réactions
            ReactionTypeTabs(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Contenu selon le tab sélectionné
            when (selectedTab) {
                ReactionType.EMOJI -> {
                    EmojiReactionGrid(
                        onReactionSelected = { reaction ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReactionSelected(reaction)
                        }
                    )
                }
                
                ReactionType.ANIMATED_EMOJI -> {
                    AnimatedEmojiGrid(
                        onReactionSelected = { reaction ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReactionSelected(reaction)
                        }
                    )
                }
                
                ReactionType.STICKER -> {
                    StickerReactionGrid(
                        onReactionSelected = { reaction ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReactionSelected(reaction)
                        }
                    )
                }
                
                ReactionType.VOICE_REACTION -> {
                    VoiceReactionList(
                        onReactionSelected = { reaction ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReactionSelected(reaction)
                        }
                    )
                }
                
                ReactionType.HAPTIC_REACTION -> {
                    HapticReactionList(
                        onReactionSelected = { reaction ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReactionSelected(reaction)
                        }
                    )
                }
                
                else -> {
                    // Autres types
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReactionTypeTabs(
    selectedTab: ReactionType,
    onTabSelected: (ReactionType) -> Unit
) {
    val tabs = listOf(
        ReactionType.EMOJI to "😀",
        ReactionType.ANIMATED_EMOJI to "✨",
        ReactionType.STICKER to "🎭",
        ReactionType.VOICE_REACTION to "🎤",
        ReactionType.HAPTIC_REACTION to "📳"
    )
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(tabs) { (type, icon) ->
            ReactionTab(
                icon = icon,
                isSelected = selectedTab == type,
                onClick = { onTabSelected(type) }
            )
        }
    }
}

@Composable
private fun ReactionTab(
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )
    
    Box(
        modifier = Modifier
            .size(48.dp)
            .scale(scale)
            .background(
                if (isSelected) WhatsAppGreen.copy(alpha = 0.2f) else Color.Transparent,
                CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            icon,
            fontSize = 24.sp
        )
    }
}

@Composable
private fun EmojiReactionGrid(
    onReactionSelected: (ReactionItem) -> Unit
) {
    val emojis = listOf(
        "😀", "😂", "🥰", "😍", "🤔", "😮", "😢", "😡",
        "👍", "👎", "❤️", "🔥", "💯", "🎉", "👏", "🙏",
        "😎", "🤩", "😴", "🤯", "🥳", "😇", "🤗", "🤭"
    )
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(8),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(200.dp)
    ) {
        items(emojis) { emoji ->
            EmojiReactionItem(
                emoji = emoji,
                onClick = {
                    onReactionSelected(
                        ReactionItem(
                            id = emoji,
                            type = ReactionType.EMOJI,
                            content = emoji,
                            preview = emoji,
                            name = emoji
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun EmojiReactionItem(
    emoji: String,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.3f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )
    
    Box(
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .clickable {
                isPressed = true
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            emoji,
            fontSize = 24.sp
        )
    }
    
    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(150)
            isPressed = false
        }
    }
}

@Composable
private fun AnimatedEmojiGrid(
    onReactionSelected: (ReactionItem) -> Unit
) {
    val animatedEmojis = listOf(
        "💖" to "Cœur battant",
        "⭐" to "Étoile scintillante", 
        "🎊" to "Confettis",
        "💥" to "Explosion",
        "✨" to "Étincelles",
        "🌟" to "Étoile brillante"
    )
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.height(200.dp)
    ) {
        items(animatedEmojis) { (emoji, name) ->
            AnimatedEmojiItem(
                emoji = emoji,
                name = name,
                onClick = {
                    onReactionSelected(
                        ReactionItem(
                            id = emoji,
                            type = ReactionType.ANIMATED_EMOJI,
                            content = emoji,
                            preview = emoji,
                            name = name
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun AnimatedEmojiItem(
    emoji: String,
    name: String,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                emoji,
                fontSize = 32.sp,
                modifier = Modifier.scale(scale)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                name,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StickerReactionGrid(
    onReactionSelected: (ReactionItem) -> Unit
) {
    // Placeholder pour les stickers
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.EmojiEmotions,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Stickers bientôt disponibles",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun VoiceReactionList(
    onReactionSelected: (ReactionItem) -> Unit
) {
    val voiceReactions = listOf(
        "Haha" to "😂",
        "Wow" to "😮",
        "Bravo" to "👏",
        "Oh non" to "😱",
        "Super" to "🎉"
    )
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(200.dp)
    ) {
        items(voiceReactions) { (text, emoji) ->
            VoiceReactionItem(
                text = text,
                emoji = emoji,
                onClick = {
                    onReactionSelected(
                        ReactionItem(
                            id = text,
                            type = ReactionType.VOICE_REACTION,
                            content = text,
                            preview = emoji,
                            name = text
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun VoiceReactionItem(
    text: String,
    emoji: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "Réaction vocale",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                Icons.Default.Mic,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = WhatsAppGreen
            )
        }
    }
}

@Composable
private fun HapticReactionList(
    onReactionSelected: (ReactionItem) -> Unit
) {
    val hapticReactions = listOf(
        "Tap" to "👆",
        "Double Tap" to "👆👆",
        "Heartbeat" to "💓",
        "Buzz" to "📳",
        "Pulse" to "〰️"
    )
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(1),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(200.dp)
    ) {
        items(hapticReactions) { (name, icon) ->
            HapticReactionItem(
                name = name,
                icon = icon,
                onClick = {
                    onReactionSelected(
                        ReactionItem(
                            id = name,
                            type = ReactionType.HAPTIC_REACTION,
                            content = name,
                            preview = icon,
                            name = name
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun HapticReactionItem(
    name: String,
    icon: String,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick() 
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "Vibration personnalisée",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                Icons.Default.Vibration,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = WhatsAppGreen
            )
        }
    }
}