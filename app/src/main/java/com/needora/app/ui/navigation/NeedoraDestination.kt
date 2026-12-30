package com.needora.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.ui.graphics.vector.ImageVector

enum class NeedoraDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null,
) {
    SPLASH(
        route = "splash",
        label = "Splash",
    ),
    ONBOARDING(
        route = "onboarding",
        label = "Onboarding",
    ),
    LOGIN(
        route = "login",
        label = "Sign In",
    ),
    REGISTER(
        route = "register",
        label = "Register",
    ),
    LOGOUT(
        route = "logout",
        label = "Account",
    ),
    HOME(
        route = "home",
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
    ),
    RESOURCES(
        route = "resources",
        label = "Resources",
        selectedIcon = Icons.Filled.LocationOn,
        unselectedIcon = Icons.Outlined.LocationOn,
    ),
    REQUESTS(
        route = "requests",
        label = "Requests",
        selectedIcon = Icons.AutoMirrored.Filled.Assignment,
        unselectedIcon = Icons.AutoMirrored.Outlined.Assignment,
    ),
    EMERGENCY(
        route = "emergency",
        label = "Emergency",
        selectedIcon = Icons.Filled.Emergency,
        unselectedIcon = Icons.Outlined.Emergency,
    ),
    SETTINGS(
        route = "settings",
        label = "Settings",
    );

    companion object {
        val bottomNavItems: List<NeedoraDestination> = listOf(
            HOME,
            RESOURCES,
            REQUESTS,
            EMERGENCY,
        )
    }
}
