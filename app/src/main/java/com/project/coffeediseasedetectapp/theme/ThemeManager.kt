package com.project.coffeediseasedetectapp.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

class ThemeManager(context: Context) {
    private val _isDarkTheme = mutableStateOf(isSystemInDarkTheme(context))
    val isDarkTheme: MutableState<Boolean> = _isDarkTheme

    private fun isSystemInDarkTheme(context: Context): Boolean {
        return context.resources.configuration.uiMode and 
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setDarkTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
    }

    fun isDarkMode(): Boolean {
        return _isDarkTheme.value
    }
}
