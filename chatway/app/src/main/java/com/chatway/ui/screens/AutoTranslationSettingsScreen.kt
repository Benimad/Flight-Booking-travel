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
fun AutoTranslationSettingsScreen(
    conversationId: String,
    onBackClick: () -> Unit
) {
    var isEnabled by remember { mutableStateOf(false) }
    var myLanguage by remember { mutableStateOf("fr") }
    var partnerLanguage by remember { mutableStateOf("en") }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("Traduction Continue", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = WhatsAppGreen)
        )
        
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEnabled) WhatsAppGreen.copy(alpha = 0.1f) 
                                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Traduction Automatique",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Traduit automatiquement tous les messages",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { isEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = WhatsAppGreen
                            )
                        )
                    }
                }
            }
            
            if (isEnabled) {
                item {
                    LanguageSelectionCard(
                        title = "Ma langue",
                        selectedLanguage = myLanguage,
                        onLanguageSelected = { myLanguage = it }
                    )
                }
                
                item {
                    LanguageSelectionCard(
                        title = "Langue du contact",
                        selectedLanguage = partnerLanguage,
                        onLanguageSelected = { partnerLanguage = it }
                    )
                }
                
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                "Fonctionnement",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = WhatsAppGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Vos messages → traduits en $partnerLanguage",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.CallReceived,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = WhatsAppGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Messages reçus → traduits en $myLanguage",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageSelectionCard(
    title: String,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit
) {
    val languages = mapOf(
        "fr" to "Français",
        "en" to "English",
        "es" to "Español",
        "de" to "Deutsch",
        "ar" to "العربية"
    )
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            languages.forEach { (code, name) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedLanguage == code,
                        onClick = { onLanguageSelected(code) },
                        colors = RadioButtonDefaults.colors(selectedColor = WhatsAppGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(name)
                }
            }
        }
    }
}