package com.chatway.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.data.model.AIMessage
import com.chatway.data.model.AIMessageType
import com.chatway.ui.theme.WhatsAppGreen

@Composable
fun AIAssistantBubble(
    aiMessage: AIMessage,
    onSuggestionClick: (String) -> Unit,
    onTranslate: () -> Unit,
    onSummarize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientColors = listOf(
        Color(0xFF667eea),
        Color(0xFF764ba2)
    )
    
    Card(
        modifier = modifier.fillMaxWidth(0.85f),
        shape = RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = 4.dp,
            bottomEnd = 16.dp
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(gradientColors)
                )
                .padding(12.dp)
        ) {
            // Header IA
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Avatar IA avec animation
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color.White.copy(alpha = 0.2f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AITypingAnimation()
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Column {
                    Text(
                        "ChatWay Assistant",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        getMessageTypeLabel(aiMessage.type),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Indicateur de confiance
                ConfidenceIndicator(aiMessage.confidence)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Contenu du message
            Text(
                aiMessage.content,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                lineHeight = 20.sp
            )
            
            // Suggestions rapides
            if (aiMessage.suggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    "Suggestions:",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(aiMessage.suggestions) { suggestion ->
                        SuggestionChip(
                            text = suggestion,
                            onClick = { onSuggestionClick(suggestion) }
                        )
                    }
                }
            }
            
            // Actions IA
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onTranslate,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Translate,
                        contentDescription = "Traduire",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                
                IconButton(
                    onClick = onSummarize,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Summarize,
                        contentDescription = "Résumer",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AITypingAnimation() {
    val infiniteTransition = rememberInfiniteTransition()
    
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Icon(
        Icons.Default.Psychology,
        contentDescription = null,
        tint = Color.White.copy(alpha = alpha),
        modifier = Modifier.size(20.dp)
    )
}

@Composable
private fun ConfidenceIndicator(confidence: Float) {
    val color = when {
        confidence >= 0.8f -> Color.Green
        confidence >= 0.6f -> Color.Yellow
        else -> Color.Red
    }
    
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            "${(confidence * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 10.sp
        )
    }
}

@Composable
private fun SuggestionChip(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.2f)
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            maxLines = 1
        )
    }
}

private fun getMessageTypeLabel(type: AIMessageType): String {
    return when (type) {
        AIMessageType.RESPONSE -> "Réponse"
        AIMessageType.SUGGESTION -> "Suggestion"
        AIMessageType.TRANSLATION -> "Traduction"
        AIMessageType.SUMMARY -> "Résumé"
        AIMessageType.QUICK_REPLY -> "Réponse rapide"
    }
}