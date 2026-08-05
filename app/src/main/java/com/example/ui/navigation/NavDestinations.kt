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
    
    // Authenticated Navigation Drawer Destinations
    object Profile : Screen("profile")
    object BookService : Screen("book_service")
    object DoctorsList : Screen("doctors_list")
    object ApplyNurse : Screen("apply_nurse")
    object NursePortal : Screen("nurse_portal")
    object AdminDashboard : Screen("admin_dashboard")
    object MyBookings : Screen("my_bookings")
    object Notifications : Screen("notifications")
    object Favorites : Screen("favorites")
    object Settings : Screen("settings")
    object ContactUs : Screen("contact_us")
}
