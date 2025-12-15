package com.chatway.ui.navigation

sealed class Destinations(val route: String) {
    object Splash : Destinations("splash")
    object Onboarding1 : Destinations("onboarding1")
    object Onboarding2 : Destinations("onboarding2")
    object Onboarding3 : Destinations("onboarding3")
    object Login : Destinations("login")
    object Register : Destinations("register")
    object ForgotPassword : Destinations("forgot_password")
    object ProfileSetup : Destinations("profile_setup")
    object Home : Destinations("home")
    object Chat : Destinations("chat/{conversationId}") {
        fun createRoute(conversationId: String) = "chat/$conversationId"
    }
    object Status : Destinations("status")
    object AudioCall : Destinations("audio_call")
    object VideoCall : Destinations("video_call")
    object CreateGroup : Destinations("create_group")
    object Profile : Destinations("profile")
    object Settings : Destinations("settings")
}