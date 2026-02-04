package com.freeme.cardbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.freeme.cardbox.ui.navigation.CardBoxApp
import com.freeme.cardbox.ui.theme.CardBoxTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 启用边到边布局
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CardBoxTheme {
                CardBoxApp()
            }
        }
    }
}