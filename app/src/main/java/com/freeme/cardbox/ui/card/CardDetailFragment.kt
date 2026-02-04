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
import androidx.navigation.fragment.findNavController
import com.freeme.cardbox.R
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.ui.screens.CardDetailScreen
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.viewmodel.CardDetailViewModel
import com.freeme.cardbox.ui.viewmodel.CardDetailViewModelFactory

/**
 * 卡片详情页面 (Compose 迁移版)
 */
class CardDetailFragment : Fragment() {
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val cardId = arguments?.getLong("cardId") ?: 0L
        
        // 初始化仓库 (In a real app, use DI like Hilt)
        val context = requireContext()
        val database = AppDatabase.getDatabase(context)
        val cardRepository = CardRepository(database.cardDao())
        val bankRepository = BankRepository(database.bankDao())

        val viewModel: CardDetailViewModel by viewModels {
            CardDetailViewModelFactory(cardRepository, bankRepository, cardId)
        }

        return ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CardBoxTheme {
                    CardDetailScreen(
                        viewModel = viewModel,
                        onBackClick = { findNavController().navigateUp() },
                        onEditClick = { id ->
                            val bundle = Bundle().apply {
                                putLong("cardId", id)
                                // We might need to pass cardType name as string if the destination expects it
                                // checking previous code: putString("cardType", currentCard?.cardType?.name)
                                // We can get it from viewModel state if needed, but let's see if destination really needs it.
                                // It seems AddCardFragment might use it for title or logic.
                                // Ideally navigation should just pass ID.
                                // Let's try to pass just ID for now, or access VM state.
                                val card = viewModel.uiState.value.card
                                if (card != null) {
                                    putString("cardType", card.cardType.name)
                                }
                            }
                            findNavController().navigate(R.id.action_cardDetail_to_addCard, bundle)
                        },
                        onScanClick = { id ->
                            val bundle = Bundle().apply {
                                putLong("cardId", id)
                            }
                            findNavController().navigate(R.id.action_cardDetail_to_scanCard, bundle)
                        }
                    )
                }
            }
        }
    }
}

