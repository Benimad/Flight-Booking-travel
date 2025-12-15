package com.chatway.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Animation composable pour l'entrée des messages avec un effet de slide et fade
 */
@Composable
fun MessageEntryAnimation(
    visible: Boolean = true,
    modifier: Modifier = Modifier,
    duration: Int = 400,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(durationMillis = duration)
        ) + fadeIn(
            animationSpec = tween(durationMillis = duration)
        ),
        modifier = modifier
    ) {
        Box {
            content()
        }
    }
}

/**
 * Animation de pulse pour les éléments en attente ou actifs
 */
@Composable
fun PulseAnimation(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

/**
 * Animation de bounce pour les FAB et éléments interactifs
 */
@Composable
fun BounceAnimation(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

