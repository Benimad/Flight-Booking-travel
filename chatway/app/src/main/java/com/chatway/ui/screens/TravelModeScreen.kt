package com.chatway.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.chatway.presentation.viewmodel.TravelViewModel
import com.chatway.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelModeScreen(
    onBackClick: () -> Unit,
    viewModel: TravelViewModel = hiltViewModel()
) {
    val travelSettings by viewModel.travelSettings.collectAsState()
    val supportedLanguages by viewModel.supportedLanguages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showLanguageDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        TopAppBar(
            title = { 
                Text(
                    "Mode Voyage",
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = WhatsAppGreen,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            )
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Voyage Toggle
            item {
                TravelModeCard(
                    enabled = travelSettings.isEnabled,
                    onToggle = { viewModel.toggleTravelMode(it) }
                )
            }
            
            if (travelSettings.isEnabled) {
                // Traduction automatique
                item {
                    FeatureCard(
                        title = "Traduction automatique",
                        subtitle = "Traduit automatiquement les messages reçus",
                        icon = Icons.Default.Translate,
                        enabled = travelSettings.autoTranslate,
                        onToggle = { /* TODO */ }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Langue cible:")
                            TextButton(onClick = { showLanguageDialog = true }) {
                                Text(
                                    supportedLanguages.find { it.first == travelSettings.targetLanguage }?.second ?: "English",
                                    color = WhatsAppGreen
                                )
                            }
                        }
                    }
                }
                
                // Conversion de devises
                item {
                    FeatureCard(
                        title = "Conversion de devises",
                        subtitle = "Convertit automatiquement les montants détectés",
                        icon = Icons.Default.AttachMoney,
                        enabled = travelSettings.autoCurrency,
                        onToggle = { /* TODO */ }
                    )
                }
                
                // Fuseau horaire
                item {
                    FeatureCard(
                        title = "Fuseau horaire",
                        subtitle = "Affiche l'heure locale automatiquement",
                        icon = Icons.Default.Schedule,
                        enabled = travelSettings.autoTimezone,
                        onToggle = { /* TODO */ }
                    )
                }
            }
        }
    }
    
    // Dialog de sélection de langue
    if (showLanguageDialog) {
        LanguageSelectionDialog(
            languages = supportedLanguages,
            selectedLanguage = travelSettings.targetLanguage,
            onLanguageSelected = { 
                viewModel.updateTargetLanguage(it)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }
}

@Composable
private fun TravelModeCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val cardColor by animateColorAsState(
        targetValue = if (enabled) WhatsAppGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
        animationSpec = tween(300)
    )
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Flight,
                        contentDescription = null,
                        tint = if (enabled) WhatsAppGreen else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Mode Voyage",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Active la traduction, conversion et fuseau horaire",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = WhatsAppGreen
                )
            )
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    content: @Composable (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (enabled) WhatsAppGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
                
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = WhatsAppGreen
                    )
                )
            }
            
            content?.let {
                Spacer(modifier = Modifier.height(12.dp))
                it()
            }
        }
    }
}

@Composable
private fun LanguageSelectionDialog(
    languages: List<Pair<String, String>>,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choisir la langue") },
        text = {
            LazyColumn {
                items(languages) { (code, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = code == selectedLanguage,
                            onClick = { onLanguageSelected(code) },
                            colors = RadioButtonDefaults.colors(selectedColor = WhatsAppGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer", color = WhatsAppGreen)
            }
        }
    )
}