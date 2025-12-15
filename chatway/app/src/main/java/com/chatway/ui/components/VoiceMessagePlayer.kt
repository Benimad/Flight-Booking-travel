package com.chatway.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Voice message player with waveform visualization
 */
@Composable
fun VoiceMessagePlayer(
    audioUrl: String,
    duration: Int,
    isFromMe: Boolean,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0) }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isFromMe) Color(0xFF25D366)
                else Color.Gray.copy(alpha = 0.2f)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Play/Pause button
        IconButton(
            onClick = { isPlaying = !isPlaying },
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (isFromMe) Color.White.copy(alpha = 0.3f)
                    else Color(0xFF25D366).copy(alpha = 0.3f),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = if (isFromMe) Color.White else Color(0xFF25D366),
                modifier = Modifier.size(20.dp)
            )
        }

        // Waveform
        VoiceWaveform(
            isPlaying = isPlaying,
            progress = currentPosition.toFloat() / duration,
            modifier = Modifier.weight(1f),
            color = if (isFromMe) Color.White else Color(0xFF25D366)
        )

        // Duration
        Text(
            text = formatDuration(if (isPlaying) currentPosition else duration),
            fontSize = 12.sp,
            color = if (isFromMe) Color.White else Color.Gray
        )
    }
}

@Composable
private fun VoiceWaveform(
    isPlaying: Boolean,
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF25D366)
) {
    Row(
        modifier = modifier.height(40.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Create 30 waveform bars with simple boxes
        for (i in 0 until 30) {
            val amplitude = 0.3f + (i % 10) * 0.07f
            val isPlayed = (i.toFloat() / 30f) < progress
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((40.dp * amplitude))
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        color.copy(alpha = if (isPlayed) 1f else 0.5f)
                    )
            )
        }
    }
}

@Composable
private fun WaveformBar(
    amplitude: Float,
    isPlaying: Boolean,
    isPlayed: Boolean,
    color: Color,
    delay: Int
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform_$delay")

    val animatedAmplitude by infiniteTransition.animateFloat(
        initialValue = amplitude * 0.5f,
        targetValue = amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 500,
                delayMillis = delay,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveform_amplitude_$delay"
    )

    Box(
        modifier = Modifier
            .width(3.dp)
            .fillMaxHeight(if (isPlaying) animatedAmplitude else amplitude)
            .clip(RoundedCornerShape(2.dp))
            .background(
                color.copy(alpha = if (isPlayed) 1f else 0.5f)
            )
    )
}

/**
 * Voice message recorder
 */
@Composable
fun VoiceMessageRecorder(
    onRecordingComplete: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isRecording by remember { mutableStateOf(false) }
    var recordingDuration by remember { mutableStateOf(0) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                kotlinx.coroutines.delay(1000)
                recordingDuration++
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cancel button
        IconButton(
            onClick = {
                isRecording = false
                onCancel()
            }
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Cancel",
                tint = Color.Red
            )
        }

        // Recording indicator
        if (isRecording) {
            RecordingIndicator()
        }

        // Duration
        Text(
            text = formatDuration(recordingDuration),
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )

        // Record/Stop button
        IconButton(
            onClick = {
                if (isRecording) {
                    isRecording = false
                    onRecordingComplete("audio_url_here")
                    recordingDuration = 0
                } else {
                    isRecording = true
                }
            },
            modifier = Modifier
                .size(56.dp)
                .background(
                    if (isRecording) Color.Red else Color(0xFF25D366),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = if (isRecording) "Stop" else "Record",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun RecordingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "recording")

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recording_alpha"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(Color.Red.copy(alpha = alpha))
        )

        Text(
            text = "Recording...",
            fontSize = 14.sp,
            color = Color.Red
        )
    }
}

/**
 * Compact voice message bubble
 */
@Composable
fun CompactVoiceMessage(
    duration: Int,
    isFromMe: Boolean,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isFromMe) Color(0xFF25D366)
                else Color.Gray.copy(alpha = 0.2f)
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = { isPlaying = !isPlaying },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = if (isFromMe) Color.White else Color(0xFF25D366),
                modifier = Modifier.size(16.dp)
            )
        }

        Icon(
            imageVector = Icons.Default.GraphicEq,
            contentDescription = "Voice",
            tint = if (isFromMe) Color.White else Color(0xFF25D366),
            modifier = Modifier.size(20.dp)
        )

        Text(
            text = formatDuration(duration),
            fontSize = 12.sp,
            color = if (isFromMe) Color.White else Color.Gray
        )
    }
}

private fun formatDuration(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%d:%02d", minutes, remainingSeconds)
}
