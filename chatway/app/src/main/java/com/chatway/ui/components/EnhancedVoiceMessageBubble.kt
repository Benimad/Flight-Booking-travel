package com.chatway.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatway.data.model.VoiceMessage
import com.chatway.data.model.PlaybackSpeed
import com.chatway.ui.theme.WhatsAppGreen

@Composable
fun EnhancedVoiceMessageBubble(
    voiceMessage: VoiceMessage,
    isPlaying: Boolean,
    currentPosition: Long,
    onPlayPause: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTranscribe: () -> Unit,
    onTranslate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showTranscription by remember { mutableStateOf(false) }
    var showSpeedMenu by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier.fillMaxWidth(0.8f),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = WhatsAppGreen.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Contrôles principaux
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bouton Play/Pause
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(40.dp)
                        .background(WhatsAppGreen, CircleShape)
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Waveform
                WaveformVisualization(
                    waveform = voiceMessage.waveform,
                    progress = if (voiceMessage.duration > 0) currentPosition.toFloat() / voiceMessage.duration else 0f,
                    isPlaying = isPlaying,
                    modifier = Modifier.weight(1f).height(32.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Durée
                Text(
                    formatDuration(voiceMessage.duration),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            // Contrôles avancés
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vitesse de lecture
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Speed,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(
                        onClick = { showSpeedMenu = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${voiceMessage.playbackSpeed}x",
                            fontSize = 12.sp,
                            color = WhatsAppGreen
                        )
                    }
                }
                
                // Actions
                Row {
                    // Transcription
                    IconButton(
                        onClick = { 
                            if (voiceMessage.transcription != null) {
                                showTranscription = !showTranscription
                            } else {
                                onTranscribe()
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        if (voiceMessage.isTranscribing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = WhatsAppGreen
                            )
                        } else {
                            Icon(
                                Icons.Default.Subtitles,
                                contentDescription = "Transcription",
                                modifier = Modifier.size(16.dp),
                                tint = if (voiceMessage.transcription != null) WhatsAppGreen 
                                      else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                    
                    // Traduction
                    IconButton(
                        onClick = onTranslate,
                        modifier = Modifier.size(32.dp)
                    ) {
                        if (voiceMessage.isTranslating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = WhatsAppGreen
                            )
                        } else {
                            Icon(
                                Icons.Default.Translate,
                                contentDescription = "Traduction",
                                modifier = Modifier.size(16.dp),
                                tint = if (voiceMessage.translation != null) WhatsAppGreen 
                                      else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                    
                    // Nettoyage audio
                    if (voiceMessage.isNoiseReduced) {
                        Icon(
                            Icons.Default.GraphicEq,
                            contentDescription = "Audio nettoyé",
                            modifier = Modifier.size(16.dp),
                            tint = WhatsAppGreen
                        )
                    }
                }
            }
            
            // Transcription
            AnimatedVisibility(
                visible = showTranscription && voiceMessage.transcription != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Transcription:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WhatsAppGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            voiceMessage.transcription ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                        
                        // Traduction si disponible
                        voiceMessage.translation?.let { translation ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Traduction:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = WhatsAppGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                translation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Menu vitesse
    if (showSpeedMenu) {
        SpeedSelectionDialog(
            currentSpeed = voiceMessage.playbackSpeed,
            onSpeedSelected = { speed ->
                onSpeedChange(speed)
                showSpeedMenu = false
            },
            onDismiss = { showSpeedMenu = false }
        )
    }
}

@Composable
private fun WaveformVisualization(
    waveform: List<Float>,
    progress: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(100)
    )
    
    Canvas(modifier = modifier) {
        drawWaveform(waveform, animatedProgress, isPlaying)
    }
}

private fun DrawScope.drawWaveform(
    waveform: List<Float>,
    progress: Float,
    isPlaying: Boolean
) {
    val width = size.width
    val height = size.height
    val centerY = height / 2
    
    if (waveform.isEmpty()) return
    
    val barWidth = width / waveform.size
    val progressX = width * progress
    
    waveform.forEachIndexed { index, amplitude ->
        val x = index * barWidth
        val barHeight = amplitude * height * 0.8f
        
        val color = if (x <= progressX) {
            Color(0xFF25D366) // WhatsApp Green
        } else {
            Color(0xFFE0E0E0)
        }
        
        drawLine(
            color = color,
            start = Offset(x, centerY - barHeight / 2),
            end = Offset(x, centerY + barHeight / 2),
            strokeWidth = barWidth * 0.8f
        )
    }
}

@Composable
private fun SpeedSelectionDialog(
    currentSpeed: Float,
    onSpeedSelected: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vitesse de lecture") },
        text = {
            Column {
                PlaybackSpeed.values().forEach { speed ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSpeedSelected(speed.value) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentSpeed == speed.value,
                            onClick = { onSpeedSelected(speed.value) },
                            colors = RadioButtonDefaults.colors(selectedColor = WhatsAppGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(speed.label)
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

private fun formatDuration(durationMs: Long): String {
    val seconds = (durationMs / 1000) % 60
    val minutes = (durationMs / (1000 * 60)) % 60
    return String.format("%d:%02d", minutes, seconds)
}