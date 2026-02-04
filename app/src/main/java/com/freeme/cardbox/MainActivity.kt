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

class MainActivity : AppCompatActivity() {

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                // 手机锁屏时，重置认证状态
                AppConfig.isSessionAuthenticated = false
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize language
        com.freeme.cardbox.util.LanguageManager.getInstance(this).initLanguage()
        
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
}