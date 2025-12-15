package com.chatway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chatway.ui.theme.OnlineGreen

/**
 * Indicateur de statut en ligne pour les utilisateurs
 */
@Composable
fun OnlineStatusIndicator(
    isOnline: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (isOnline) {
        Box(
            modifier = modifier
                .padding(2.dp)
                .background(
                    color = OnlineGreen,
                    shape = CircleShape
                )
        )
    }
}

/**
 * Indicateur de frappe compact
 */
@Composable
fun CompactTypingIndicator(
    modifier: Modifier = Modifier
) {
    Text(
        text = "typing...",
        modifier = modifier,
        color = androidx.compose.ui.graphics.Color.Gray
    )
}

/**
 * Indicateur de frappe avec animation
 */
@Composable
fun PulsingFAB(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

