@file:OptIn(ExperimentalMaterial3Api::class)

package com.chatway.ui.screens

import android.net.Uri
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.chatway.domain.model.Contact
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.GroupCreationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupPreviewScreen(
    onNavigateBack: () -> Unit,
    onCreateGroup: () -> Unit,
    viewModel: GroupCreationViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            GroupPreviewTopBar(
                onNavigateBack = onNavigateBack,
                onCreateGroup = {
                    viewModel.createGroup()
                    onCreateGroup()
                },
                isCreating = uiState.isCreating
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
                // Group preview card
                GroupPreviewCard(
                    groupName = uiState.groupName,
                    groupPhoto = uiState.groupPhoto,
                    participantCount = uiState.selectedContacts.size,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            item {
                // Participants header
                Text(
                    text = "Participants (${uiState.selectedContacts.size})",
                    color = TextPrimaryLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            
            // Participants list
            items(uiState.selectedContacts) { participant ->
                ParticipantPreviewItem(
                    contact = participant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Group features info
                GroupFeaturesInfo(
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
    
    // Show loading overlay when creating group
    if (uiState.isCreating) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(enabled = false) { },
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = DeepIndigo,
                        modifier = Modifier.size(48.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Creating group...",
                        color = TextPrimaryLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupPreviewTopBar(
    onNavigateBack: () -> Unit,
    onCreateGroup: () -> Unit,
    isCreating: Boolean
) {
    TopAppBar(
        title = {
            Text(
                text = "Group preview",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onNavigateBack,
                enabled = !isCreating
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isCreating) Color.White.copy(alpha = 0.5f) else Color.White
                )
            }
        },
        actions = {
            Button(
                onClick = onCreateGroup,
                enabled = !isCreating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCreating) Color.White.copy(alpha = 0.3f) else Color.White,
                    contentColor = if (isCreating) DeepIndigo.copy(alpha = 0.5f) else DeepIndigo
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        color = DeepIndigo.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Create",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DeepIndigo
        )
    )
}

@Composable
private fun GroupPreviewCard(
    groupName: String,
    groupPhoto: Uri?,
    participantCount: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Group avatar
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        brush = if (groupPhoto == null) {
                            Brush.linearGradient(
                                colors = listOf(IndigoLight, SoftCyan)
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.Transparent)
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (groupPhoto != null) {
                    AsyncImage(
                        model = groupPhoto,
                        contentDescription = "Group photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = groupName.take(2).uppercase(),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Group name
            Text(
                text = groupName,
                color = TextPrimaryLight,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Participant count
            Text(
                text = "$participantCount participants",
                color = TextSecondaryLight,
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Group creation info
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = null,
                    tint = DeepIndigo,
                    modifier = Modifier.size(16.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = "Created by you",
                    color = DeepIndigo,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ParticipantPreviewItem(
    contact: Contact,
    modifier: Modifier = Modifier
) {
    Card(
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
            // Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(IndigoLight, SoftCyan)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.name.first().uppercase(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Contact info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = contact.name,
                    color = TextPrimaryLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Text(
                    text = contact.status ?: "Available",
                    color = TextSecondaryLight,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // Admin badge (for the creator)
            Text(
                text = "Admin",
                color = DeepIndigo,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .background(
                        color = IndigoLight.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun GroupFeaturesInfo(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Group features",
            color = TextPrimaryLight,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        val features = listOf(
            Pair(Icons.Default.Lock, "End-to-end encrypted messages"),
            Pair(Icons.Default.Notifications, "Group notifications and mentions"),
            Pair(Icons.Default.Share, "Media and file sharing"),
            Pair(Icons.Default.VideoCall, "Voice and video calling")
        )
        
        features.forEach { (icon, description) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeepIndigo,
                    modifier = Modifier.size(20.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = description,
                    color = TextSecondaryLight,
                    fontSize = 14.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Privacy notice
        Card(
            colors = CardDefaults.cardColors(
                containerColor = IndigoLight.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info",
                    tint = DeepIndigo,
                    modifier = Modifier.size(20.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Privacy Notice",
                        color = DeepIndigo,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Text(
                        text = "Only members of this group can see the group and its messages. You can change group privacy settings later.",
                        color = TextSecondaryLight,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}