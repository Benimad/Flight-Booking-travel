@file:OptIn(ExperimentalMaterial3Api::class)

package com.chatway.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.GroupCreationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupInfoScreen(
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit,
    viewModel: GroupCreationViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setGroupPhoto(it) }
    }
    
    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let { 
            // Convert bitmap to URI and save to temp file
            // viewModel.setGroupPhoto(tempUri)
        }
    }
    
    var showPhotoOptions by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            GroupInfoTopBar(
                groupName = uiState.groupName,
                canProceed = uiState.groupName.isNotBlank(),
                onNavigateBack = onNavigateBack,
                onNavigateNext = onNavigateNext
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Group photo section
            GroupPhotoSelector(
                groupPhoto = uiState.groupPhoto,
                groupName = uiState.groupName,
                onClick = { showPhotoOptions = true }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Group name input
            GroupNameInput(
                groupName = uiState.groupName,
                onGroupNameChange = viewModel::setGroupName,
                participantCount = uiState.selectedContacts.size
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Selected participants preview
            SelectedParticipants(
                participants = uiState.selectedContacts,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Privacy info
            PrivacyInfo()
        }
    }
    
    // Photo selection bottom sheet
    if (showPhotoOptions) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoOptions = false }
        ) {
            PhotoOptionsBottomSheet(
                onCameraClick = {
                    showPhotoOptions = false
                    cameraLauncher.launch(null)
                },
                onGalleryClick = {
                    showPhotoOptions = false
                    photoPickerLauncher.launch("image/*")
                },
                onRemoveClick = if (uiState.groupPhoto != null) {
                    {
                        showPhotoOptions = false
                        viewModel.setGroupPhoto(null)
                    }
                } else null
            )
        }
    }
}

@Composable
private fun GroupInfoTopBar(
    groupName: String,
    canProceed: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateNext: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "New group",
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
        actions = {
            TextButton(
                onClick = onNavigateNext,
                enabled = canProceed
            ) {
                Text(
                    text = "Create",
                    color = if (canProceed) Color.White else Color.White.copy(alpha = 0.5f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DeepIndigo
        )
    )
}

@Composable
private fun GroupPhotoSelector(
    groupPhoto: Uri?,
    groupName: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(120.dp)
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
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (groupPhoto != null) {
            AsyncImage(
                model = groupPhoto,
                contentDescription = "Group photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Overlay for edit button
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = 0.3f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change photo",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Add photo",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
                
                if (groupName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = groupName.take(2).uppercase(),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    
    Spacer(modifier = Modifier.height(12.dp))
    
    Text(
        text = "Add group photo",
        color = DeepIndigo,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun GroupNameInput(
    groupName: String,
    onGroupNameChange: (String) -> Unit,
    participantCount: Int
) {
    Column {
        OutlinedTextField(
            value = groupName,
            onValueChange = onGroupNameChange,
            placeholder = { 
                Text(
                    "Group name",
                    color = TextSecondaryLight
                ) 
            },
            trailingIcon = {
                Text(
                    text = "${groupName.length}/25",
                    color = TextSecondaryLight,
                    fontSize = 12.sp
                )
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DeepIndigo,
                unfocusedBorderColor = DividerLight,
                focusedTextColor = TextPrimaryLight,
                unfocusedTextColor = TextPrimaryLight,
                cursorColor = DeepIndigo
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Provide a group name for your $participantCount participants",
            color = TextSecondaryLight,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SelectedParticipants(
    participants: List<com.chatway.domain.model.Contact>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Participants",
                color = TextPrimaryLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = "${participants.size} selected",
                color = DeepIndigo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(participants.take(5)) { participant ->
                ParticipantAvatar(
                    name = participant.name,
                    isOnline = participant.isOnline
                )
            }
            
            if (participants.size > 5) {
                item {
                    ExtraParticipantsIndicator(
                        count = participants.size - 5
                    )
                }
            }
        }
    }
}

@Composable
private fun ParticipantAvatar(
    name: String,
    isOnline: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(48.dp)
    ) {
        Box {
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
                    text = name.first().uppercase(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (isOnline) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.BottomEnd)
                        .background(OnlineGreen, CircleShape)
                        .border(2.dp, BackgroundLight, CircleShape)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = name,
            color = TextPrimaryLight,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ExtraParticipantsIndicator(count: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(48.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = TextSecondaryLight.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+$count",
                color = TextSecondaryLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = "more",
            color = TextSecondaryLight,
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PrivacyInfo() {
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
                imageVector = Icons.Default.Lock,
                contentDescription = "Privacy",
                tint = DeepIndigo,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = "Your personal messages are end-to-end encrypted",
                color = TextSecondaryLight,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PhotoOptionsBottomSheet(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onRemoveClick: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            text = "Select photo",
            color = TextPrimaryLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Camera option
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCameraClick() }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Camera",
                tint = DeepIndigo,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = "Take photo",
                color = TextPrimaryLight,
                fontSize = 16.sp
            )
        }
        
        // Gallery option
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onGalleryClick() }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = "Gallery",
                tint = DeepIndigo,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = "Choose from gallery",
                color = TextPrimaryLight,
                fontSize = 16.sp
            )
        }
        
        // Remove option (if photo exists)
        onRemoveClick?.let { onClick ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = ErrorRed,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Text(
                    text = "Remove photo",
                    color = ErrorRed,
                    fontSize = 16.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}