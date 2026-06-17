package com.project.coffeediseasedetectapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.project.coffeediseasedetectapp.navigation.AppNavigation
import com.project.coffeediseasedetectapp.ui.theme.CoffeeDiseaseDetectAppTheme
import com.project.coffeediseasedetectapp.theme.ThemeManager
import com.project.coffeediseasedetectapp.language.LanguageManager

class MainActivity : ComponentActivity() {
    private var languageManager: LanguageManager? = null
    private lateinit var themeManager: ThemeManager

    override fun attachBaseContext(newBase: Context) {
        // Create language manager with base context
        languageManager = LanguageManager(newBase)
        // Apply language configuration
        val context = languageManager?.applyLanguageContext(newBase) ?: newBase
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ensure language manager is initialized
        if (languageManager == null) {
            languageManager = LanguageManager(this)
        }
        
        themeManager = ThemeManager(this)
        languageManager?.updateResources(this)

        setContent {
            CoffeeDiseaseDetectAppTheme(
                darkTheme = themeManager.isDarkTheme.value
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    languageManager?.let { manager ->
                        mainContent(manager, themeManager)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        languageManager?.updateResources(this)
    }
}

@Composable
private fun mainContent(
    languageManager: LanguageManager,
    themeManager: ThemeManager
) {
    val navController = rememberNavController()
    AppNavigation(
        navController = navController,
        languageManager = languageManager,
        themeManager = themeManager
    )
}