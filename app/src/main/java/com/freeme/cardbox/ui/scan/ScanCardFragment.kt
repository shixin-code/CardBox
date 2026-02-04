package com.freeme.cardbox.ui.scan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.freeme.cardbox.ui.screens.ScanCardScreen
import com.freeme.cardbox.ui.theme.CardBoxTheme

/**
 * 扫描卡片页面 (Compose版)
 */
class ScanCardFragment : Fragment() {
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CardBoxTheme {
                    ScanCardScreen(
                        onBackClick = { findNavController().navigateUp() },
                        onManualInputClick = { findNavController().navigateUp() }
                    )
                }
            }
        }
    }
}
