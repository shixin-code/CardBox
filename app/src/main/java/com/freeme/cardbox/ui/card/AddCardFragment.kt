package com.freeme.cardbox.ui.card

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import com.freeme.cardbox.R
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.ui.screens.AddCardScreen
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.viewmodel.AddCardViewModel
import com.freeme.cardbox.ui.viewmodel.AddCardViewModelFactory

/**
 * 添加/编辑卡片页面 (Compose 迁移版)
 */
class AddCardFragment : Fragment() {
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // 解析参数
        val cardId = arguments?.getLong("cardId")?.takeIf { it > 0 }
        val cardTypeStr = arguments?.getString("cardType")
        val cardType = if (cardTypeStr != null) {
            try {
                CardType.valueOf(cardTypeStr)
            } catch (e: Exception) {
                CardType.CREDIT // Fallback
            }
        } else {
            CardType.CREDIT
        }
        
        // 初始化仓库
        val context = requireContext()
        val database = AppDatabase.getDatabase(context)
        val cardRepository = CardRepository(database.cardDao())
        val bankRepository = BankRepository(database.bankDao())

        val viewModel: AddCardViewModel by viewModels {
            AddCardViewModelFactory(cardRepository, bankRepository, cardId, cardType)
        }

        return ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CardBoxTheme {
                    AddCardScreen(
                        viewModel = viewModel,
                        onBackClick = { findNavController().navigateUp() },
                        onSaveSuccess = { findNavController().navigateUp() },
                        onDeleteSuccess = { 
                            // Pop back to list
                            findNavController().popBackStack(R.id.cardListFragment, false) 
                        },
                        onScanClick = {
                             val bundle = Bundle().apply {
                                cardId?.let { putLong("cardId", it) }
                            }
                            findNavController().navigate(R.id.action_addCard_to_scanCard, bundle)
                        }
                    )
                }
            }
        }
    }
}
