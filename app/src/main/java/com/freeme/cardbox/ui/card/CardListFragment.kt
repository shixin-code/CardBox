package com.freeme.cardbox.ui.card

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.freeme.cardbox.R
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.databinding.FragmentCardListBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 卡片列表页面
 */
class CardListFragment : Fragment() {
    
    private var _binding: FragmentCardListBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var cardAdapter: CardAdapter
    private lateinit var cardRepository: CardRepository
    
    private var currentFilter: String = "all"
    private var searchQuery: String = ""
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCardListBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化数据库和仓库
        val database = AppDatabase.getDatabase(requireContext())
        cardRepository = CardRepository(database.cardDao())
        
        setupRecyclerView()
        setupSearch()
        setupFilterChips()
        setupFab()
        setupEditMode()
        observeCards()
        
        // 添加示例数据（仅用于测试）
        addSampleData()
    }
    
    private fun setupRecyclerView() {
        cardAdapter = CardAdapter(
            onCardClick = { card ->
                // 导航到卡片详情页
                val bundle = Bundle().apply {
                    putLong("cardId", card.id)
                }
                findNavController().navigate(R.id.action_cardList_to_cardDetail, bundle)
            },
            onCardLongClick = { _ ->
                // 长按进入编辑模式
                enterEditMode()
            }
        )
        
        binding.cardRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cardAdapter
        }
    }
    
    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString() ?: ""
                filterCards()
            }
        })
    }
    
    private fun setupFilterChips() {
        binding.filterChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                currentFilter = when (checkedIds[0]) {
                    R.id.chipAll -> "all"
                    R.id.chipPersonal -> "个人卡片"
                    R.id.chipWork -> "商务工作"
                    else -> "all"
                }
                filterCards()
            }
        }
    }
    
    private fun setupFab() {
        binding.addFab.setOnClickListener {
            showAddCardTypeDialog()
        }
    }
    
    private fun showAddCardTypeDialog() {
        val dialog = BottomSheetDialog(requireContext())
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_card_type, null)
        
        dialogView.findViewById<View>(R.id.creditCardOption)?.setOnClickListener {
            dialog.dismiss()
            navigateToAddCard(CardType.CREDIT)
        }
        
        dialogView.findViewById<View>(R.id.debitCardOption)?.setOnClickListener {
            dialog.dismiss()
            navigateToAddCard(CardType.DEBIT)
        }
        
        dialog.setContentView(dialogView)
        dialog.show()
    }
    
    private fun navigateToAddCard(cardType: CardType) {
        val bundle = Bundle().apply {
            putString("cardType", cardType.name)
        }
        findNavController().navigate(R.id.action_cardList_to_addCard, bundle)
    }
    
    private fun setupEditMode() {
        binding.deleteButton.setOnClickListener {
            val selectedIds = cardAdapter.selectedCards.toList()
            if (selectedIds.isNotEmpty()) {
                showDeleteConfirmDialog(selectedIds)
            }
        }
        
        binding.moveToTagButton.setOnClickListener {
            val selectedIds = cardAdapter.selectedCards.toList()
            if (selectedIds.isNotEmpty()) {
                showMoveToTagDialog(selectedIds)
            }
        }
    }
    
    private fun enterEditMode() {
        cardAdapter.isEditMode = true
        binding.editModeBottomBar.visibility = View.VISIBLE
        binding.addFab.visibility = View.GONE
    }
    
    fun exitEditMode() {
        cardAdapter.isEditMode = false
        binding.editModeBottomBar.visibility = View.GONE
        binding.addFab.visibility = View.VISIBLE
    }
    
    private fun showDeleteConfirmDialog(cardIds: List<Long>) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("删除卡片")
            .setMessage("确定要删除选中的 ${cardIds.size} 张卡片吗？此操作不可撤销。")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    cardRepository.deleteByIds(cardIds)
                    exitEditMode()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun showMoveToTagDialog(cardIds: List<Long>) {
        // TODO: 实现标签选择对话框
    }
    
    private fun observeCards() {
        lifecycleScope.launch {
            cardRepository.getAllCards().collectLatest { cards ->
                updateCardList(cards)
            }
        }
    }
    
    private fun filterCards() {
        lifecycleScope.launch {
            val flow = if (searchQuery.isNotEmpty()) {
                cardRepository.searchCards(searchQuery)
            } else if (currentFilter != "all") {
                cardRepository.getCardsByTag(currentFilter)
            } else {
                cardRepository.getAllCards()
            }
            
            flow.collectLatest { cards ->
                updateCardList(cards)
            }
        }
    }
    
    private fun updateCardList(cards: List<Card>) {
        cardAdapter.submitList(cards)
        
        // 显示/隐藏空状态
        if (cards.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.cardRecyclerView.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.cardRecyclerView.visibility = View.VISIBLE
        }
    }
    
    private fun addSampleData() {
        lifecycleScope.launch {
            // 检查是否已有数据
            cardRepository.getAllCards().collectLatest { cards ->
                if (cards.isEmpty()) {
                    // 添加示例卡片
                    val sampleCards = listOf(
                        Card(
                            name = "Chase Sapphire Reserve",
                            cardNumber = "4242424242424242",
                            cardType = CardType.CREDIT,
                            cardBrand = CardBrand.VISA,
                            bankId = 1,
                            holderName = "张三",
                            expiryDate = "12/28",
                            cvv = "123",
                            creditLimit = 50000.0,
                            billingDay = 15,
                            dueDay = 5,
                            tags = listOf("个人卡片", "日常购物")
                        ),
                        Card(
                            name = "招行工资卡",
                            cardNumber = "6225880123456789",
                            cardType = CardType.DEBIT,
                            cardBrand = CardBrand.UNIONPAY,
                            bankId = 1,
                            holderName = "张三",
                            expiryDate = "12/30",
                            cvv = "456",
                            balance = 15680.50,
                            tags = listOf("工资", "个人卡片")
                        ),
                        Card(
                            name = "工行信用卡",
                            cardNumber = "5555555555554444",
                            cardType = CardType.CREDIT,
                            cardBrand = CardBrand.MASTERCARD,
                            bankId = 2,
                            holderName = "张三",
                            expiryDate = "06/27",
                            cvv = "789",
                            creditLimit = 30000.0,
                            billingDay = 20,
                            dueDay = 10,
                            tags = listOf("商务工作")
                        )
                    )
                    
                    sampleCards.forEach { card ->
                        cardRepository.insert(card)
                    }
                }
                return@collectLatest
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
