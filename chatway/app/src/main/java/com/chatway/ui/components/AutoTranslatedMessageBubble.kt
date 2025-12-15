package com.chatway.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.domain.model.Message
import com.chatway.ui.theme.WhatsAppGreen

@Composable
fun AutoTranslatedMessageBubble(
    message: Message,
    translatedText: String?,
    isFromCurrentUser: Boolean,
    modifier: Modifier = Modifier
) {
    var showOriginal by remember { mutableStateOf(false) }
    
    val bubbleColor = if (isFromCurrentUser) WhatsAppGreen else MaterialTheme.colorScheme.surface
    val textColor = if (isFromCurrentUser) Color.White else MaterialTheme.colorScheme.onSurface
    
    Card(
        modifier = modifier.fillMaxWidth(0.8f),
        shape = RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isFromCurrentUser) 16.dp else 4.dp,
            bottomEnd = if (isFromCurrentUser) 4.dp else 16.dp
        ),
        colors = CardDefaults.cardColors(containerColor = bubbleColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Texte principal (original ou traduit)
            Text(
                text = if (showOriginal || translatedText == null) message.text else translatedText,
                color = textColor,
                style = MaterialTheme.typography.bodyMedium
            )
            
            // Contrôles de traduction
            if (translatedText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Indicateur de traduction
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = textColor.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Translated",
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor.copy(alpha = 0.7f),
                            fontSize = 10.sp
                        )
                    }
                    
                    // Bouton voir original/traduit
                    TextButton(
                        onClick = { showOriginal = !showOriginal },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            if (showOriginal) "Show translated" else "Show original",
                            fontSize = 10.sp,
                            color = textColor.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}