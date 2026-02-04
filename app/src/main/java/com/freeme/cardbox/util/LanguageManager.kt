package com.freeme.cardbox.util

import android.app.LocaleManager
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Manager for application language settings
 */
class LanguageManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_LANGUAGE = "app_language"
        const val LANGUAGE_SYSTEM = "system"
        const val LANGUAGE_ENGLISH = "en"
        const val LANGUAGE_CHINESE = "zh"
        
        @Volatile
        private var INSTANCE: LanguageManager? = null
        
        fun getInstance(context: Context): LanguageManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LanguageManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * Get the currently selected language code
     */
    fun getLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, LANGUAGE_SYSTEM) ?: LANGUAGE_SYSTEM
    }
    
    /**
     * Save the selected language
     */
    fun setLanguage(languageCode: String) {
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()
        applyLanguage(languageCode)
    }
    
    /**
     * Apply language settings to the application
     * Should be called when language changes
     */
    private fun applyLanguage(languageCode: String) {
        val localeList = when (languageCode) {
            LANGUAGE_ENGLISH -> LocaleListCompat.create(Locale.ENGLISH)
            LANGUAGE_CHINESE -> LocaleListCompat.create(Locale.SIMPLIFIED_CHINESE)
            else -> LocaleListCompat.getEmptyLocaleList() // System default
        }
        AppCompatDelegate.setApplicationLocales(localeList)
    }
    
    /**
     * Initialize language on app start
     * Note: AppCompatDelegate automatically persists locales, but we keep this for consistency
     * and if we need custom handling or non-AppCompat contexts.
     */
    fun initLanguage() {
        val currentLang = getLanguage()
        // If we are using AppCompat, we might rely on it, but explicitly setting it based on our pref ensures sync
        if (currentLang != LANGUAGE_SYSTEM) {
            applyLanguage(currentLang)
        } else {
             AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        }
    }
}
