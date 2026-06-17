package com.project.coffeediseasedetectapp.language

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

class LanguageManager(private val context: Context) {
    companion object {
        private val supportedLanguages = mapOf(
            "en" to "English",
            "am" to "አማርኛ",
            "gd" to "Gàidhlig",
            "om" to "Afaan Oromoo"
        )
    }

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("language_prefs", Context.MODE_PRIVATE)
    }
    private val LANGUAGE_KEY = "selected_language"
    
    private val _currentLanguage = mutableStateOf(getSavedLanguage())
    val currentLanguage: MutableState<String> = _currentLanguage

    private fun getSavedLanguage(): String {
        return prefs.getString(LANGUAGE_KEY, getCurrentSystemLanguage()) ?: getCurrentSystemLanguage()
    }

    private fun getCurrentSystemLanguage(): String {
        val systemLanguage = context.resources.configuration.locales.get(0).language
        return if (supportedLanguages.containsKey(systemLanguage)) {
            systemLanguage
        } else {
            "en" // Default to English if system language is not supported
        }
    }

    fun setLanguage(languageCode: String) {
        if (supportedLanguages.containsKey(languageCode)) {
            _currentLanguage.value = languageCode
            prefs.edit().putString(LANGUAGE_KEY, languageCode).apply()
            updateResources(context)
        }
    }

    fun getCurrentLanguage(): String {
        return _currentLanguage.value
    }

    fun getSupportedLanguages(): Map<String, String> {
        return supportedLanguages
    }

    fun applyLanguageContext(context: Context): Context {
        val locale = Locale(_currentLanguage.value)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun updateResources(context: Context) {
        val locale = Locale(_currentLanguage.value)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        context.createConfigurationContext(config)
    }
}
