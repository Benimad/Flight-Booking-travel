@file:OptIn(ExperimentalMaterial3Api::class)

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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chatway.data.model.CallHistoryItem
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.CallsViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallsScreen(
    onMakeCall: (String, Boolean) -> Unit, // contactId, isVideo
    onNavigateToChat: (String) -> Unit,
    viewModel: CallsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            CallsTopAppBar(
                searchQuery = searchQuery,
                isSearchActive = isSearchActive,
                onSearchQueryChange = { searchQuery = it },
                onSearchToggle = { isSearchActive = !isSearchActive },
                onClearRecents = { viewModel.clearCallHistory() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Navigate to contacts to make new call */ },
                containerColor = DeepIndigo,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.background(
                    brush = ChatwayGradients.FABGradient,
                    shape = CircleShape
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Call"
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Recent calls header
            item {
                Text(
                    text = "Recent",
                    color = TextPrimaryLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            
            // Filter call history based on search
            val filteredCalls = if (searchQuery.isBlank()) {
                uiState.callHistory
            } else {
                uiState.callHistory.filter { 
                    it.contactName.contains(searchQuery, ignoreCase = true)
                }
            }
            
            if (filteredCalls.isEmpty()) {
                item {
                    EmptyCallsState(
                        isSearching = searchQuery.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            } else {
                items(filteredCalls) { call ->
                    CallHistoryItemCard(
                        callItem = call,
                        onCallBack = { isVideo ->
                            onMakeCall(call.contactId, isVideo)
                        },
                        onNavigateToChat = {
                            onNavigateToChat(call.contactId)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CallsTopAppBar(
    searchQuery: String,
    isSearchActive: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSearchToggle: () -> Unit,
    onClearRecents: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = ChatwayGradients.TopBarGradient)
        ) {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    "Search calls...",
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = {
                                    onSearchToggle()
                                    onSearchQueryChange("")
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close search",
                                        tint = Color.White
                                    )
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White.copy(alpha = 0.3f),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(SoftCyan, MintGreen)
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Calls",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Calls",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                actions = {
                    if (!isSearchActive) {
                        IconButton(onClick = onSearchToggle) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = onClearRecents) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear recents",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun CallHistoryItemCard(
    callItem: CallHistoryItem,
    onCallBack: (Boolean) -> Unit,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onNavigateToChat,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Contact avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(IndigoLight, SoftCyan)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = callItem.contactName.first().uppercase(),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Call info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = callItem.contactName,
                        color = TextPrimaryLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Call direction icon
                    Icon(
                        imageVector = when {
                            callItem.isMissed -> Icons.Default.CallReceived
                            callItem.isIncoming -> Icons.Default.CallReceived
                            else -> Icons.Default.CallMade
                        },
                        contentDescription = "Call direction",
                        tint = when {
                            callItem.isMissed -> ErrorRed
                            callItem.isIncoming -> OnlineGreen
                            else -> TextSecondaryLight
                        },
                        modifier = Modifier
                            .size(16.dp)
                            .then(
                                if (!callItem.isIncoming && !callItem.isMissed)
                                    Modifier.rotate(135f)
                                else Modifier
                            )
                    )
                    
                    Spacer(modifier = Modifier.width(6.dp))
                    
                    // Call type and time
                    Text(
                        text = buildString {
                            when {
                                callItem.isMissed -> append("Missed ")
                                callItem.isIncoming -> append("Incoming ")
                                else -> append("Outgoing ")
                            }
                            if (callItem.isVideo) append("video call") else append("call")
                            append(" • ${formatCallTime(callItem.timestamp)}")
                        },
                        color = if (callItem.isMissed) ErrorRed else TextSecondaryLight,
                        fontSize = 14.sp
                    )
                }
                
                if (callItem.duration > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatDuration(callItem.duration),
                        color = TextSecondaryLight,
                        fontSize = 12.sp
                    )
                }
            }
            
            // Call action buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Video call button
                IconButton(
                    onClick = { onCallBack(true) },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = DeepIndigo.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = "Video call",
                        tint = DeepIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                // Audio call button
                IconButton(
                    onClick = { onCallBack(false) },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = OnlineGreen.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Audio call",
                        tint = OnlineGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCallsState(
    isSearching: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = IndigoLight.copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSearching) Icons.Default.SearchOff else Icons.Default.CallEnd,
                contentDescription = null,
                tint = TextSecondaryLight,
                modifier = Modifier.size(40.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = if (isSearching) "No calls found" else "No recent calls",
            color = TextPrimaryLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = if (isSearching) 
                "Try adjusting your search terms" 
            else 
                "Your call history will appear here",
            color = TextSecondaryLight,
            fontSize = 14.sp
        )
    }
}

private fun formatCallTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val calendar = Calendar.getInstance()
    val callCalendar = Calendar.getInstance().apply { timeInMillis = timestamp }
    
    return when {
        diff < 24 * 60 * 60 * 1000L -> { // Less than 24 hours
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
        calendar.get(Calendar.YEAR) == callCalendar.get(Calendar.YEAR) -> {
            SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
        }
        else -> {
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
        }
    }
}

private fun formatDuration(durationMillis: Long): String {
    val seconds = durationMillis / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    
    return when {
        hours > 0 -> String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60)
        else -> String.format("%02d:%02d", minutes, seconds % 60)
    }
}