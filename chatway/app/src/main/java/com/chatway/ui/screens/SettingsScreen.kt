package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.SettingsViewModel

data class SettingItem(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val iconColor: Color,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToStorage: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onInviteFriends: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    val settingItems = listOf(
        SettingItem(
            icon = Icons.Default.Key,
            iconColor = AmberAccent,
            title = "Account",
            subtitle = "Security notifications, change number",
            onClick = onNavigateToAccount
        ),
        SettingItem(
            icon = Icons.Default.Chat,
            iconColor = DeepIndigo,
            title = "Chats",
            subtitle = "Theme, wallpapers, chat history",
            onClick = onNavigateToChat
        ),
        SettingItem(
            icon = Icons.Default.Notifications,
            iconColor = SoftCyan,
            title = "Notifications",
            subtitle = "Message, group & call tones",
            onClick = onNavigateToNotifications
        ),
        SettingItem(
            icon = Icons.Default.Storage,
            iconColor = MintGreen,
            title = "Storage and data",
            subtitle = "Network usage, auto-download",
            onClick = onNavigateToStorage
        ),
        SettingItem(
            icon = Icons.Default.Help,
            iconColor = IndigoLight,
            title = "Help",
            subtitle = "Help centre, contact us, privacy policy",
            onClick = onNavigateToHelp
        ),
        SettingItem(
            icon = Icons.Default.Share,
            iconColor = CoralAccent,
            title = "Invite a friend",
            subtitle = "Share ChatWay with your friends",
            onClick = onInviteFriends
        )
    )
    
    Scaffold(
        topBar = {
            SettingsTopAppBar(
                onNavigateBack = onNavigateBack
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
        ) {
            item {
                // Profile card section
                ProfileCard(
                    profilePhoto = uiState.profilePhoto,
                    name = uiState.name,
                    info = uiState.info,
                    onClick = onNavigateToProfile,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Settings items
            items(settingItems) { item ->
                SettingItemCard(
                    settingItem = item,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Dark/Light mode toggle
                DarkModeToggleCard(
                    isDarkMode = uiState.isDarkMode,
                    onToggle = { viewModel.toggleDarkMode() },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // App info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "from",
                        color = TextSecondaryLight,
                        fontSize = 12.sp
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(DeepIndigo, SoftCyan)
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "C",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Text(
                            text = "ChatWay",
                            color = DeepIndigo,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun SettingsTopAppBar(
    onNavigateBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DeepIndigo
        )
    )
}

@Composable
private fun ProfileCard(
    profilePhoto: String?,
    name: String,
    info: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile photo
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        ambientColor = DeepIndigo.copy(alpha = 0.2f),
                        spotColor = DeepIndigo.copy(alpha = 0.3f)
                    )
                    .background(
                        brush = if (profilePhoto == null) {
                            Brush.linearGradient(
                                colors = listOf(IndigoLight, SoftCyan)
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.Transparent)
                            )
                        },
                        shape = CircleShape
                    )
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (profilePhoto != null) {
                    AsyncImage(
                        model = profilePhoto,
                        contentDescription = "Profile photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = name.take(2).uppercase(),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    color = TextPrimaryLight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = info,
                    color = TextSecondaryLight,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }
            
            Icon(
                imageVector = Icons.Default.QrCode,
                contentDescription = "QR Code",
                tint = DeepIndigo,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SettingItemCard(
    settingItem: SettingItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { settingItem.onClick() },
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = settingItem.iconColor.copy(alpha = 0.1f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = settingItem.icon,
                    contentDescription = null,
                    tint = settingItem.iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = settingItem.title,
                    color = TextPrimaryLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(2.dp))
                
                Text(
                    text = settingItem.subtitle,
                    color = TextSecondaryLight,
                    fontSize = 12.sp
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = TextSecondaryLight,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DarkModeToggleCard(
    isDarkMode: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isDarkMode) SoftCyan.copy(alpha = 0.1f) else AmberAccent.copy(alpha = 0.1f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = isDarkMode,
                    transitionSpec = {
                        scaleIn() + fadeIn() with scaleOut() + fadeOut()
                    }
                ) { darkMode ->
                    Icon(
                        imageVector = if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                        contentDescription = null,
                        tint = if (darkMode) SoftCyan else AmberAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Theme",
                    color = TextPrimaryLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(2.dp))
                
                AnimatedContent(
                    targetState = isDarkMode,
                    transitionSpec = {
                        slideInVertically { it } + fadeIn() with
                        slideOutVertically { -it } + fadeOut()
                    }
                ) { darkMode ->
                    Text(
                        text = if (darkMode) "Dark mode is enabled" else "Light mode is enabled",
                        color = TextSecondaryLight,
                        fontSize = 12.sp
                    )
                }
            }
            
            // Custom toggle switch
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(26.dp)
                    .background(
                        color = if (isDarkMode) DeepIndigo else DividerLight,
                        shape = RoundedCornerShape(13.dp)
                    )
                    .clickable { onToggle() },
                contentAlignment = if (isDarkMode) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .padding(2.dp)
                        .background(
                            color = Color.White,
                            shape = CircleShape
                        )
                        .shadow(
                            elevation = 2.dp,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}