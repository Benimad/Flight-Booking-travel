package com.chatway.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.chatway.ui.composable.CustomTextField
import com.chatway.ui.composable.PrimaryButton
import com.chatway.ui.composable.SecondaryButton
import com.chatway.ui.theme.WhatsAppGreen
import com.chatway.ui.theme.WhatsAppGreenLight
import com.chatway.ui.viewmodel.AuthViewModel

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: AuthViewModel = hiltViewModel()
) {
    val authUiState by viewModel.authUiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var emailSent by remember { mutableStateOf(false) }
    
    LaunchedEffect(authUiState.isPasswordResetSent) {
        if (authUiState.isPasswordResetSent) {
            emailSent = true
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        WhatsAppGreen.copy(alpha = 0.1f),
                        Color.White
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon
            Icon(
                imageVector = Icons.Default.LockReset,
                contentDescription = "Reset Password",
                modifier = Modifier.size(80.dp),
                tint = WhatsAppGreen
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = if (emailSent) "Email Sent!" else "Forgot Password?",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = WhatsAppGreen,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = if (emailSent) 
                    "We've sent a password reset link to your email address. Please check your inbox and follow the instructions."
                else 
                    "Enter your email address and we'll send you a link to reset your password.",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            
            if (!emailSent) {
                Spacer(modifier = Modifier.height(32.dp))
                
                CustomTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Address",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = !authUiState.isLoading
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                PrimaryButton(
                    text = if (authUiState.isLoading) "Sending..." else "Send Reset Link",
                    onClick = { viewModel.resetPassword(email) },
                    enabled = email.isNotEmpty() && !authUiState.isLoading
                )
                
                if (authUiState.isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(
                        color = WhatsAppGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(32.dp))
                
                PrimaryButton(
                    text = "Back to Login",
                    onClick = onNavigateBack
                )
            }
            
            // Error message
            if (authUiState.errorMessage?.isNotEmpty() == true) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = authUiState.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            if (!emailSent) {
                Spacer(modifier = Modifier.height(24.dp))
                
                SecondaryButton(
                    text = "Back to Login",
                    onClick = onNavigateBack,
                    enabled = !authUiState.isLoading
                )
            }
        }
    }
}