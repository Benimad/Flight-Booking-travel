package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chatway.ui.components.*
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.*
import com.chatway.utils.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeCustomizationScreen(
    onNavigateBack: () -> Unit,
    viewModel: ThemeCustomizationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        TopAppBar(
            navigationIcon = {
                IconButton(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNavigateBack() 
                    }
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            title = {
                Text(
                    text = "Theme Customization",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            actions = {
                TextButton(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.resetToDefault()
                    }
                ) {
                    Text("Reset")
                }
            }
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preview Section
            item {
                ThemePreviewCard(
                    currentTheme = uiState.currentTheme,
                    onPreviewClick = { /* Show full preview */ }
                )
            }
            
            // Color Themes
            item {
                CustomizationSection(
                    title = "Color Themes",
                    icon = Icons.Default.Palette
                ) {
                    ColorThemeSelector(
                        selectedTheme = uiState.selectedColorTheme,
                        onThemeSelected = { theme ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectColorTheme(theme)
                        }
                    )
                }
            }
            
            // Chat Wallpapers
            item {
                CustomizationSection(
                    title = "Chat Wallpapers",
                    icon = Icons.Default.Wallpaper
                ) {
                    WallpaperSelector(
                        selectedWallpaper = uiState.selectedWallpaper,
                        onWallpaperSelected = { wallpaper ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectWallpaper(wallpaper)
                        }
                    )
                }
            }
            
            // Message Bubbles
            item {
                CustomizationSection(
                    title = "Message Bubbles",
                    icon = Icons.Default.ChatBubble
                ) {
                    BubbleStyleSelector(
                        selectedStyle = uiState.selectedBubbleStyle,
                        onStyleSelected = { style ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectBubbleStyle(style)
                        }
                    )
                }
            }
            
            // Fonts
            item {
                CustomizationSection(
                    title = "Fonts",
                    icon = Icons.Default.FontDownload
                ) {
                    FontSelector(
                        selectedFont = uiState.selectedFont,
                        onFontSelected = { font ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectFont(font)
                        }
                    )
                }
            }
            
            // Emoji Packs
            item {
                CustomizationSection(
                    title = "Emoji Packs",
                    icon = Icons.Default.EmojiEmotions
                ) {
                    EmojiPackSelector(
                        selectedPack = uiState.selectedEmojiPack,
                        onPackSelected = { pack ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectEmojiPack(pack)
                        }
                    )
                }
            }
            
            // Advanced Settings
            item {
                CustomizationSection(
                    title = "Advanced",
                    icon = Icons.Default.Tune
                ) {
                    AdvancedThemeSettings(
                        settings = uiState.advancedSettings,
                        onSettingChanged = { setting, value ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateAdvancedSetting(setting, value)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ThemePreviewCard(
    currentTheme: CustomTheme,
    onPreviewClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable { onPreviewClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            currentTheme.primaryColor,
                            currentTheme.primaryColor.copy(alpha = 0.8f)
                        )
                    )
                )
        ) {
            // Mock chat preview
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White.copy(alpha = 0.3f), CircleShape)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column {
                        Text(
                            text = "Preview Chat",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Online",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Mock messages
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.9f)
                        ),
                        shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
                    ) {
                        Text(
                            text = "Hey! How do you like this theme?",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = currentTheme.accentColor
                        ),
                        shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                    ) {
                        Text(
                            text = "Looks amazing! 🎨",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
            
            // Preview overlay
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(
                        Color.Black.copy(alpha = 0.3f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Visibility,
                        contentDescription = "Preview",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tap to preview",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun CustomizationSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            content()
        }
    }
}

@Composable
fun ColorThemeSelector(
    selectedTheme: ColorTheme,
    onThemeSelected: (ColorTheme) -> Unit
) {
    val colorThemes = listOf(
        ColorTheme("WhatsApp Classic", Color(0xFF075E54), Color(0xFF25D366)),
        ColorTheme("Ocean Blue", Color(0xFF0077BE), Color(0xFF00A8CC)),
        ColorTheme("Sunset Orange", Color(0xFFFF6B35), Color(0xFFFF8E53)),
        ColorTheme("Purple Dream", Color(0xFF667eea), Color(0xFF764ba2)),
        ColorTheme("Forest Green", Color(0xFF134E5E), Color(0xFF71B280)),
        ColorTheme("Rose Gold", Color(0xFFED4264), Color(0xFFFFEDBC)),
        ColorTheme("Dark Mode", Color(0xFF1A1A1A), Color(0xFF333333)),
        ColorTheme("Neon Cyber", Color(0xFF00F5FF), Color(0xFF0080FF))
    )
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(colorThemes) { theme ->
            ColorThemeCard(
                theme = theme,
                isSelected = selectedTheme.name == theme.name,
                onClick = { onThemeSelected(theme) }
            )
        }
    }
}

@Composable
fun ColorThemeCard(
    theme: ColorTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) theme.primaryColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 4.dp
        )
    ) {
        Column {
            // Color preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(theme.primaryColor, theme.accentColor)
                        )
                    )
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(24.dp)
                    )
                }
            }
            
            // Theme name
            Text(
                text = theme.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.padding(12.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun WallpaperSelector(
    selectedWallpaper: ChatWallpaper,
    onWallpaperSelected: (ChatWallpaper) -> Unit
) {
    val wallpapers = listOf(
        ChatWallpaper("None", null, WallpaperType.SOLID),
        ChatWallpaper("Gradient Blue", null, WallpaperType.GRADIENT),
        ChatWallpaper("Geometric", "geometric_pattern", WallpaperType.PATTERN),
        ChatWallpaper("Nature", "nature_bg", WallpaperType.IMAGE),
        ChatWallpaper("Abstract", "abstract_bg", WallpaperType.IMAGE),
        ChatWallpaper("Minimalist", "minimal_bg", WallpaperType.IMAGE)
    )
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(wallpapers) { wallpaper ->
            WallpaperCard(
                wallpaper = wallpaper,
                isSelected = selectedWallpaper.name == wallpaper.name,
                onClick = { onWallpaperSelected(wallpaper) }
            )
        }
    }
}

@Composable
fun WallpaperCard(
    wallpaper: ChatWallpaper,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .size(80.dp)
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Background layer
            when (wallpaper.type) {
                WallpaperType.SOLID -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface)
                    )
                }
                WallpaperType.GRADIENT -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))
                                )
                            )
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }

            // Icon layer
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun BubbleStyleSelector(
    selectedStyle: BubbleStyle,
    onStyleSelected: (BubbleStyle) -> Unit
) {
    val bubbleStyles = listOf(
        BubbleStyle("Classic", RoundedCornerShape(16.dp)),
        BubbleStyle("Rounded", RoundedCornerShape(24.dp)),
        BubbleStyle("Square", RoundedCornerShape(4.dp)),
        BubbleStyle("iOS Style", RoundedCornerShape(18.dp))
    )
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(bubbleStyles) { style ->
            BubbleStyleCard(
                style = style,
                isSelected = selectedStyle.name == style.name,
                onClick = { onStyleSelected(style) }
            )
        }
    }
}

