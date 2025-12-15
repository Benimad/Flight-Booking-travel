@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)

package com.chatway.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.chatway.domain.model.Conversation
import com.chatway.ui.components.*
import com.chatway.ui.theme.*
import com.chatway.ui.viewmodel.ChatsViewModel
import com.chatway.ui.viewmodel.ChatsUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HomeScreen(
    viewModel: ChatsViewModel = hiltViewModel()
) {
    val uiState: ChatsUiState by viewModel.uiState.collectAsState()
    var isSearchExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            ChatTopAppBar(
                isSearchExpanded = isSearchExpanded,
                searchQuery = uiState.searchQuery,
                onSearchToggle = { isSearchExpanded = !isSearchExpanded },
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSearchClear = {
                    viewModel.clearSearch()
                    isSearchExpanded = false
                }
            )
        },
        bottomBar = {
            PremiumBottomNavigationBar()
        },
        floatingActionButton = {
            PremiumFloatingActionButton(
                onClick = { /* Navigate to new chat */ }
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
                // Status section with stories
                StatusSection(modifier = Modifier.padding(vertical = 16.dp))
            }

            item {
                // Chat/Group toggle with premium style
                ChatGroupToggle(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }

            // Conversations list
            when {
                uiState.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = ElectricBlue,
                                strokeWidth = 3.dp
                            )
                        }
                    }
                }

                uiState.conversations.isEmpty() -> {
                    item {
                        EmptyState(modifier = Modifier.fillMaxWidth())
                    }
                }

                else -> {
                    items(uiState.conversations) { conversation ->
                        ConversationItem(
                            conversation = conversation,
                            onClick = { /* Navigate to chat */ },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopAppBar(
    isSearchExpanded: Boolean,
    searchQuery: String,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchClear: () -> Unit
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
                    AnimatedContent(
                        targetState = isSearchExpanded,
                        transitionSpec = {
                            slideInHorizontally() + fadeIn() togetherWith
                                    slideOutHorizontally() + fadeOut()
                        },
                        label = "search_animation"
                    ) { expanded ->
                        if (expanded) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = {
                                    Text(
                                        "Search chats...",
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
                                    IconButton(onClick = onSearchClear) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = Color.White
                                        )
                                    }
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White.copy(alpha = 0.4f),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = Color.White,
                                    focusedContainerColor = Color.White.copy(alpha = 0.1f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                                ),
                                shape = RoundedCornerShape(ChatwayCorners.pill),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Premium logo with gradient
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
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
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Chat",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                },
                actions = {
                    if (!isSearchExpanded) {
                        IconButton(onClick = onSearchToggle) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { /* More options */ }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More",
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
private fun StatusSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Status",
            color = TextPrimaryLight,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(getStatusStories()) { story ->
                StatusStoryItem(
                    name = story.name,
                    isOnline = story.isOnline,
                    hasUnseenStory = story.hasUnseenStory
                )
            }
        }
    }
}

@Composable
private fun StatusStoryItem(
    name: String,
    isOnline: Boolean = false,
    hasUnseenStory: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(68.dp)
    ) {
        Box {
            // Avatar with gradient ring for unseen stories
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        brush = if (hasUnseenStory) ChatwayGradients.StatusRingGradient
                        else ChatwayGradients.StatusRingViewed,
                        shape = CircleShape
                    )
                    .padding(2.dp)
                    .background(
                        color = BackgroundLight,
                        shape = CircleShape
                    )
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                // Avatar placeholder with gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(ElectricBlueLight, SoftCyan)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.first().uppercase(),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Online indicator
            if (isOnline) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.BottomEnd)
                        .background(OnlineGreen, CircleShape)
                        .border(2.dp, BackgroundLight, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = name,
            color = TextPrimaryLight,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun ChatGroupToggle(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(0) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Chat button - Premium gradient when selected
        Button(
            onClick = { selectedTab = 0 },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = if (selectedTab == 0) Color.White else TextSecondaryLight
            ),
            shape = RoundedCornerShape(ChatwayCorners.pill),
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            border = if (selectedTab == 1) BorderStroke(1.dp, DividerLight) else null,
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = if (selectedTab == 0) ChatwayGradients.FABGradient
                        else Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(ChatwayCorners.pill)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Chat",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Group button
        Button(
            onClick = { selectedTab = 1 },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = if (selectedTab == 1) Color.White else TextSecondaryLight
            ),
            shape = RoundedCornerShape(ChatwayCorners.pill),
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            border = if (selectedTab == 0) BorderStroke(1.dp, DividerLight) else null,
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = if (selectedTab == 1) ChatwayGradients.FABGradient
                        else Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(ChatwayCorners.pill)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Group",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ConversationItem(
    conversation: Conversation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = ChatwayElevation.extraSmall),
        shape = RoundedCornerShape(ChatwayCorners.medium)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar with gradient
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(ElectricBlue, SoftCyan)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = conversation.getOtherUserName(currentUserId = "").firstOrNull()
                        ?.uppercase() ?: "?",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Name and time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = conversation.getOtherUserName(currentUserId = ""),
                        color = TextPrimaryLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = conversation.getFormattedTime(),
                        color = if (conversation.unreadCount > 0) ElectricBlue else TextSecondaryLight,
                        fontSize = 12.sp,
                        fontWeight = if (conversation.unreadCount > 0) FontWeight.Medium else FontWeight.Normal
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Last message and unread badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Message preview with read receipt
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (conversation.isLastMessageFromMe(currentUserId = "")) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = "Read",
                                tint = SeenBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        Text(
                            text = conversation.lastMessage,
                            color = TextSecondaryLight,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Premium unread badge
                    if (conversation.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(
                                    brush = ChatwayGradients.FABGradient,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = conversation.unreadCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumBottomNavigationBar() {
    NavigationBar(
        containerColor = SurfaceLight,
        contentColor = TextPrimaryLight,
        tonalElevation = ChatwayElevation.small
    ) {
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Chat,
                    contentDescription = "Chat"
                )
            },
            label = { Text("Chat") },
            selected = true,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                unselectedIconColor = TextSecondaryLight,
                unselectedTextColor = TextSecondaryLight,
                indicatorColor = ElectricBlue.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = "Calls"
                )
            },
            label = { Text("Calls") },
            selected = false,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                unselectedIconColor = TextSecondaryLight,
                unselectedTextColor = TextSecondaryLight,
                indicatorColor = ElectricBlue.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Profile"
                )
            },
            label = { Text("Profile") },
            selected = false,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                unselectedIconColor = TextSecondaryLight,
                unselectedTextColor = TextSecondaryLight,
                indicatorColor = ElectricBlue.copy(alpha = 0.1f)
            )
        )
    }
}

@Composable
private fun PremiumFloatingActionButton(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.Transparent,
        contentColor = Color.White,
        shape = CircleShape,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = ChatwayElevation.medium
        )
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    brush = ChatwayGradients.FABGradient,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "New Chat"
            )
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = SurfaceVariantLight,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No conversations yet",
            color = TextPrimaryLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Start a new chat to connect with friends",
            color = TextSecondaryLight,
            fontSize = 14.sp
        )
    }
}

// Mock data for development
private data class StatusStory(
    val name: String,
    val isOnline: Boolean = false,
    val hasUnseenStory: Boolean = false
)

private fun getStatusStories(): List<StatusStory> = listOf(
    StatusStory("GORDX", isOnline = true, hasUnseenStory = true),
    StatusStory("Anuj", isOnline = false, hasUnseenStory = true),
    StatusStory("Rashbihari", isOnline = false, hasUnseenStory = false),
    StatusStory("Shivam", isOnline = true, hasUnseenStory = true),
    StatusStory("Gurmeet", isOnline = false, hasUnseenStory = false),
    StatusStory("Anin", isOnline = true, hasUnseenStory = true)
)
