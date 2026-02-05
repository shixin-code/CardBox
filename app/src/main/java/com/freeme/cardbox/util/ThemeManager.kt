package com.freeme.cardbox.util

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate

/**
 * Manager for application theme settings
 */
class ThemeManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_THEME = "app_theme"
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
        
        @Volatile
        private var INSTANCE: ThemeManager? = null
        
        fun getInstance(context: Context): ThemeManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemeManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * Get the currently selected theme mode
     */
    fun getThemeMode(): String {
        return prefs.getString(KEY_THEME, THEME_SYSTEM) ?: THEME_SYSTEM
    }
    
    /**
     * Save the selected theme mode
     */
    fun setThemeMode(themeMode: String) {
        prefs.edit().putString(KEY_THEME, themeMode).apply()
        applyTheme(themeMode)
    }
    
    /**
     * Apply theme settings to the application
     */
    private fun applyTheme(themeMode: String) {
        val mode = when (themeMode) {
            THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
    
    /**
     * Initialize theme on app start
     */
    fun initTheme() {
        applyTheme(getThemeMode())
    }
}
