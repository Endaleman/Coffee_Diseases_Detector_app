package com.project.coffeediseasedetectapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.project.coffeediseasedetectapp.ui.components.BottomNavigationBar
import com.project.coffeediseasedetectapp.ui.screens.*
import com.project.coffeediseasedetectapp.theme.ThemeManager
import com.project.coffeediseasedetectapp.language.LanguageManager

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Detect : Screen("detect")
    data object History : Screen("history")
    data object Result : Screen("result") {
        fun createRoute(result: String): String {
            return "$route/$result"
        }
    }
    data object Settings : Screen("settings")
    data object About : Screen("about")
    data object HistoryDetail : Screen("historyDetail") {
        fun createRoute(detectionId: String): String {
            return "$route/$detectionId"
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    navController: NavHostController,
    themeManager: ThemeManager,
    languageManager: LanguageManager
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in listOf(
                    Screen.Home.route,
                    Screen.Detect.route,
                    Screen.History.route,
                    Screen.Settings.route
                )
            ) {
                BottomNavigationBar(
                    currentRoute = currentRoute ?: Screen.Home.route,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToDetection = { navController.navigate(Screen.Detect.route) },
                    onNavigateToHistory = { navController.navigate(Screen.History.route) }
                )
            }

            composable(Screen.Detect.route) {
                DetectionScreen(
                    language = languageManager.currentLanguage.value,
                    onNavigateToResult = { result ->
                        navController.navigate(Screen.Result.createRoute(result))
                    },
                    onNavigateBack = { navController.navigateUp() }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onNavigateToDetail = { detectionId ->
                        navController.navigate(Screen.HistoryDetail.createRoute(detectionId))
                    },
                    onNavigateBack = { navController.navigateUp() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    themeManager = themeManager,
                    languageManager = languageManager,
                    onNavigateToAbout = { navController.navigate(Screen.About.route) },
                    onNavigateBack = { navController.navigateUp() }
                )
            }

            composable(Screen.About.route) {
                AboutScreen(
                    onNavigateBack = { navController.navigateUp() }
                )
            }

            composable(
                route = Screen.Result.route + "/{result}",
                arguments = listOf(
                    navArgument("result") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val result = backStackEntry.arguments?.getString("result")
                ResultScreen(
                    result = result ?: "",
                    onNavigateBack = { navController.navigateUp() },
                    onScanAgain = { 
                        navController.navigate(Screen.Detect.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }

            composable(
                route = Screen.HistoryDetail.route + "/{detectionId}",
                arguments = listOf(
                    navArgument("detectionId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val detectionId = backStackEntry.arguments?.getString("detectionId")
                HistoryDetailScreen(
                    detectionId = detectionId ?: "",
                    onNavigateBack = { navController.navigateUp() }
                )
            }
        }
    }
}
