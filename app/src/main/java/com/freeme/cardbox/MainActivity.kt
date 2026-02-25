package com.freeme.cardbox

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.core.view.WindowCompat
import com.freeme.cardbox.ui.navigation.CardBoxApp
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.util.AppConfig
import com.freeme.cardbox.util.SecurityManager
import com.stripe.android.stripecardscan.cardscan.CardScanSheet
import dagger.hilt.android.AndroidEntryPoint

// CompositionLocal 用于在 Compose 层级中传递 CardScanSheet
val LocalCardScanSheet = compositionLocalOf<CardScanSheet?> { null }

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    // CardScanSheet 必须在 Activity 的 STARTED 状态之前注册
    private var cardScanSheet: CardScanSheet? = null

    // 回调函数，将在 Compose 中设置
    var onCardScanned: ((pan: String, expiry: String?, name: String?) -> Unit)? = null

    private val screenOffReceiver =
            object : BroadcastReceiver() {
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

        // 在 STARTED 之前初始化 CardScanSheet (registerForActivityResult 要求)
        cardScanSheet =
                CardScanSheet.create(
                        from = this,
                        cardScanSheetResultCallback =
                                object : CardScanSheet.CardScanResultCallback {
                                    override fun onCardScanSheetResult(
                                            cardScanSheetResult:
                                                    com.stripe.android.stripecardscan.cardscan.CardScanSheetResult
                                    ) {
                                        when (cardScanSheetResult) {
                                            is com.stripe.android.stripecardscan.cardscan.CardScanSheetResult.Completed -> {
                                                val scannedCard = cardScanSheetResult.scannedCard
                                                onCardScanned?.invoke(scannedCard.pan, null, null)
                                            }
                                            is com.stripe.android.stripecardscan.cardscan.CardScanSheetResult.Canceled -> {
                                                // 用户取消
                                            }
                                            is com.stripe.android.stripecardscan.cardscan.CardScanSheetResult.Failed -> {
                                                android.widget.Toast.makeText(
                                                                this@MainActivity,
                                                                "扫描失败: ${cardScanSheetResult.error.message}",
                                                                android.widget.Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                            }
                                        }
                                    }
                                }
                )

        // 注册锁屏监听
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        registerReceiver(screenOffReceiver, filter)

        // 启用边到边布局
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CardBoxTheme {
                CompositionLocalProvider(LocalCardScanSheet provides cardScanSheet) { CardBoxApp() }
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
            android.util.Log.d(
                    "CardBoxLock",
                    "onResume: diff=${timeDiffMillis/1000}s, limit=${timeoutMinutes}min"
            )

            if (timeDiffMillis > timeoutMillis) {
                android.util.Log.d("CardBoxLock", "onResume: Timeout exceeded. Locking.")
                AppConfig.setAuthenticated(false)
            }
        }
    }
}
