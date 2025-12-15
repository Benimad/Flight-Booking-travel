package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ARLocationScreen(
    onNavigateBack: () -> Unit,
    viewModel: ARLocationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    
    LaunchedEffect(Unit) {
        viewModel.startLocationTracking()
        viewModel.loadNearbyFriends()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Camera Preview Background (simulated)
        CameraPreviewSimulation()
        
        // AR Overlay
        AROverlay(
            friends = uiState.nearbyFriends,
            userLocation = uiState.currentLocation,
            compassDirection = uiState.compassDirection,
            onFriendClick = { friend ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.selectFriend(friend)
            }
        )
        
        // Top Controls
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
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            },
            title = {
                Text(
                    text = "AR Location",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            },
            actions = {
                IconButton(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.toggleARMode()
                    }
                ) {
                    Icon(
                        if (uiState.isARMode) Icons.Default.ViewInAr else Icons.Default.Map,
                        contentDescription = "Toggle View",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent
            )
        )
        
        // Bottom Controls
        BottomLocationControls(
            selectedFriend = uiState.selectedFriend,
            isSharing = uiState.isSharingLocation,
            onToggleSharing = { 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.toggleLocationSharing() 
            },
            onNavigateToFriend = { friend ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.navigateToFriend(friend)
            },
            onSendLocation = { friend ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.sendLocationMessage(friend)
            }
        )
        
        // Compass
        CompassWidget(
            direction = uiState.compassDirection,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
        
        // Distance Radar
        DistanceRadar(
            friends = uiState.nearbyFriends,
            userLocation = uiState.currentLocation,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )
    }
}

@Composable
fun CameraPreviewSimulation() {
    // Simulated camera background with gradient
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E),
                        Color(0xFF0F3460)
                    )
                )
            )
    ) {
        // Simulated camera noise/texture
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            repeat(200) {
                val x = (0..size.width.toInt()).random().toFloat()
                val y = (0..size.height.toInt()).random().toFloat()
                drawCircle(
                    color = Color.White.copy(alpha = 0.1f),
                    radius = (1..3).random().toFloat(),
                    center = androidx.compose.ui.geometry.Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun AROverlay(
    friends: List<NearbyFriend>,
    userLocation: Location?,
    compassDirection: Float,
    onFriendClick: (NearbyFriend) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        friends.forEach { friend ->
            if (userLocation != null) {
                val (x, y) = calculateARPosition(
                    userLocation = userLocation,
                    friendLocation = friend.location,
                    compassDirection = compassDirection,
                    screenSize = LocalConfiguration.current.let { 
                        androidx.compose.ui.geometry.Size(
                            it.screenWidthDp.toFloat(), 
                            it.screenHeightDp.toFloat()
                        ) 
                    }
                )
                
                ARFriendMarker(
                    friend = friend,
                    modifier = Modifier
                        .offset(x.dp, y.dp)
                        .clickable { onFriendClick(friend) }
                )
            }
        }
    }
}

@Composable
fun ARFriendMarker(
    friend: NearbyFriend,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ar_marker_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "marker_scale"
    )
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.scale(scale)
    ) {
        // Friend avatar with glow effect
        Box {
            // Glow effect
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Cyan.copy(alpha = 0.6f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
            
            // Avatar
            Card(
                modifier = Modifier
                    .size(50.dp)
                    .align(Alignment.Center),
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Simulated avatar
                    Icon(
                        Icons.Default.Person,
                        contentDescription = friend.name,
                        tint = Color.Gray,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Friend info card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color.Black.copy(alpha = 0.7f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = friend.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                
                Text(
                    text = "${friend.distance.toInt()}m away",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Cyan
                )
                
                if (friend.isMoving) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.DirectionsWalk,
                            contentDescription = "Moving",
                            tint = Color.Green,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Moving",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Green
                        )
                    }
                }
            }
        }
        
        // Direction arrow
        Icon(
            Icons.Default.KeyboardArrowDown,
            contentDescription = "Direction",
            tint = Color.Cyan,
            modifier = Modifier
                .size(24.dp)
                .rotate(calculateDirectionArrow(friend.bearing))
        )
    }
}

@Composable
fun BottomLocationControls(
    selectedFriend: NearbyFriend?,
    isSharing: Boolean,
    onToggleSharing: () -> Unit,
    onNavigateToFriend: (NearbyFriend) -> Unit,
    onSendLocation: (NearbyFriend) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Selected friend card
        selectedFriend?.let { friend ->
            SelectedFriendCard(
                friend = friend,
                onNavigateClick = { onNavigateToFriend(friend) },
                onSendLocationClick = { onSendLocation(friend) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Control buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Share location toggle
            FloatingActionButton(
                onClick = onToggleSharing,
                containerColor = if (isSharing) Color.Red else WhatsAppGreen,
                contentColor = Color.White
            ) {
                Icon(
                    if (isSharing) Icons.Default.LocationOff else Icons.Default.MyLocation,
                    contentDescription = if (isSharing) "Stop Sharing" else "Share Location"
                )
            }
            
            // Refresh friends
            FloatingActionButton(
                onClick = { /* Refresh */ },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Refresh"
                )
            }
            
            // Settings
            FloatingActionButton(
                onClick = { /* Settings */ },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            }
        }
    }
}

