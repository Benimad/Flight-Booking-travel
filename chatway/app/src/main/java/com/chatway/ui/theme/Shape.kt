package com.chatway.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// 🔸 Material 3 Shape System
val Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// 💬 ChatWay Custom Shapes - Modern & Rounded
object ChatShapes {
    // Message Bubbles - Smooth & Modern
    val MessageBubbleSent = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = 20.dp,
        bottomEnd = 4.dp
    )
    
    val MessageBubbleReceived = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = 4.dp,
        bottomEnd = 20.dp
    )
    
    // Input & Interactive Elements
    val MessageInput = RoundedCornerShape(28.dp)        // Pill-shaped input
    val MessageInputBar = RoundedCornerShape(24.dp)     // Input bar container
    val SendButton = RoundedCornerShape(50)             // Circular send button
    
    // Buttons & FABs
    val FAB = RoundedCornerShape(18.dp)                 // Floating action button
    val Button = RoundedCornerShape(14.dp)              // Standard button
    val ButtonSmall = RoundedCornerShape(12.dp)         // Small button
    
    // Cards & Containers
    val ChatCard = RoundedCornerShape(16.dp)            // Chat list item
    val Card = RoundedCornerShape(14.dp)                // Standard card
    val CardElevated = RoundedCornerShape(18.dp)        // Elevated card
    
    // Avatars & Images
    val Avatar = RoundedCornerShape(50)                 // Circular avatar
    val AvatarSquare = RoundedCornerShape(12.dp)        // Rounded square avatar
    val StatusRing = RoundedCornerShape(50)             // Status/Story ring
    
    // Sheets & Dialogs
    val BottomSheet = RoundedCornerShape(
        topStart = 24.dp,
        topEnd = 24.dp
    )
    val Dialog = RoundedCornerShape(20.dp)
    
    // Special Elements
    val Badge = RoundedCornerShape(50)                  // Notification badge
    val Chip = RoundedCornerShape(16.dp)                // Filter chip
    val SearchBar = RoundedCornerShape(28.dp)           // Search input
    val TabIndicator = RoundedCornerShape(8.dp)         // Tab indicator
}