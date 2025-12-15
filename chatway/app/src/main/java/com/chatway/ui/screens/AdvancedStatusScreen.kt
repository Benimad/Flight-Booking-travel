package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chatway.ui.components.*
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.*
import com.chatway.utils.*
import kotlin.math.*
import androidx.compose.foundation.ExperimentalFoundationApi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedStatusScreen(
    onNavigateBack: () -> Unit,
    onCreateStatus: () -> Unit,
    viewModel: AdvancedStatusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    
    LaunchedEffect(Unit) {
        viewModel.loadStatuses()
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header with gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF667eea),
                            Color(0xFF764ba2)
                        )
                    )
                )
        ) {
            // Header content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                    
                    Text(
                        text = "Status Pro",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    
                    IconButton(
                        onClick = { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            /* Settings */ 
                        }
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // My Status Card
                MyStatusCard(
                    myStatus = uiState.myStatus,
                    onCreateClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCreateStatus() 
                    },
                    onViewClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.viewMyStatus() 
                    }
                )
            }
        }
        
        // Status Categories
        StatusCategories(
            selectedCategory = uiState.selectedCategory,
            onCategorySelected = { category ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.selectCategory(category)
            }
        )
        
        // Status List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.filteredStatuses) { status ->
                AdvancedStatusItem(
                    status = status,
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.viewStatus(status) 
                    },
                    onLongClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.showStatusOptions(status) 
                    }
                )
            }
        }
    }
    
    // Status Viewer
    if (uiState.viewingStatus != null) {
        StatusViewer(
            status = uiState.viewingStatus!!,
            onDismiss = { viewModel.closeStatusViewer() },
            onNext = { viewModel.nextStatus() },
            onPrevious = { viewModel.previousStatus() },
            onReact = { reaction -> 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.reactToStatus(reaction) 
            }
        )
    }
    
    // Create Status FAB
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        FloatingActionButton(
            onClick = { 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCreateStatus() 
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = Color(0xFF667eea),
            contentColor = Color.White
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Create Status"
            )
        }
    }
}

