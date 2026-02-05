package com.freeme.cardbox

import android.app.Application
import com.stripe.android.PaymentConfiguration

class CardBoxApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Stripe
        PaymentConfiguration.init(
            applicationContext,
            "pk_test_12345" // Replace with your actual publishable key
        )
    }
}
