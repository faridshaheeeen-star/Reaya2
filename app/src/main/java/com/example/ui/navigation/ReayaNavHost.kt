package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AuthState
import com.example.data.model.User
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.ForgotPasswordScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.OtpScreen
import com.example.ui.auth.OtpVerificationScreen
import com.example.ui.auth.RegisterScreen
import com.example.ui.auth.RoleSelectionScreen
import com.example.ui.auth.WelcomeScreen
import com.example.ui.components.ComingSoonScreen
import com.example.ui.components.ReayaNavigationDrawer
import com.example.ui.doctors.DoctorsListScreen
import com.example.ui.home.HomePreviewScreen
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.launch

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
    val context = LocalContext.current

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val authenticatedUser = (authState as? AuthState.Authenticated)?.user ?: User(
        fullName = "مستخدم رعاية - Reaya User",
        role = selectedRole,
        governorate = "القاهرة - Cairo"
    )

    val startDestination = if (authState is AuthState.Authenticated) {
        Screen.HomePreview.route
    } else {
        Screen.Welcome.route
    }

    val navHostContent: @Composable () -> Unit = {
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
                    viewModel = viewModel,
                    currentLanguage = currentLanguage,
                    onBackClick = { navController.popBackStack() },
                    onCodeSent = {
                        navController.navigate(Screen.OtpVerification.route)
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
                        viewModel.sendOtp(
                            registerState.phone,
                            context as? android.app.Activity ?: return@RegisterScreen
                        )
                    },
                    onLoginClick = { navController.navigate(Screen.Login.route) }
                )
            }

            composable(Screen.OtpVerification.route) {
                OtpScreen(
                    viewModel = viewModel,
                    currentLanguage = currentLanguage,
                    onBackClick = { navController.popBackStack() },
                    onVerifiedSuccess = {
                        navController.navigate(Screen.HomePreview.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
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
                HomePreviewScreen(
                    user = authenticatedUser,
                    currentLanguage = currentLanguage,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onLogoutClick = {
                        viewModel.logout()
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onOpenDrawer = {
                        coroutineScope.launch { drawerState.open() }
                    }
                )
            }

            composable(Screen.Profile.route) {
                ComingSoonScreen(
                    titleAr = "الحساب الشخصي",
                    titleEn = "Personal Profile",
                    descriptionAr = "إدارة البيانات الشخصية وعناوين الإقامة بمحافظات مصر ومعلومات التواصل",
                    descriptionEn = "Manage personal details, home addresses across Egypt, and contact preferences",
                    icon = Icons.Filled.Person,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.BookService.route) {
                DoctorsListScreen(
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onBackClick = { navController.navigate(Screen.HomePreview.route) },
                    onBookDoctor = { doctor ->
                        navController.navigate(Screen.MyBookings.route)
                    }
                )
            }

            composable(Screen.DoctorsList.route) {
                DoctorsListScreen(
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onBackClick = { navController.navigate(Screen.HomePreview.route) },
                    onBookDoctor = { doctor ->
                        navController.navigate(Screen.MyBookings.route)
                    }
                )
            }

            composable(Screen.ApplyNurse.route) {
                ComingSoonScreen(
                    titleAr = "التقديم كممرض",
                    titleEn = "Apply as Nurse",
                    descriptionAr = "انضمام أخصائي التمريض الحاصلين على ترخيص مزاولة المهنة من نقابة التمريض المصرية",
                    descriptionEn = "Join Reaya platform for licensed Egyptian syndicate nurses",
                    icon = Icons.Filled.Badge,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.NursePortal.route) {
                ComingSoonScreen(
                    titleAr = "بوابة الممرض",
                    titleEn = "Nurse Portal",
                    descriptionAr = "متابعة المواعيد والزيارات اليومية المستلمة وتحديث الحالة والتقارير الطبية",
                    descriptionEn = "Manage daily patient visits, update statuses, and log medical reports",
                    icon = Icons.Filled.Work,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.AdminDashboard.route) {
                ComingSoonScreen(
                    titleAr = "لوحة الإدارة",
                    titleEn = "Admin Dashboard",
                    descriptionAr = "التحقق من تراخيص التمريض وإدارة الكوادر الطبية والطلبات بالجمهورية",
                    descriptionEn = "Syndicate license verification, nursing fleet management, and platform metrics",
                    icon = Icons.Filled.AdminPanelSettings,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.MyBookings.route) {
                ComingSoonScreen(
                    titleAr = "طلباتي",
                    titleEn = "My Bookings",
                    descriptionAr = "استعراض طلبات الزيارات المنزلية القادمة والسابقة وحالة وصول الممرض",
                    descriptionEn = "Track upcoming and past home visit bookings and nurse arrival status",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.Notifications.route) {
                ComingSoonScreen(
                    titleAr = "الإشعارات",
                    titleEn = "Notifications",
                    descriptionAr = "التنبيهات المباشرة لتأكيد المواعيد وتحديثات زيارات التمريض المنزلي",
                    descriptionEn = "Live alerts for visit confirmations and nurse dispatch updates",
                    icon = Icons.Filled.Notifications,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.Favorites.route) {
                ComingSoonScreen(
                    titleAr = "المفضلة",
                    titleEn = "Favorites",
                    descriptionAr = "قائمة أخصائي التمريض المفضلين لديك لسهولة طلب زيارتهم مجدداً",
                    descriptionEn = "Your saved list of preferred home nurses for fast re-booking",
                    icon = Icons.Filled.Favorite,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.Settings.route) {
                ComingSoonScreen(
                    titleAr = "الإعدادات",
                    titleEn = "Settings",
                    descriptionAr = "تفضيلات التطبيق واللغة والإشعارات وخصوصية الحساب الشخصي",
                    descriptionEn = "App preferences, language switching, notifications, and privacy options",
                    icon = Icons.Filled.Settings,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }

            composable(Screen.ContactUs.route) {
                ComingSoonScreen(
                    titleAr = "تواصل معنا",
                    titleEn = "Contact Us",
                    descriptionAr = "فريق الدعم الفني وخدمة العملاء لمساعدتك على مدار 24 ساعة بمصر",
                    descriptionEn = "24/7 customer support and assistance for home nursing across Egypt",
                    icon = Icons.Filled.Phone,
                    currentLanguage = currentLanguage,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigateHome = { navController.navigate(Screen.HomePreview.route) }
                )
            }
        }
    }

    if (authState is AuthState.Authenticated) {
        ReayaNavigationDrawer(
            user = authenticatedUser,
            currentRoute = currentRoute,
            drawerState = drawerState,
            currentLanguage = currentLanguage,
            onNavigate = { route ->
                navController.navigate(route) {
                    popUpTo(Screen.HomePreview.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            onLogoutClick = {
                viewModel.logout()
                navController.navigate(Screen.Welcome.route) {
                    popUpTo(0) { inclusive = true }
                }
            },
            content = navHostContent
        )
    } else {
        navHostContent()
    }
}

