package com.chatway.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chatway.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumSettingsScreen(
    onTravelModeClick: () -> Unit,
    onSecretFolderClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("Fonctionnalités Premium", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = WhatsAppGreen)
        )
        
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PremiumFeatureCard(
                    title = "Mode Voyage",
                    subtitle = "Traduction, devises, fuseaux horaires",
                    icon = Icons.Default.Flight,
                    onClick = onTravelModeClick
                )
            }
            
            item {
                PremiumFeatureCard(
                    title = "Dossier Secret",
                    subtitle = "Messages cachés et protégés",
                    icon = Icons.Default.Lock,
                    onClick = onSecretFolderClick
                )
            }
            
            item {
                PremiumFeatureCard(
                    title = "Assistant IA",
                    subtitle = "Chat intelligent et suggestions",
                    icon = Icons.Default.Psychology,
                    onClick = { /* TODO */ }
                )
            }
            
            item {
                PremiumFeatureCard(
                    title = "Réactions Avancées",
                    subtitle = "Emojis animés, voix, vibrations",
                    icon = Icons.Default.EmojiEmotions,
                    onClick = { /* TODO */ }
                )
            }
            
            item {
                PremiumFeatureCard(
                    title = "Messages Vocaux 3.0",
                    subtitle = "Transcription, traduction, vitesses",
                    icon = Icons.Default.Mic,
                    onClick = { /* TODO */ }
                )
            }
            
            item {
                PremiumFeatureCard(
                    title = "Enhancement IA",
                    subtitle = "Amélioration automatique des images",
                    icon = Icons.Default.AutoFixHigh,
                    onClick = { /* TODO */ }
                )
            }
            
            item {
                PremiumFeatureCard(
                    title = "Traduction Continue",
                    subtitle = "Traduction automatique bidirectionnelle",
                    icon = Icons.Default.Translate,
                    onClick = { /* TODO: Navigate to auto translation */ }
                )
            }
        }
    }
}

@Composable
private fun PremiumFeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = WhatsAppGreen,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}