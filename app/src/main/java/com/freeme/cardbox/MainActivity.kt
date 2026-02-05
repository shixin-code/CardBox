package com.freeme.cardbox

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.freeme.cardbox.ui.navigation.CardBoxApp
import com.freeme.cardbox.ui.theme.CardBoxTheme
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.freeme.cardbox.util.AppConfig
import com.freeme.cardbox.util.SecurityManager

class MainActivity : AppCompatActivity() {

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                // 手机锁屏时，重置认证状态
                AppConfig.setAuthenticated(false)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize language
        com.freeme.cardbox.util.LanguageManager.getInstance(this).initLanguage()
        
        // Initialize theme
        com.freeme.cardbox.util.ThemeManager.getInstance(this).initTheme()
        
        // 注册锁屏监听
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        registerReceiver(screenOffReceiver, filter)

        // 启用边到边布局
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CardBoxTheme {
                CardBoxApp()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // 取消注册监听，避免内存泄漏
        unregisterReceiver(screenOffReceiver)
    }

    override fun onStop() {
        super.onStop()
        android.util.Log.d("CardBoxLock", "onStop called. Setting lastBackgroundTime.")
        AppConfig.lastBackgroundTime = System.currentTimeMillis()
        
        // 如果自动锁定设置为"立即"，则在后台时立即锁定
        val securityManager = SecurityManager.getInstance(this)
        if (securityManager.hasPassword()) {
            val timeoutMinutes = securityManager.getAutoLockTimeout()
            if (timeoutMinutes == 0) {
                android.util.Log.d("CardBoxLock", "onStop: Immediate lock - locking now.")
                AppConfig.setAuthenticated(false)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        android.util.Log.d("CardBoxLock", "onResume called.")
        
        val securityManager = SecurityManager.getInstance(this)
        
        // Skip if no password set
        if (!securityManager.hasPassword()) {
            android.util.Log.d("CardBoxLock", "onResume: No password set, skipping.")
            return
        }
        
        // Check auto-lock timeout
        val timeoutMinutes = securityManager.getAutoLockTimeout()
        android.util.Log.d("CardBoxLock", "onResume: timeoutMinutes=$timeoutMinutes")
        
        // -1 = Never lock
        if (timeoutMinutes == -1) {
            android.util.Log.d("CardBoxLock", "onResume: Never lock setting.")
            return
        }
        
        // Check time-based lock (positive timeout values)
        if (timeoutMinutes > 0 && AppConfig.lastBackgroundTime > 0) {
            val currentTime = System.currentTimeMillis()
            val timeDiffMillis = currentTime - AppConfig.lastBackgroundTime
            val timeoutMillis = timeoutMinutes * 60 * 1000L
            android.util.Log.d("CardBoxLock", "onResume: diff=${timeDiffMillis/1000}s, limit=${timeoutMinutes}min")
            
            if (timeDiffMillis > timeoutMillis) {
                android.util.Log.d("CardBoxLock", "onResume: Timeout exceeded. Locking.")
                AppConfig.setAuthenticated(false)
            }
        }
    }
}