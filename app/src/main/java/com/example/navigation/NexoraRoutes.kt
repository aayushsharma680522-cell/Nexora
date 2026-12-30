package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

object NexoraRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val AUTH = "auth"
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val AI = "ai"
    const val TOOLS = "tools"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val NOTIFICATIONS = "notifications"
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(NexoraRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    DISCOVER(NexoraRoutes.DISCOVER, "Discover", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    AI(NexoraRoutes.AI, "AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
    TOOLS(NexoraRoutes.TOOLS, "Tools", Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_tools"),
    PROFILE(NexoraRoutes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}
