package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login")
    object Register : Screen("register")
    object OtpVerification : Screen("otp_verification/{phone}") {
        fun createRoute(phone: String): String = "otp_verification/$phone"
    }
    object ForgotPassword : Screen("forgot_password")
    object HomePreview : Screen("home_preview")
}
