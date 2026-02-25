package com.freeme.cardbox

import android.app.Application
import com.freeme.cardbox.util.AppConfig
import com.stripe.android.PaymentConfiguration
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CardBoxApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // 初始化全局配置
        AppConfig.init(applicationContext)

        // Initialize Stripe (key is injected via BuildConfig from gradle.properties)
        PaymentConfiguration.init(applicationContext, BuildConfig.STRIPE_PUBLISHABLE_KEY)
    }
}
