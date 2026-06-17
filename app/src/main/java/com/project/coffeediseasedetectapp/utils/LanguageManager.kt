package com.project.coffeediseasedetectapp.utils

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.os.ConfigurationCompat
import java.util.*

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    AMHARIC("am", "አማርኛ"),
    GEDEO("gd", "ጌዴኦኛ");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return values().find { it.code == code } ?: ENGLISH
        }
    }
}

class LanguageManager(private val context: Context) {
    companion object {
        private const val PREF_NAME = "language_pref"
        private const val SELECTED_LANGUAGE = "selected_language"
    }

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val _currentLanguage = mutableStateOf(getCurrentLanguage())
    val currentLanguage: State<AppLanguage> = _currentLanguage

    fun setLanguage(language: AppLanguage) {
        val locale = Locale(language.code)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val localeList = LocaleList(locale)
            LocaleList.setDefault(localeList)
            config.setLocales(localeList)
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        }

        prefs.edit().putString(SELECTED_LANGUAGE, language.code).apply()
        _currentLanguage.value = language

        // Force activity recreation if context is an Activity
        if (context is Activity) {
            context.recreate()
        }
    }

    fun getCurrentLanguage(): AppLanguage {
        val savedLanguageCode = prefs.getString(SELECTED_LANGUAGE, null)
        return if (savedLanguageCode != null) {
            AppLanguage.fromCode(savedLanguageCode)
        } else {
            // Get system language
            val systemLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                context.resources.configuration.locales[0]
            } else {
                @Suppress("DEPRECATION")
                context.resources.configuration.locale
            }
            AppLanguage.fromCode(systemLocale.language)
        }
    }

    fun applyLanguageContext(baseContext: Context): Context {
        val currentLang = getCurrentLanguage()
        val locale = Locale(currentLang.code)
        Locale.setDefault(locale)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val config = Configuration(baseContext.resources.configuration)
            val localeList = LocaleList(locale)
            config.setLocales(localeList)
            baseContext.createConfigurationContext(config)
        } else {
            val config = Configuration(baseContext.resources.configuration)
            @Suppress("DEPRECATION")
            config.locale = locale
            @Suppress("DEPRECATION")
            baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
            baseContext
        }
    }
}

val LocalLanguageManager = staticCompositionLocalOf<LanguageManager> {
    error("LanguageManager not provided")
}

@Composable
fun ProvideLanguageManager(
    languageManager: LanguageManager,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLanguageManager provides languageManager) {
        content()
    }
}
