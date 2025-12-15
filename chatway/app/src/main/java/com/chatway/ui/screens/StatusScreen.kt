package com.chatway.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.chatway.data.model.User
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.ChatsViewModel
import com.chatway.ui.components.ImagePickerSheet
import java.text.SimpleDateFormat
import java.util.*

data class StatusItem(
    val id: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String,
    val contentUrl: String,
    val contentType: String,
    val timestamp: Long,
    val isViewed: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusScreen(
    onNavigateBack: () -> Unit,
    viewModel: ChatsViewModel = viewModel()
) {
    var selectedStatus by remember { mutableStateOf<StatusItem?>(null) }
    var showImagePicker by remember { mutableStateOf(false) }
    var currentUserStatuses by remember { mutableStateOf<List<StatusItem>>(emptyList()) }
    var otherUsersStatuses by remember { mutableStateOf<List<StatusItem>>(emptyList()) }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Status",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { imageLauncher.launch("image/*") }) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Status",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepIndigo
                )
            )
        }
    ) { paddingValues ->
        if (selectedStatus != null) {
            StatusViewerScreen(
                status = selectedStatus!!,
                onNavigateBack = { selectedStatus = null }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.White)
            ) {
                if (currentUserStatuses.isNotEmpty()) {
                    item {
                        Text(
                            text = "My Status",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 16.dp
                            )
                        )
                    }

                    items(currentUserStatuses) { status ->
                        StatusItemCard(
                            status = status,
                            onClick = { selectedStatus = status }
                        )
                    }

                    item {
                        Divider(
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                }

                item {
                    Text(
                        text = "Recent Updates",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 16.dp
                        )
                    )
                }

                if (otherUsersStatuses.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No status updates yet",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    items(otherUsersStatuses) { status ->
                        StatusItemCard(
                            status = status,
                            onClick = { selectedStatus = status }
                        )
                    }
                }
            }
        }
    }

    if (showImagePicker) {
        ImagePickerSheet(
            onImageSelected = {
            },
            onDismiss = { showImagePicker = false },
            showSheet = showImagePicker
        )
    }
}

@Composable
private fun StatusItemCard(
    status: StatusItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    if (status.isViewed) Color.LightGray
                    else DeepIndigo.copy(alpha = 0.2f)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (status.userPhotoUrl.isNotEmpty()) {
                AsyncImage(
                    model = status.userPhotoUrl,
                    contentDescription = "User Photo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = status.userName.firstOrNull()?.uppercase() ?: "U",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!status.isViewed) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(WhatsAppGreen)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = status.userName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = formatStatusTime(status.timestamp),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        if (!status.isViewed) {
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = null,
                tint = WhatsAppGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusViewerScreen(
    status: StatusItem,
    onNavigateBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (status.contentType == "image") {
            AsyncImage(
                model = status.contentUrl,
                contentDescription = "Status",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.White
            )
        }

        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(WhatsAppGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = status.userName.firstOrNull()?.uppercase() ?: "U",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = status.userName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = formatStatusTime(status.timestamp),
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black.copy(alpha = 0.8f)
            )
        )
    }
}

private fun formatStatusTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60000 -> "now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> "${diff / 3600000}h ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}
