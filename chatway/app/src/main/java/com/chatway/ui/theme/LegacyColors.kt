package com.chatway.ui.theme

import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════════════════════════════════════
// 🔄 LEGACY COLOR COMPATIBILITY LAYER
// ═══════════════════════════════════════════════════════════════════════════
// Maps old WhatsApp-style color references to new ChatWay Electric Blue design
// This ensures backward compatibility while migrating to the new design system.

// ═══════════════════════════════════════════════════════════════════════════
// 🎨 PRIMARY BRAND MAPPING
// ═══════════════════════════════════════════════════════════════════════════

// WhatsApp Green -> ChatWay Electric Blue (Primary)
val WhatsAppGreen: Color = ElectricBlue              // 0xFF0066FF (Primary brand)
val WhatsAppDarkGreen: Color = ElectricBlueDark      // 0xFF0052CC (Dark variant)
val WhatsAppGreenLight: Color = ElectricBlueLight    // 0xFF3385FF (Light variant)

// Additional aliases for legacy compatibility
val whatsapp_green: Color = ElectricBlue             // Lowercase for resource refs
val PrimaryColor: Color = ElectricBlue
val PrimaryColorDark: Color = ElectricBlueDark
val PrimaryColorLight: Color = ElectricBlueLight

// ═══════════════════════════════════════════════════════════════════════════
// 🌊 SECONDARY ACCENT MAPPING
// ═══════════════════════════════════════════════════════════════════════════

// WhatsApp Teal -> ChatWay Soft Cyan (Secondary)
val WhatsAppTeal: Color = SoftCyan                   // 0xFF00D9FF (Cyan accent)
val SecondaryColor: Color = SoftCyan
val AccentColor: Color = SoftCyan

// ═══════════════════════════════════════════════════════════════════════════
// 💬 CHAT MESSAGE COLORS
// ═══════════════════════════════════════════════════════════════════════════

// Sent Messages
val ChatMessageSent: Color = BubbleSent              // Electric blue sent messages
val ChatMessageSentLight: Color = ElectricBlueLight  // Light variant
val ChatMessageTextSent: Color = Color.White         // White text on sent

// Received Messages
val ChatMessageReceived: Color = BubbleReceived      // Light surface received
val ChatMessageReceivedDark: Color = BubbleReceivedDark  // Dark mode received
val ChatMessageTextReceived: Color = TextPrimaryLight    // Dark text on received

// ═══════════════════════════════════════════════════════════════════════════
// 🟢 STATUS & ONLINE INDICATORS
// ═══════════════════════════════════════════════════════════════════════════

// Online Status
val WhatsAppOnlineGreen: Color = OnlineGreen         // 0xFF00E676 (Neon green online)
val OnlineIndicator: Color = OnlineGreen
val ActiveIndicator: Color = OnlineGreen

// Offline/Away
val OfflineIndicator: Color = OfflineGray
val AwayIndicator: Color = TextSecondaryLight

// ═══════════════════════════════════════════════════════════════════════════
// 🔔 NOTIFICATION COLORS
// ═══════════════════════════════════════════════════════════════════════════

val ChatNotificationColor: Color = NotificationBadge // 0xFFFF1744 (Vibrant red)
val UnreadCountBadge: Color = UnreadBadge            // Electric blue badge
val NewMessageBadge: Color = MintGreen               // Green for new messages

// ═══════════════════════════════════════════════════════════════════════════
// ✅ READ RECEIPTS
// ═══════════════════════════════════════════════════════════════════════════

val MessageSeenColor: Color = SeenBlue               // Cyan for "seen"
val MessageDeliveredColor: Color = DeliveredGray     // Gray for "delivered"
val MessageSentColor: Color = ElectricBlue           // Blue for "sent"

// ═══════════════════════════════════════════════════════════════════════════
// 📱 UI ELEMENT COLORS
// ═══════════════════════════════════════════════════════════════════════════

// App Bars
val TopBarColor: Color = TopBarLight
val BottomNavColor: Color = BottomNavLight
val BottomNavSelectedColor: Color = BottomNavSelected
val BottomNavUnselectedColor: Color = BottomNavUnselected

// Dividers
val DividerColor: Color = DividerLight
val SeparatorColor: Color = DividerLight

// Input Fields
val InputBackgroundColor: Color = InputBackground
val InputBorderColor: Color = InputBorder
val PlaceholderColor: Color = InputPlaceholder