@Composable
fun SelectedFriendCard(
    friend: NearbyFriend,
    onNavigateClick: () -> Unit,
    onSendLocationClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(WhatsAppGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = friend.name,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Friend info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friend.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                
                Text(
                    text = "${friend.distance.toInt()}m away • ${friend.bearing.toInt()}°",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                
                if (friend.lastSeen.isNotEmpty()) {
                    Text(
                        text = "Last seen: ${friend.lastSeen}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
            
            // Action buttons
            Column {
                IconButton(
                    onClick = onNavigateClick
                ) {
                    Icon(
                        Icons.Default.Navigation,
                        contentDescription = "Navigate",
                        tint = Color.Cyan
                    )
                }
                
                IconButton(
                    onClick = onSendLocationClick
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send Location",
                        tint = WhatsAppGreen
                    )
                }
            }
        }
    }
}

@Composable
fun CompassWidget(
    direction: Float,
    modifier: Modifier = Modifier
) {
    val animatedDirection by animateFloatAsState(
        targetValue = direction,
        animationSpec = tween(500),
        label = "compass_direction"
    )
    
    Card(
        modifier = modifier.size(80.dp),
        shape = CircleShape,
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.7f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
                val radius = size.minDimension / 2 * 0.8f
                
                // Draw compass circle
                drawCircle(
                    color = Color.White.copy(alpha = 0.3f),
                    radius = radius,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )
                
                // Draw north indicator
                val northAngle = -animatedDirection * PI / 180
                val northX = center.x + cos(northAngle).toFloat() * radius * 0.7f
                val northY = center.y + sin(northAngle).toFloat() * radius * 0.7f
                
                drawLine(
                    color = Color.Red,
                    start = center,
                    end = androidx.compose.ui.geometry.Offset(northX, northY),
                    strokeWidth = 3.dp.toPx()
                )
            }
            
            Text(
                text = "N",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                ),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun DistanceRadar(
    friends: List<NearbyFriend>,
    userLocation: Location?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.size(120.dp),
        shape = CircleShape,
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.7f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
                val maxRadius = size.minDimension / 2 * 0.9f
                
                // Draw radar circles
                repeat(3) { ring ->
                    val radius = maxRadius * (ring + 1) / 3
                    drawCircle(
                        color = Color.Green.copy(alpha = 0.3f),
                        radius = radius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )
                }
                
                // Draw friends as dots
                friends.forEach { friend ->
                    val normalizedDistance = (friend.distance / 1000f).coerceAtMost(1f) // Max 1km
                    val dotRadius = maxRadius * normalizedDistance
                    val angle = friend.bearing * PI / 180
                    
                    val dotX = center.x + cos(angle).toFloat() * dotRadius
                    val dotY = center.y + sin(angle).toFloat() * dotRadius
                    
                    drawCircle(
                        color = if (friend.isOnline) Color.Green else Color.Gray,
                        radius = 4.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(dotX, dotY)
                    )
                }
                
                // Draw user at center
                drawCircle(
                    color = Color.Cyan,
                    radius = 6.dp.toPx(),
                    center = center
                )
            }
            
            Text(
                text = "${friends.size}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
        }
    }
}

// Helper functions
private fun calculateARPosition(
    userLocation: Location,
    friendLocation: Location,
    compassDirection: Float,
    screenSize: androidx.compose.ui.geometry.Size
): Pair<Float, Float> {
    // Simplified AR positioning calculation
    val bearing = calculateBearing(userLocation, friendLocation)
    val adjustedBearing = bearing - compassDirection
    
    val centerX = screenSize.width / 2
    val centerY = screenSize.height / 2
    
    val distance = calculateDistance(userLocation, friendLocation)
    val normalizedDistance = (distance / 1000f).coerceAtMost(1f) // Max 1km
    
    val x = centerX + cos(adjustedBearing * PI / 180).toFloat() * 100 * normalizedDistance
    val y = centerY + sin(adjustedBearing * PI / 180).toFloat() * 100 * normalizedDistance
    
    return Pair(x, y)
}

private fun calculateBearing(from: Location, to: Location): Float {
    // Simplified bearing calculation
    val deltaLng = to.longitude - from.longitude
    val deltaLat = to.latitude - from.latitude
    return atan2(deltaLng, deltaLat).toFloat() * 180 / PI.toFloat()
}

private fun calculateDistance(from: Location, to: Location): Float {
    // Simplified distance calculation (Haversine formula)
    val earthRadius = 6371000f // meters
    val dLat = (to.latitude - from.latitude) * PI / 180
    val dLng = (to.longitude - from.longitude) * PI / 180
    
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(from.latitude * PI / 180) * cos(to.latitude * PI / 180) *
            sin(dLng / 2) * sin(dLng / 2)
    
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (earthRadius * c).toFloat()
}

private fun calculateDirectionArrow(bearing: Float): Float {
    return bearing + 180f // Adjust for arrow pointing down
}

