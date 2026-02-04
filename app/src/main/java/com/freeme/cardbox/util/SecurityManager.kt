package com.freeme.cardbox.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Security settings manager for app lock functionality
 */
class SecurityManager(context: Context) {
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val securePrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "security_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    companion object {
        private const val KEY_PASSWORD = "protection_password"
        private const val KEY_FINGERPRINT_ENABLED = "fingerprint_enabled"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_AUTO_LOCK_TIMEOUT = "auto_lock_timeout" // Values: -1 (Never), 0 (Immediate), >0 (Minutes)
        
        @Volatile
        private var INSTANCE: SecurityManager? = null
        
        fun getInstance(context: Context): SecurityManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecurityManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * Check if app lock is enabled (password is set)
     */
    fun isLockEnabled(): Boolean {
        return securePrefs.getBoolean(KEY_LOCK_ENABLED, false)
    }
    
    /**
     * Set whether lock is enabled
     */
    fun setLockEnabled(enabled: Boolean) {
        securePrefs.edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }
    
    /**
     * Check if a password has been set
     */
    fun hasPassword(): Boolean {
        return securePrefs.getString(KEY_PASSWORD, null) != null
    }
    
    /**
     * Set the protection password
     */
    fun setPassword(password: String) {
        securePrefs.edit()
            .putString(KEY_PASSWORD, password)
            .putBoolean(KEY_LOCK_ENABLED, true)
            .apply()
    }
    
    /**
     * Verify if the provided password matches
     */
    fun verifyPassword(password: String): Boolean {
        val storedPassword = securePrefs.getString(KEY_PASSWORD, null)
        return storedPassword == password
    }
    
    /**
     * Clear the password and disable lock
     */
    fun clearPassword() {
        securePrefs.edit()
            .remove(KEY_PASSWORD)
            .putBoolean(KEY_LOCK_ENABLED, false)
            .putBoolean(KEY_FINGERPRINT_ENABLED, false)
            .apply()
    }
    
    /**
     * Check if fingerprint unlock is enabled
     */
    fun isFingerprintEnabled(): Boolean {
        return securePrefs.getBoolean(KEY_FINGERPRINT_ENABLED, false)
    }
    
    /**
     * Set whether fingerprint unlock is enabled
     */
    fun setFingerprintEnabled(enabled: Boolean) {
        securePrefs.edit().putBoolean(KEY_FINGERPRINT_ENABLED, enabled).apply()
    }

    /**
     * Get auto lock timeout in minutes.
     * 0 = Immediately (default)
     * -1 = Never
     * >0 = Minutes
     */
    fun getAutoLockTimeout(): Int {
        return securePrefs.getInt(KEY_AUTO_LOCK_TIMEOUT, 0)
    }

    /**
     * Set auto lock timeout in minutes.
     */
    fun setAutoLockTimeout(minutes: Int) {
        securePrefs.edit().putInt(KEY_AUTO_LOCK_TIMEOUT, minutes).apply()
    }
}
