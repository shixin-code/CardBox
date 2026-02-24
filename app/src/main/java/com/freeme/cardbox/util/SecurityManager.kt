package com.freeme.cardbox.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Security settings manager for app lock functionality. 密码使用 PBKDF2WithHmacSHA256
 * 哈希存储，兼容旧版明文密码自动迁移。
 */
class SecurityManager(context: Context) {

    private val masterKey =
            MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()

    private val securePrefs: SharedPreferences =
            EncryptedSharedPreferences.create(
                    context,
                    "security_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

    companion object {
        private const val KEY_PASSWORD = "protection_password"
        private const val KEY_PASSWORD_SALT = "protection_password_salt"
        private const val KEY_FINGERPRINT_ENABLED = "fingerprint_enabled"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_AUTO_LOCK_TIMEOUT =
                "auto_lock_timeout" // Values: -1 (Never), 0 (Immediate), >0 (Minutes)

        // PBKDF2 参数
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_KEY_LENGTH = 256
        private const val SALT_LENGTH = 16

        @Volatile private var INSTANCE: SecurityManager? = null

        fun getInstance(context: Context): SecurityManager {
            return INSTANCE
                    ?: synchronized(this) {
                        INSTANCE
                                ?: SecurityManager(context.applicationContext).also {
                                    INSTANCE = it
                                }
                    }
        }
    }

    // ==================== 密码哈希工具 ====================

    /** 生成随机盐值 */
    private fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)
        return salt
    }

    /** 使用 PBKDF2 对密码进行哈希 */
    private fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    // ==================== 公开 API ====================

    /** Check if app lock is enabled (password is set) */
    fun isLockEnabled(): Boolean {
        return securePrefs.getBoolean(KEY_LOCK_ENABLED, false)
    }

    /** Set whether lock is enabled */
    fun setLockEnabled(enabled: Boolean) {
        securePrefs.edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }

    /** Check if a password has been set */
    fun hasPassword(): Boolean {
        return securePrefs.getString(KEY_PASSWORD, null) != null
    }

    /** 设置密码（PBKDF2 哈希存储） */
    fun setPassword(password: String) {
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        securePrefs
                .edit()
                .putString(KEY_PASSWORD, hash)
                .putString(KEY_PASSWORD_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
                .putBoolean(KEY_LOCK_ENABLED, true)
                .apply()
    }

    /** 验证密码是否匹配。 兼容旧版明文密码：如果 salt 不存在，先尝试明文比较，成功后自动迁移为哈希格式。 */
    fun verifyPassword(password: String): Boolean {
        val storedPassword = securePrefs.getString(KEY_PASSWORD, null) ?: return false
        val saltBase64 = securePrefs.getString(KEY_PASSWORD_SALT, null)

        if (saltBase64 != null) {
            // 新格式：PBKDF2 哈希比较
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val inputHash = hashPassword(password, salt)
            return inputHash == storedPassword
        } else {
            // 旧格式：明文比较，验证成功后自动迁移
            if (storedPassword == password) {
                setPassword(password) // 自动升级为哈希格式
                return true
            }
            return false
        }
    }

    /** Clear the password and disable lock */
    fun clearPassword() {
        securePrefs
                .edit()
                .remove(KEY_PASSWORD)
                .remove(KEY_PASSWORD_SALT)
                .putBoolean(KEY_LOCK_ENABLED, false)
                .putBoolean(KEY_FINGERPRINT_ENABLED, false)
                .apply()
    }

    /** Check if fingerprint unlock is enabled */
    fun isFingerprintEnabled(): Boolean {
        return securePrefs.getBoolean(KEY_FINGERPRINT_ENABLED, false)
    }

    /** Set whether fingerprint unlock is enabled */
    fun setFingerprintEnabled(enabled: Boolean) {
        securePrefs.edit().putBoolean(KEY_FINGERPRINT_ENABLED, enabled).apply()
    }

    /** Get auto lock timeout in minutes. 0 = Immediately (default) -1 = Never >0 = Minutes */
    fun getAutoLockTimeout(): Int {
        return securePrefs.getInt(KEY_AUTO_LOCK_TIMEOUT, 0)
    }

    /** Set auto lock timeout in minutes. */
    fun setAutoLockTimeout(minutes: Int) {
        securePrefs.edit().putInt(KEY_AUTO_LOCK_TIMEOUT, minutes).apply()
    }
}
