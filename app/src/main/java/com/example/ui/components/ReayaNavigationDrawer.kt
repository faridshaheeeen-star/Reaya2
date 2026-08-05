package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.ui.navigation.Screen
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.launch

data class DrawerMenuItemData(
    val route: String,
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector,
    val badgeText: String? = null,
    val roleBadge: String? = null
)

@Composable
fun ReayaNavigationDrawer(
    user: User,
    currentRoute: String?,
    drawerState: DrawerState,
    currentLanguage: AppLanguage,
    onNavigate: (String) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // Handle back button when drawer is open
    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    val menuItems = listOf(
        DrawerMenuItemData(
            route = Screen.HomePreview.route,
            titleAr = "الرئيسية",
            titleEn = "Home",
            icon = Icons.Filled.Home
        ),
        DrawerMenuItemData(
            route = Screen.Profile.route,
            titleAr = "الحساب الشخصي",
            titleEn = "Profile",
            icon = Icons.Filled.Person
        ),
        DrawerMenuItemData(
            route = Screen.BookService.route,
            titleAr = "حجز خدمة",
            titleEn = "Book Service",
            icon = Icons.Filled.MedicalServices
        ),
        DrawerMenuItemData(
            route = Screen.ApplyNurse.route,
            titleAr = "التقديم كممرض",
            titleEn = "Apply as Nurse",
            icon = Icons.Filled.Badge,
            roleBadge = if (currentLanguage == AppLanguage.AR) "للممرضين" else "For Nurses"
        ),
        DrawerMenuItemData(
            route = Screen.NursePortal.route,
            titleAr = "بوابة الممرض",
            titleEn = "Nurse Portal",
            icon = Icons.Filled.Work,
            roleBadge = if (currentLanguage == AppLanguage.AR) "عملي" else "Workspace"
        ),
        DrawerMenuItemData(
            route = Screen.AdminDashboard.route,
            titleAr = "لوحة الإدارة",
            titleEn = "Admin Dashboard",
            icon = Icons.Filled.AdminPanelSettings,
            roleBadge = if (currentLanguage == AppLanguage.AR) "إدارة" else "Admin"
        ),
        DrawerMenuItemData(
            route = Screen.MyBookings.route,
            titleAr = "طلباتي",
            titleEn = "My Bookings",
            icon = Icons.AutoMirrored.Filled.ReceiptLong
        ),
        DrawerMenuItemData(
            route = Screen.Notifications.route,
            titleAr = "الإشعارات",
            titleEn = "Notifications",
            icon = Icons.Filled.Notifications,
            badgeText = "3"
        ),
        DrawerMenuItemData(
            route = Screen.Favorites.route,
            titleAr = "المفضلة",
            titleEn = "Favorites",
            icon = Icons.Filled.Favorite
        ),
        DrawerMenuItemData(
            route = Screen.Settings.route,
            titleAr = "الإعدادات",
            titleEn = "Settings",
            icon = Icons.Filled.Settings
        ),
        DrawerMenuItemData(
            route = Screen.ContactUs.route,
            titleAr = "تواصل معنا",
            titleEn = "Contact Us",
            icon = Icons.Filled.Phone
        )
    )

    // Right-to-Left (RTL) Layout Direction forces ModalNavigationDrawer to open from the RIGHT
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            modifier = modifier.testTag("reaya_navigation_drawer"),
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(320.dp)
                        .testTag("drawer_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // User Profile Header Card
                        DrawerHeaderSection(
                            user = user,
                            currentLanguage = currentLanguage
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        // Drawer Menu Items
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                        ) {
                            menuItems.forEach { item ->
                                val selected = currentRoute == item.route
                                val title = if (currentLanguage == AppLanguage.AR) item.titleAr else item.titleEn

                                NavigationDrawerItem(
                                    label = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                            if (item.roleBadge != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                                    modifier = Modifier.padding(start = 4.dp)
                                                ) {
                                                    Text(
                                                        text = item.roleBadge,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    icon = {
                                        if (item.badgeText != null) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(
                                                        containerColor = MaterialTheme.colorScheme.error,
                                                        contentColor = MaterialTheme.colorScheme.onError
                                                    ) {
                                                        Text(item.badgeText)
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = item.icon,
                                                    contentDescription = title,
                                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = title,
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    selected = selected,
                                    onClick = {
                                        coroutineScope.launch { drawerState.close() }
                                        onNavigate(item.route)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        unselectedContainerColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .padding(vertical = 2.dp)
                                        .testTag("drawer_item_${item.route}")
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        // Logout Drawer Item
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = if (currentLanguage == AppLanguage.AR) "تسجيل الخروج" else "Logout",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            selected = false,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                onLogoutClick()
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = NavigationDrawerItemDefaults.colors(
                                unselectedContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("drawer_logout_button")
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        ) {
            content()
        }
    }
}

@Composable
private fun DrawerHeaderSection(
    user: User,
    currentLanguage: AppLanguage
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("drawer_header_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Circular Profile Photo Avatar
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(2.dp, MaterialTheme.colorScheme.onPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.fullName.take(1).ifEmpty { "R" },
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Role Badge
                    val roleLabel = when (user.role) {
                        UserRole.NURSE_PROVIDER -> if (currentLanguage == AppLanguage.AR) "أخصائي تمريض منزلي" else "Home Nurse Provider"
                        UserRole.ADMIN -> if (currentLanguage == AppLanguage.AR) "مسؤول النظام - Admin" else "System Admin"
                        UserRole.PATIENT_FAMILY -> if (currentLanguage == AppLanguage.AR) "مريض / أسرة مريض" else "Patient / Family"
                    }

                    Text(
                        text = roleLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nurse specific status indicator & verification badge
            if (user.role == UserRole.NURSE_PROVIDER) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Online / Offline Status Indicator
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Circle,
                            contentDescription = null,
                            tint = if (user.isOnline) Color(0xFF4CAF50) else Color.Gray,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (user.isOnline) {
                                if (currentLanguage == AppLanguage.AR) "متصل الآن" else "Online"
                            } else {
                                if (currentLanguage == AppLanguage.AR) "غير متصل" else "Offline"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Nurse Verification Badge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentLanguage == AppLanguage.AR) "ترخيص معتمد" else "Verified",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                Text(
                    text = "📍 ${user.governorate}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