@Composable
fun MyStatusCard(
    myStatus: MyStatus?,
    onCreateClick: () -> Unit,
    onViewClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (myStatus != null) onViewClick() else onCreateClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status ring with progress
            Box {
                if (myStatus != null) {
                    // Progress ring
                    Canvas(
                        modifier = Modifier.size(60.dp)
                    ) {
                        val strokeWidth = 4.dp.toPx()
                        val radius = (size.minDimension - strokeWidth) / 2
                        
                        // Background ring
                        drawCircle(
                            color = Color.White.copy(alpha = 0.3f),
                            radius = radius,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
                        )
                        
                        // Progress ring
                        val sweepAngle = 360f * myStatus.viewProgress
                        drawArc(
                            color = Color.White,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = strokeWidth,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }
                }
                
                // Avatar
                AsyncImage(
                    model = myStatus?.avatarUrl ?: "default_avatar",
                    contentDescription = "My Avatar",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.Center),
                    contentScale = ContentScale.Crop
                )
                
                // Add icon for new status
                if (myStatus == null) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(WhatsAppGreen, CircleShape)
                            .align(Alignment.BottomEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Status",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Status info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (myStatus != null) "My Status" else "Add Status",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                
                Text(
                    text = if (myStatus != null) {
                        "${myStatus.viewCount} views • ${myStatus.timeAgo}"
                    } else {
                        "Tap to add status update"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            
            // Analytics icon
            if (myStatus != null) {
                IconButton(
                    onClick = { /* Show analytics */ }
                ) {
                    Icon(
                        Icons.Default.Analytics,
                        contentDescription = "Analytics",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun StatusCategories(
    selectedCategory: StatusCategory,
    onCategorySelected: (StatusCategory) -> Unit
) {
    val categories = listOf(
        StatusCategory.ALL,
        StatusCategory.RECENT,
        StatusCategory.VIEWED,
        StatusCategory.CLOSE_FRIENDS,
        StatusCategory.MUTED
    )
    
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            FilterChip(
                onClick = { onCategorySelected(category) },
                label = {
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                selected = selectedCategory == category,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF667eea),
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AdvancedStatusItem(
    status: AdvancedStatus,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status preview with ring
            Box {
                // Status ring
                Canvas(
                    modifier = Modifier.size(60.dp)
                ) {
                    val strokeWidth = 3.dp.toPx()
                    val radius = (size.minDimension - strokeWidth) / 2
                    
                    // Background ring
                    drawCircle(
                        color = if (status.isViewed) Color.Gray.copy(alpha = 0.3f) 
                               else Color(0xFF25D366).copy(alpha = 0.3f),
                        radius = radius,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
                    )
                    
                    // Progress ring for multiple statuses
                    if (status.statusCount > 1) {
                        val segmentAngle = 360f / status.statusCount
                        repeat(status.statusCount) { index ->
                            val startAngle = -90f + (index * segmentAngle)
                            val color = if (index < status.viewedCount) {
                                Color.Gray
                            } else {
                                Color(0xFF25D366)
                            }
                            
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = segmentAngle - 2f, // Small gap between segments
                                useCenter = false,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = strokeWidth,
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                            )
                        }
                    } else {
                        // Single status ring
                        drawCircle(
                            color = if (status.isViewed) Color.Gray else Color(0xFF25D366),
                            radius = radius,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
                        )
                    }
                }
                
                // Avatar with status preview
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.Center)
                ) {
                    AsyncImage(
                        model = status.avatarUrl,
                        contentDescription = status.userName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    // Status type indicator
                    when (status.type) {
                        StatusType.VIDEO -> {
                            Icon(
                                Icons.Default.PlayCircle,
                                contentDescription = "Video",
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(20.dp)
                            )
                        }
                        StatusType.AUDIO -> {
                            Icon(
                                Icons.Default.VolumeUp,
                                contentDescription = "Audio",
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(16.dp)
                            )
                        }
                        else -> {}
                    }
                }
                
                // Online indicator
                if (status.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color(0xFF25D366), CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Status info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = status.userName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    
                    Text(
                        text = status.timeAgo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Status preview text or media indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (status.type) {
                        StatusType.TEXT -> {
                            Text(
                                text = status.preview,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        StatusType.IMAGE -> {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = "Image",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Photo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusType.VIDEO -> {
                            Icon(
                                Icons.Default.Videocam,
                                contentDescription = "Video",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Video",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusType.AUDIO -> {
                            Icon(
                                Icons.Default.VolumeUp,
                                contentDescription = "Audio",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Voice Status",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    // Status count indicator
                    if (status.statusCount > 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = Color(0xFF25D366),
                            contentColor = Color.White
                        ) {
                            Text(
                                text = status.statusCount.toString(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                
                // Reactions preview
                if (status.reactions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(status.reactions.take(3)) { reaction ->
                            Text(
                                text = reaction.emoji,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        
                        if (status.reactions.size > 3) {
                            item {
                                Text(
                                    text = "+${status.reactions.size - 3}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            
            // Status options
            IconButton(
                onClick = { /* Show options */ }
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "Options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StatusViewer(
    status: AdvancedStatus,
    onDismiss: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onReact: (String) -> Unit
) {
    var showReactions by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onDismiss() }
    ) {
        // Status content
        when (status.type) {
            StatusType.IMAGE -> {
                AsyncImage(
                    model = status.mediaUrl,
                    contentDescription = "Status Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            StatusType.VIDEO -> {
                // Video player would go here
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PlayCircle,
                        contentDescription = "Play Video",
                        tint = Color.White,
                        modifier = Modifier.size(80.dp)
                    )
                }
            }
            StatusType.TEXT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF667eea),
                                    Color(0xFF764ba2)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = status.content,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        ),
                        modifier = Modifier.padding(32.dp)
                    )
                }
            }
            StatusType.AUDIO -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.VolumeUp,
                            contentDescription = "Audio Status",
                            tint = Color.White,
                            modifier = Modifier.size(80.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Voice Status",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
        
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .statusBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Progress indicators
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(status.statusCount) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index <= status.currentIndex) Color.White 
                                else Color.White.copy(alpha = 0.3f),
                                RoundedCornerShape(1.dp)
                            )
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            IconButton(
                onClick = onDismiss
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
        }
        
        // User info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = status.avatarUrl,
                contentDescription = status.userName,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = status.userName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                
                Text(
                    text = status.timeAgo,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        
        // Bottom controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // React button
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showReactions = true 
                }
            ) {
                Icon(
                    Icons.Default.FavoriteBorder,
                    contentDescription = "React",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            // Reply button
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    /* Reply to status */ 
                }
            ) {
                Icon(
                    Icons.Default.Reply,
                    contentDescription = "Reply",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            // Share button
            IconButton(
                onClick = { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    /* Share status */ 
                }
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = "Share",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        
        // Reaction picker
        if (showReactions) {
            ReactionPicker(
                onReactionSelected = { reaction ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onReact(reaction)
                    showReactions = false
                },
                onDismiss = { showReactions = false },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
fun ReactionPicker(
    onReactionSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reactions = listOf("❤️", "😂", "😮", "😢", "😡", "👍", "👎", "🔥")
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.8f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        LazyRow(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items(reactions) { reaction ->
                Text(
                    text = reaction,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier
                        .clickable { onReactionSelected(reaction) }
                        .padding(8.dp)
                )
            }
        }
    }
}

