package com.project.coffeediseasedetectapp.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class ThemeManager(private val context: Context) {
    companion object {
        private const val PREF_NAME = "theme_pref"
        private const val DARK_MODE = "dark_mode"
    }

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isDarkMode(): Boolean {
        return prefs.getBoolean(DARK_MODE, false)
    }

    fun setDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean(DARK_MODE, isDark).apply()
        applyTheme(isDark)
    }

    fun applyTheme(isDark: Boolean = isDarkMode()) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
