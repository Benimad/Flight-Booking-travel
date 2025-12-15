package com.chatway.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showEditInfoDialog by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }
    
    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.updateProfilePhoto(it) }
    }
    
    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let { viewModel.updateProfilePhotoFromBitmap(it) }
    }
    
    Scaffold(
        topBar = {
            ProfileTopAppBar(
                onNavigateBack = onNavigateBack,
                onNavigateToSettings = onNavigateToSettings
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(40.dp))
                
                // Profile photo section with edit button
                Box(
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = DeepIndigo.copy(alpha = 0.3f),
                                spotColor = DeepIndigo.copy(alpha = 0.5f)
                            )
                            .background(
                                brush = if (uiState.profilePhoto == null) {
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
                            .clip(CircleShape)
                            .clickable { showPhotoOptions = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.profilePhoto != null) {
                            AsyncImage(
                                model = uiState.profilePhoto,
                                contentDescription = "Profile photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = uiState.name.take(2).uppercase(),
                                color = Color.White,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    // Electric blue camera edit button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(
                                elevation = 4.dp,
                                shape = CircleShape,
                                ambientColor = ElectricBlue.copy(alpha = 0.3f),
                                spotColor = ElectricBlue.copy(alpha = 0.5f)
                            )
                            .background(
                                brush = ChatwayGradients.FABGradient,
                                shape = CircleShape
                            )
                            .clickable { showPhotoOptions = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Edit photo",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
            
            // Profile info cards
            item {
                ProfileInfoCard(
                    icon = Icons.Default.Person,
                    iconColor = IndigoLight,
                    label = "Nama",
                    value = uiState.name,
                    subtitle = "WEB DESIGNER / DEVELOPER",
                    onEdit = { showEditNameDialog = true }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                ProfileInfoCard(
                    icon = Icons.Default.Info,
                    iconColor = SoftCyan,
                    label = "Info",
                    value = uiState.info,
                    onEdit = { showEditInfoDialog = true }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                ProfileInfoCard(
                    icon = Icons.Default.Call,
                    iconColor = MintGreen,
                    label = "Telepon",
                    value = uiState.phoneNumber,
                    isEditable = false
                )
                
                Spacer(modifier = Modifier.height(32.dp))
            }
            
            // Logout button
            item {
                Button(
                    onClick = {
                        viewModel.logout()
                        onLogout()
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(2.dp, CoralAccent)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = CoralAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Logout",
                            color = CoralAccent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
    
    // Photo selection bottom sheet
    if (showPhotoOptions) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoOptions = false },
            containerColor = SurfaceLight,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(
                            color = DividerLight,
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }
        ) {
            ProfilePhotoOptionsBottomSheet(
                onCameraClick = {
                    showPhotoOptions = false
                    cameraLauncher.launch(null)
                },
                onGalleryClick = {
                    showPhotoOptions = false
                    photoPickerLauncher.launch("image/*")
                },
                onRemoveClick = if (uiState.profilePhoto != null) {
                    {
                        showPhotoOptions = false
                        viewModel.removeProfilePhoto()
                    }
                } else null
            )
        }
    }
    
    // Edit name dialog
    if (showEditNameDialog) {
        EditProfileDialog(
            title = "Edit Name",
            currentValue = uiState.name,
            placeholder = "Enter your name",
            maxLength = 30,
            onConfirm = { newName ->
                viewModel.updateName(newName)
                showEditNameDialog = false
            },
            onDismiss = { showEditNameDialog = false }
        )
    }
    
    // Edit info dialog
    if (showEditInfoDialog) {
        EditProfileDialog(
            title = "Edit Info",
            currentValue = uiState.info,
            placeholder = "Enter your info",
            maxLength = 139,
            onConfirm = { newInfo ->
                viewModel.updateInfo(newInfo)
                showEditInfoDialog = false
            },
            onDismiss = { showEditInfoDialog = false }
        )
    }
}

@Composable
private fun ProfileTopAppBar(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = ChatwayGradients.TopBarGradient
                )
        ) {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                            Text(
                                text = "C",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Account",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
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
private fun ProfileInfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    subtitle: String? = null,
    isEditable: Boolean = true,
    onEdit: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = iconColor.copy(alpha = 0.1f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    color = TextSecondaryLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = value,
                    color = TextPrimaryLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = TextSecondaryLight,
                        fontSize = 12.sp
                    )
                }
            }
            
            if (isEditable && onEdit != null) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = TextSecondaryLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilePhotoOptionsBottomSheet(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Profile Photo",
            color = TextPrimaryLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        PhotoOptionItem(
            icon = Icons.Default.CameraAlt,
            text = "Camera",
            onClick = onCameraClick
        )
        
        PhotoOptionItem(
            icon = Icons.Default.Image,
            text = "Gallery",
            onClick = onGalleryClick
        )
        
        if (onRemoveClick != null) {
            PhotoOptionItem(
                icon = Icons.Default.Delete,
                text = "Remove Photo",
                textColor = CoralAccent,
                onClick = onRemoveClick
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PhotoOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    textColor: Color = TextPrimaryLight,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = text,
            color = textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EditProfileDialog(
    title: String,
    currentValue: String,
    placeholder: String,
    maxLength: Int,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var textValue by remember { mutableStateOf(currentValue) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceLight,
        title = {
            Text(
                text = title,
                color = TextPrimaryLight,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { if (it.length <= maxLength) textValue = it },
                    placeholder = {
                        Text(
                            text = placeholder,
                            color = TextSecondaryLight
                        )
                    },
                    singleLine = title != "Edit Info",
                    maxLines = if (title == "Edit Info") 3 else 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepIndigo,
                        focusedLabelColor = DeepIndigo,
                        cursorColor = DeepIndigo
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "${textValue.length}/$maxLength",
                    color = TextSecondaryLight,
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(textValue) },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = DeepIndigo
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = TextSecondaryLight
                )
            ) {
                Text("Cancel")
            }
        }
    )
}