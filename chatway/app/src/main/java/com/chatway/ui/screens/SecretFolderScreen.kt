package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.data.model.SecretFolderAccess
import com.chatway.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretFolderScreen(
    onBackClick: () -> Unit,
    onUnlocked: () -> Unit
) {
    var accessState by remember { mutableStateOf(SecretFolderAccess.LOCKED) }
    var passcode by remember { mutableStateOf("") }
    var isShaking by remember { mutableStateOf(false) }
    
    val shakeOffset by animateFloatAsState(
        targetValue = if (isShaking) 10f else 0f,
        animationSpec = repeatable(
            iterations = 6,
            animation = tween(50),
            repeatMode = RepeatMode.Reverse
        ),
        finishedListener = { isShaking = false }
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (accessState) {
            SecretFolderAccess.LOCKED -> {
                SecretFolderLockScreen(
                    passcode = passcode,
                    onPasscodeChange = { passcode = it },
                    onUnlock = { code ->
                        if (validatePasscode(code)) {
                            accessState = SecretFolderAccess.UNLOCKED
                            onUnlocked()
                        } else {
                            isShaking = true
                            passcode = ""
                        }
                    },
                    onBackClick = onBackClick,
                    shakeOffset = shakeOffset
                )
            }
            
            SecretFolderAccess.UNLOCKED -> {
                SecretFolderContent(
                    onLock = { accessState = SecretFolderAccess.LOCKED }
                )
            }
            
            else -> {
                // Autres états
            }
        }
    }
}

@Composable
private fun SecretFolderLockScreen(
    passcode: String,
    onPasscodeChange: (String) -> Unit,
    onUnlock: (String) -> Unit,
    onBackClick: () -> Unit,
    shakeOffset: Float
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .offset(x = shakeOffset.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icône de sécurité
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    WhatsAppGreen.copy(alpha = 0.1f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = WhatsAppGreen
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            "Dossier Secret",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            "Entrez votre code d'accès",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Affichage des points pour le code
        PasscodeDisplay(
            passcode = passcode,
            maxLength = 6
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Clavier numérique
        NumericKeypad(
            onNumberClick = { number ->
                if (passcode.length < 6) {
                    val newPasscode = passcode + number
                    onPasscodeChange(newPasscode)
                    if (newPasscode.length == 6) {
                        onUnlock(newPasscode)
                    }
                }
            },
            onDeleteClick = {
                if (passcode.isNotEmpty()) {
                    onPasscodeChange(passcode.dropLast(1))
                }
            }
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Options supplémentaires
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            TextButton(onClick = onBackClick) {
                Text("Annuler", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            }
            
            TextButton(onClick = { /* Biométrie */ }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Fingerprint,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = WhatsAppGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Empreinte", color = WhatsAppGreen)
                }
            }
        }
    }
}

@Composable
private fun PasscodeDisplay(
    passcode: String,
    maxLength: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(maxLength) { index ->
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(
                        if (index < passcode.length) WhatsAppGreen else Color.Gray.copy(alpha = 0.3f),
                        CircleShape
                    )
            )
        }
    }
}

@Composable
private fun NumericKeypad(
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val numbers = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "⌫")
    )
    
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        numbers.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                row.forEach { key ->
                    when {
                        key.isEmpty() -> {
                            Spacer(modifier = Modifier.size(64.dp))
                        }
                        key == "⌫" -> {
                            IconButton(
                                onClick = onDeleteClick,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    Icons.Default.Backspace,
                                    contentDescription = "Supprimer",
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                )
                            }
                        }
                        else -> {
                            Button(
                                onClick = { onNumberClick(key) },
                                modifier = Modifier.size(64.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text(
                                    key,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecretFolderContent(
    onLock: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header avec verrouillage
        TopAppBar(
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Messages Secrets", color = Color.White)
                }
            },
            actions = {
                IconButton(onClick = onLock) {
                    Icon(
                        Icons.Default.LockOpen,
                        contentDescription = "Verrouiller",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF2E2E2E) // Couleur sombre pour le secret
            )
        )
        
        // Contenu des conversations secrètes
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = WhatsAppGreen
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Dossier Secret Activé",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Vos conversations secrètes sont chiffrées et protégées",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Liste des conversations secrètes (vide pour l'instant)
            item {
                Text(
                    "Aucune conversation secrète",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun validatePasscode(code: String): Boolean {
    // Ici on vérifierait le code avec celui stocké (hashé)
    return code == "123456" // Code de test
}