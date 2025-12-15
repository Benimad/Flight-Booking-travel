package com.chatway.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FractionalThreshold
import androidx.compose.material.rememberSwipeableState
import androidx.compose.material.swipeable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.chatway.utils.rememberHapticFeedback
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SwipeToReplyContainer(
    onReply: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val haptic = rememberHapticFeedback()
    val density = LocalDensity.current
    val swipeThreshold = with(density) { 80.dp.toPx() }
    
    val swipeableState = rememberSwipeableState(initialValue = 0)
    val anchors = mapOf(0f to 0, swipeThreshold to 1)
    
    var hasTriggeredHaptic by remember { mutableStateOf(false) }
    
    // Trigger haptic feedback when threshold is reached
    LaunchedEffect(swipeableState.offset.value) {
        if (swipeableState.offset.value >= swipeThreshold * 0.8f && !hasTriggeredHaptic) {
            haptic.lightImpact()
            hasTriggeredHaptic = true
        } else if (swipeableState.offset.value < swipeThreshold * 0.8f) {
            hasTriggeredHaptic = false
        }
    }
    
    // Trigger reply when swiped enough
    LaunchedEffect(swipeableState.currentValue) {
        if (swipeableState.currentValue == 1) {
            onReply()
            swipeableState.snapTo(0)
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .swipeable(
                state = swipeableState,
                anchors = anchors,
                thresholds = { _, _ -> FractionalThreshold(0.8f) },
                orientation = Orientation.Horizontal
            )
    ) {
        // Reply icon background
        val iconAlpha by animateFloatAsState(
            targetValue = (swipeableState.offset.value / swipeThreshold).coerceIn(0f, 1f),
            animationSpec = tween(150)
        )
        
        val iconScale by animateFloatAsState(
            targetValue = if (swipeableState.offset.value >= swipeThreshold * 0.8f) 1.2f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(iconScale)
                    .alpha(iconAlpha)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Reply,
                    contentDescription = "Répondre",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        // Content with offset
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(swipeableState.offset.value.roundToInt(), 0) }
        ) {
            content()
        }
    }
}