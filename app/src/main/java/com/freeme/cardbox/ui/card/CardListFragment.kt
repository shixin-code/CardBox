package com.freeme.cardbox.ui.card

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.freeme.cardbox.R
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.databinding.FragmentCardListBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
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
    private lateinit var bankRepository: BankRepository
    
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
        bankRepository = BankRepository(database.bankDao())
        
        setupToolbar()
        setupRecyclerView()
        setupSearch()
        setupFab()
        setupEditMode()
        observeBanks()
        observeCards()
        
        // 添加示例数据（仅用于测试）
        addSampleData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            // TODO: 打开侧边栏 (需要实现 DrawerLayout 或 BottomSheet)
            Toast.makeText(requireContext(), "菜单功能将在侧边栏实现", Toast.LENGTH_SHORT).show()
        }
        
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit_list -> {
                    enterEditMode()
                    true
                }
                else -> false
            }
        }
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
        // 编辑模式下可以隐藏 Toolbar 或者改变 Toolbar 状态，这里暂时保持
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
    
    private fun observeBanks() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                bankRepository.getAllBanks().collectLatest { banks ->
                    cardAdapter.setBanks(banks)
                }
            }
        }
    }

    private fun observeCards() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                cardRepository.getAllCards().collectLatest { cards ->
                    updateCardList(cards)
                }
            }
        }
    }
    
    private fun filterCards() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val flow = if (searchQuery.isNotEmpty()) {
                    cardRepository.searchCards(searchQuery)
                } else {
                    cardRepository.getAllCards()
                }
                
                flow.collectLatest { cards ->
                    updateCardList(cards)
                }
            }
        }
    }
    
    private fun updateCardList(cards: List<Card>) {
        cardAdapter.submitList(cards)
        
        // 安全地访问 binding，避免 Fragment 销毁后的 NPE
        _binding?.let { binding ->
            if (cards.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.cardRecyclerView.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.cardRecyclerView.visibility = View.VISIBLE
            }
        }
    }
    
    private fun addSampleData() {
        lifecycleScope.launch {
            // 检查是否已有数据
            val flow = cardRepository.getAllCards()
            // 简单的 check, collect一次
            // 注意：Flow是冷流，这里可能需要更严谨的检查，但作为示例数据加载，我们假设如果是第一次运行
            // 实际上这里的逻辑可以简化，仅在 cards 为空时插入
            // 由于上面已经有 observeCards 监听，这里单独起一个协程收集一次可能会有竞争，但问题不大
            
            // 为了避免复杂性，这里就不做自动插入了，依赖用户手动添加。
            // 或者：
            // 实际上原来的逻辑有点问题，它会在每次 observe 时都检查。
            // 这里我们就不修改太多，只是实现 clean 的逻辑。
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
