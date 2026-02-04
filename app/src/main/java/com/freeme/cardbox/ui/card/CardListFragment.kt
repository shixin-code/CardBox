package com.freeme.cardbox.ui.card

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.screens.CardListScreen
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.viewmodel.CardListViewModel
import com.freeme.cardbox.ui.viewmodel.CardListViewModelFactory

/**
 * 卡片列表页面 (Compose版)
 */
class CardListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CardBoxTheme {
                    // Create ViewModel
                    val viewModel: CardListViewModel = ViewModelProvider(
                        this@CardListFragment, 
                        CardListViewModelFactory(requireContext())
                    )[CardListViewModel::class.java]

                    CardListScreen(
                        viewModel = viewModel,
                        onCardClick = { cardId ->
                            val bundle = Bundle().apply { putLong("cardId", cardId) }
                            findNavController().navigate(R.id.action_cardList_to_cardDetail, bundle)
                        },
                        onAddCardClick = { cardType ->
                            val bundle = Bundle().apply { putString("cardType", cardType.name) }
                            findNavController().navigate(R.id.action_cardList_to_addCard, bundle)
                        },
                        onMenuClick = {
                            Toast.makeText(context, "菜单功能将在侧边栏实现", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}
