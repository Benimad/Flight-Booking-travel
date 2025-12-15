package com.chatway

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.chatway.ui.navigation.ChatwayNavigation
import com.chatway.ui.theme.ChatwayTheme
import com.chatway.ui.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Explicitly hide any toolbar injected by the system theme to keep the UI edge-to-edge
        actionBar?.hide()
        setContent {
            ChatwayApp()
        }
    }
}

@Composable
fun ChatwayApp() {
    ChatwayTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val authViewModel: AuthViewModel = hiltViewModel()
            val authState by authViewModel.uiState.collectAsState()

            ChatwayNavigation(isLoggedIn = authState.isLoggedIn)
        }
    }
}