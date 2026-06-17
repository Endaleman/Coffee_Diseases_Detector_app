package com.project.coffeediseasedetectapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.project.coffeediseasedetectapp.R

sealed class BottomNavItem(
    val route: String,
    val titleResId: Int,
    val icon: @Composable () -> Unit
) {
    object Home : BottomNavItem(
        route = Screen.Home.route,
        titleResId = R.string.home,
        icon = { Icon(Icons.Default.Home, contentDescription = null) }
    )
    
    object Detect : BottomNavItem(
        route = Screen.Detect.route,
        titleResId = R.string.detection,
        icon = { Icon(Icons.Default.PhotoCamera, contentDescription = null) }
    )
    
    object History : BottomNavItem(
        route = Screen.History.route,
        titleResId = R.string.history,
        icon = { Icon(Icons.Default.History, contentDescription = null) }
    )
    
    object Settings : BottomNavItem(
        route = Screen.Settings.route,
        titleResId = R.string.settings,
        icon = { Icon(Icons.Default.Settings, contentDescription = null) }
    )
}

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    items: List<BottomNavItem> = listOf(
        BottomNavItem.Home,
        BottomNavItem.Detect,
        BottomNavItem.History,
        BottomNavItem.Settings
    )
) {
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = item.icon,
                label = { Text(stringResource(item.titleResId)) },
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) }
            )
        }
    }
}
