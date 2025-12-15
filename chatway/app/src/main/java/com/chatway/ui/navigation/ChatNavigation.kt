package com.chatway.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chatway.ui.screens.ChatScreen
import com.chatway.ui.screens.HomeScreen

/**
 * Sample navigation setup for ChatScreen
 * 
 * Usage in MainActivity:
 * setContent {
 *     ChatwayTheme {
 *         ChatNavigation()
 *     }
 * }
 */
@Composable
fun ChatNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        // Home screen with chat list
        composable("home") {
            HomeScreen()
        }
        
        // Chat screen
        composable("chat/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            ChatScreen(
                userId = userId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToProfile = {
                    navController.navigate("profile/$userId")
                }
            )
        }
        
        // Profile screen (placeholder)
        composable("profile/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            // ProfileScreen(userId = userId, onNavigateBack = { navController.popBackStack() })
        }
    }
}

/**
 * Example: Navigate to chat from anywhere
 */
fun navigateToChat(navController: NavHostController, userId: String) {
    navController.navigate("chat/$userId") {
        // Optional: Clear back stack
        // popUpTo("home") { inclusive = false }
        
        // Optional: Single top
        launchSingleTop = true
    }
}

/**
 * Example: Deep link to chat
 * Add to AndroidManifest.xml:
 * 
 * <intent-filter>
 *     <action android:name="android.intent.action.VIEW" />
 *     <category android:name="android.intent.category.DEFAULT" />
 *     <category android:name="android.intent.category.BROWSABLE" />
 *     <data android:scheme="chatway" android:host="chat" />
 * </intent-filter>
 * 
 * Then use: chatway://chat/{userId}
 */
