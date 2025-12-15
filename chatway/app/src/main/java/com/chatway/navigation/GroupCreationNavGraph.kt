package com.chatway.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chatway.ui.screens.CreateGroupContactsScreen
import com.chatway.ui.screens.CreateGroupInfoScreen
import com.chatway.ui.screens.GroupPreviewScreen
import com.chatway.ui.viewmodel.GroupCreationViewModel

sealed class GroupCreationRoute(val route: String) {
    object SelectContacts : GroupCreationRoute("select_contacts")
    object GroupInfo : GroupCreationRoute("group_info")
    object GroupPreview : GroupCreationRoute("group_preview")
}

@Composable
fun GroupCreationNavGraph(
    navController: NavHostController = rememberNavController(),
    onGroupCreated: () -> Unit,
    onNavigateBack: () -> Unit
) {
    // Shared ViewModel across all group creation screens
    val groupCreationViewModel: GroupCreationViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = GroupCreationRoute.SelectContacts.route
    ) {
        composable(GroupCreationRoute.SelectContacts.route) {
            CreateGroupContactsScreen(
                onNavigateBack = onNavigateBack,
                onNavigateNext = {
                    navController.navigate(GroupCreationRoute.GroupInfo.route)
                },
                viewModel = groupCreationViewModel
            )
        }
        
        composable(GroupCreationRoute.GroupInfo.route) {
            CreateGroupInfoScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateNext = {
                    navController.navigate(GroupCreationRoute.GroupPreview.route)
                },
                viewModel = groupCreationViewModel
            )
        }
        
        composable(GroupCreationRoute.GroupPreview.route) {
            GroupPreviewScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onCreateGroup = {
                    // Reset the ViewModel state and navigate back to main app
                    groupCreationViewModel.resetState()
                    onGroupCreated()
                },
                viewModel = groupCreationViewModel
            )
        }
    }
}

// Extension function to integrate with main navigation
@Composable
fun MainNavHost(
    navController: NavHostController,
    startDestination: String = "home"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("home") {
            // Your existing HomeScreen
            // HomeScreen(
            //     onCreateGroupClick = {
            //         navController.navigate("group_creation")
            //     }
            // )
        }
        
        composable("group_creation") {
            GroupCreationNavGraph(
                onGroupCreated = {
                    // Navigate back to home and refresh groups
                    navController.popBackStack("home", inclusive = false)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        // Add other main app routes here
        // composable("chat/{chatId}") { ... }
        // composable("profile") { ... }
        // etc.
    }
}