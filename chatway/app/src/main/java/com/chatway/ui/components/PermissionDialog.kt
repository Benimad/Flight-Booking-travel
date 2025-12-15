package com.chatway.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun PermissionRationaleDialog(
    title: String,
    description: String,
    icon: ImageVector,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Autoriser")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("Plus tard")
            }
        },
        modifier = modifier
    )
}

@Composable
fun CameraPermissionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    PermissionRationaleDialog(
        title = "Accès à l'appareil photo",
        description = "ChatWay a besoin d'accéder à votre appareil photo pour prendre des photos et les partager dans vos conversations.",
        icon = Icons.Default.CameraAlt,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
fun StoragePermissionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    PermissionRationaleDialog(
        title = "Accès aux photos",
        description = "ChatWay a besoin d'accéder à vos photos pour vous permettre de les partager dans vos conversations.",
        icon = Icons.Default.PhotoLibrary,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
fun NotificationPermissionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    PermissionRationaleDialog(
        title = "Notifications",
        description = "Activez les notifications pour recevoir vos messages même quand l'application est fermée.",
        icon = Icons.Default.Notifications,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}