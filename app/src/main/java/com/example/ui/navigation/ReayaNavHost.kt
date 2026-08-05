package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AuthState
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.ForgotPasswordScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.OtpVerificationScreen
import com.example.ui.auth.RegisterScreen
import com.example.ui.auth.RoleSelectionScreen
import com.example.ui.auth.WelcomeScreen
import com.example.ui.home.HomePreviewScreen

@Composable
fun ReayaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: AuthViewModel = viewModel()
) {
    val authState by viewModel.authState.collectAsState()
    val selectedRole by viewModel.selectedRole.collectAsState()
    val currentLanguage by viewModel.appLanguage.collectAsState()

    val loginState by viewModel.loginState.collectAsState()
    val registerState by viewModel.registerState.collectAsState()
    val otpState by viewModel.otpState.collectAsState()

    val startDestination = if (authState is AuthState.Authenticated) {
        Screen.HomePreview.route
    } else {
        Screen.Welcome.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                currentLanguage = currentLanguage,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onGetStartedClick = { navController.navigate(Screen.RoleSelection.route) },
                onLoginClick = { navController.navigate(Screen.Login.route) }
            )
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                selectedRole = selectedRole,
                currentLanguage = currentLanguage,
                onRoleSelect = { viewModel.selectRole(it) },
                onToggleLanguage = { viewModel.toggleLanguage() },
                onBackClick = { navController.popBackStack() },
                onContinueClick = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                state = loginState,
                currentLanguage = currentLanguage,
                onPhoneChange = { viewModel.onLoginPhoneChange(it) },
                onPassChange = { viewModel.onLoginPassChange(it) },
                onToggleLanguage = { viewModel.toggleLanguage() },
                onBackClick = { navController.popBackStack() },
                onForgotPasswordClick = { navController.navigate(Screen.ForgotPassword.route) },
                onLoginSubmit = {
                    viewModel.validateAndLogin(
                        onSuccess = {
                            navController.navigate(Screen.HomePreview.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                },
                onSignUpClick = { navController.navigate(Screen.RoleSelection.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                state = registerState,
                role = selectedRole,
                currentLanguage = currentLanguage,
                onNameChange = { viewModel.onRegisterNameChange(it) },
                onPhoneChange = { viewModel.onRegisterPhoneChange(it) },
                onGovernorateChange = { viewModel.onRegisterGovernorateChange(it) },
                onSyndicateChange = { viewModel.onRegisterSyndicateChange(it) },
                onPassChange = { viewModel.onRegisterPassChange(it) },
                onTermsChange = { viewModel.onRegisterTermsChange(it) },
                onToggleLanguage = { viewModel.toggleLanguage() },
                onBackClick = { navController.popBackStack() },
                onRegisterSubmit = {
                    viewModel.validateAndRegister(
                        onNavigateToOtp = { phone ->
                            navController.navigate(Screen.OtpVerification.createRoute(phone))
                        }
                    )
                },
                onLoginClick = { navController.navigate(Screen.Login.route) }
            )
        }

        composable(Screen.OtpVerification.route) {
            OtpVerificationScreen(
                state = otpState,
                currentLanguage = currentLanguage,
                onOtpChange = { viewModel.onOtpCodeChange(it) },
                onResendClick = { viewModel.resendOtp() },
                onVerifyClick = {
                    viewModel.verifyOtp(
                        onSuccess = {
                            navController.navigate(Screen.HomePreview.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                },
                onToggleLanguage = { viewModel.toggleLanguage() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                currentLanguage = currentLanguage,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onBackClick = { navController.popBackStack() },
                onSubmitReset = {
                    navController.navigate(Screen.OtpVerification.createRoute(it))
                }
            )
        }

        composable(Screen.HomePreview.route) {
            val user = (authState as? AuthState.Authenticated)?.user ?: com.example.data.model.User(
                fullName = "مستخدم رعاية - Reaya User",
                role = selectedRole,
                governorate = "القاهرة - Cairo"
            )

            HomePreviewScreen(
                user = user,
                currentLanguage = currentLanguage,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onLogoutClick = {
                    viewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
