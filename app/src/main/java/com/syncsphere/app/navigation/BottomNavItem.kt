package com.syncsphere.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home)
    object Records : BottomNavItem(Screen.Records.route, "Records", Icons.AutoMirrored.Filled.Assignment)
    object Sync : BottomNavItem(Screen.SyncActivity.route, "Sync", Icons.Default.Sync)
    object Settings : BottomNavItem(Screen.Settings.route, "Settings", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Records,
    BottomNavItem.Sync,
    BottomNavItem.Settings
)