@Composable
fun BubbleStyleCard(
    style: BubbleStyle,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .size(60.dp)
                .clickable { onClick() }
                .border(
                    width = if (isSelected) 2.dp else 0.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = style.shape
                ),
            shape = style.shape,
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Hi",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = style.name,
            style = MaterialTheme.typography.bodySmall,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun FontSelector(
    selectedFont: FontFamily,
    onFontSelected: (FontFamily) -> Unit
) {
    val fonts = listOf(
        "Default" to FontFamily.Default,
        "Serif" to FontFamily.Serif,
        "Monospace" to FontFamily.Monospace,
        "Cursive" to FontFamily.Cursive
    )
    
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        fonts.forEach { (name, font) ->
            FontCard(
                name = name,
                font = font,
                isSelected = selectedFont == font,
                onClick = { onFontSelected(font) }
            )
        }
    }
}

@Composable
fun FontCard(
    name: String,
    font: FontFamily,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sample text in $name",
                fontFamily = font,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmojiPackSelector(
    selectedPack: EmojiPack,
    onPackSelected: (EmojiPack) -> Unit
) {
    val emojiPacks = listOf(
        EmojiPack("Default", "😀😍🎉"),
        EmojiPack("iOS Style", "😀😍🎉"),
        EmojiPack("Samsung", "😀😍🎉"),
        EmojiPack("Twitter", "😀😍🎉")
    )
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(emojiPacks) { pack ->
            EmojiPackCard(
                pack = pack,
                isSelected = selectedPack.name == pack.name,
                onClick = { onPackSelected(pack) }
            )
        }
    }
}

@Composable
fun EmojiPackCard(
    pack: EmojiPack,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = pack.preview,
                style = MaterialTheme.typography.headlineSmall
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = pack.name,
                style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun AdvancedThemeSettings(
    settings: AdvancedThemeSettings,
    onSettingChanged: (String, Any) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dark mode toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dark Mode",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Switch(
                checked = settings.isDarkMode,
                onCheckedChange = { onSettingChanged("isDarkMode", it) }
            )
        }
        
        // Animation speed
        Column {
            Text(
                text = "Animation Speed",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Slider(
                value = settings.animationSpeed,
                onValueChange = { onSettingChanged("animationSpeed", it) },
                valueRange = 0.5f..2.0f,
                steps = 2
            )
            
            Text(
                text = "${(settings.animationSpeed * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Transparency
        Column {
            Text(
                text = "Background Transparency",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Slider(
                value = settings.transparency,
                onValueChange = { onSettingChanged("transparency", it) },
                valueRange = 0f..1f
            )
            
            Text(
                text = "${(settings.transparency * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Data classes
data class CustomTheme(
    val name: String,
    val primaryColor: Color,
    val accentColor: Color,
    val wallpaper: ChatWallpaper? = null,
    val bubbleStyle: BubbleStyle = BubbleStyle("Classic", RoundedCornerShape(16.dp)),
    val font: FontFamily = FontFamily.Default
)

data class ColorTheme(
    val name: String,
    val primaryColor: Color,
    val accentColor: Color
)

data class ChatWallpaper(
    val name: String,
    val resourceName: String?,
    val type: WallpaperType
)

enum class WallpaperType {
    SOLID, GRADIENT, PATTERN, IMAGE
}

data class BubbleStyle(
    val name: String,
    val shape: RoundedCornerShape
)

data class EmojiPack(
    val name: String,
    val preview: String
)

data class AdvancedThemeSettings(
    val isDarkMode: Boolean = false,
    val animationSpeed: Float = 1.0f,
    val transparency: Float = 0.0f,
    val enableHapticFeedback: Boolean = true
)