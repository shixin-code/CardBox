package com.freeme.cardbox.ui.card

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.freeme.cardbox.R
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardTag
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.databinding.FragmentAddCardBinding
import com.freeme.cardbox.ui.dialog.BankSelectorDialog
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * 添加/编辑卡片页面
 */
class AddCardFragment : Fragment() {
    
    private var _binding: FragmentAddCardBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var cardRepository: CardRepository
    private lateinit var bankRepository: BankRepository
    
    private var cardId: Long? = null
    private var cardType: CardType = CardType.CREDIT
    private var selectedBankId: Long? = null
    private var selectedTags = mutableListOf<String>()
    private var banks: MutableList<Bank> = mutableListOf()
    
    private var existingCard: Card? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCardBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 解析参数
        cardId = arguments?.getLong("cardId")?.takeIf { it > 0 }
        cardType = arguments?.getString("cardType")?.let { 
            CardType.valueOf(it) 
        } ?: CardType.CREDIT
        
        // 初始化仓库
        val database = AppDatabase.getDatabase(requireContext())
        cardRepository = CardRepository(database.cardDao())
        bankRepository = BankRepository(database.bankDao())
        
        setupToolbar()
        setupCardPreview()
        setupTagChips()
        setupInputListeners()
        setupDeleteButton()

        // 使用单个协程按顺序加载数据，避免竞态条件
        viewLifecycleOwner.lifecycleScope.launch {
            // 1. 加载银行列表
            banks = bankRepository.getAllBanks().first().toMutableList()
            setupBankDropdown()
            
            // 2. 根据卡片类型显示/隐藏账务设置
            binding.billingSettingsContainer.isVisible = cardType == CardType.CREDIT
            
            // 3. 如果是编辑模式，加载现有数据
            cardId?.let { id ->
                cardRepository.getCardById(id)?.let { card ->
                    existingCard = card
                    populateForm(card)
                }
            }
        }
    }
    
    private fun setupToolbar() {
        binding.toolbar.title = if (cardId != null) {
            getString(R.string.edit)
        } else {
            if (cardType == CardType.CREDIT) {
                getString(R.string.add_credit_card)
            } else {
                getString(R.string.add_debit_card)
            }
        }
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_save -> {
                    saveCard()
                    true
                }
                else -> false
            }
        }
    }
    
    private fun setupCardPreview() {
        // 点击卡片预览区域进入扫描页面
        binding.cardPreviewContainer.setOnClickListener {
            val bundle = Bundle().apply {
                cardId?.let { putLong("cardId", it) }
            }
            findNavController().navigate(R.id.action_addCard_to_scanCard, bundle)
        }
    }
    
    private fun setupBankDropdown() {
        // 点击输入框或下拉箭头时弹出选择对话框
        binding.bankInput.isFocusable = false
        binding.bankInput.setOnClickListener {
            showBankSelectorDialog()
        }
        binding.bankLayout.setEndIconOnClickListener {
            showBankSelectorDialog()
        }
    }
    
    private fun showBankSelectorDialog() {
        BankSelectorDialog(
            context = requireContext(),
            banks = banks.toMutableList(),
            onBankSelected = { bank ->
                selectedBankId = bank.id
                binding.bankInput.setText(bank.name)
                // 更新银行 logo 显示
                updateBankLogo(bank)
            },
            onBankDeleted = { bank ->
                lifecycleScope.launch {
                    bankRepository.delete(bank)
                    banks = bankRepository.getAllBanks().first().toMutableList()
                }
            },
            onBankAdded = { bank ->
                lifecycleScope.launch {
                    val newId = bankRepository.insert(bank)
                    banks = bankRepository.getAllBanks().first().toMutableList()
                    // 自动选择新添加的银行
                    selectedBankId = newId
                    binding.bankInput.setText(bank.name)
                    updateBankLogo(bank.copy(id = newId))
                }
            }
        ).show()
    }
    
    private fun updateBankLogo(bank: Bank) {
        val logoResId = BankSelectorDialog.getBankLogoResId(requireContext(), bank)
        // 更新表单中的银行图标
        binding.bankLayout.setStartIconDrawable(logoResId)
        binding.bankLayout.setStartIconTintList(null)
        
        // 更新卡片预览中的银行信息
        binding.previewBankLogo.setImageResource(logoResId)
        binding.previewBankName.text = bank.name
        binding.previewBankInfo.visibility = View.VISIBLE
        binding.previewContentGroup.visibility = View.VISIBLE
        binding.scanHint.visibility = View.GONE
    }
    
    
    private fun setupTagChips() {
        refreshTagChips()
        
        // 添加标签按钮点击事件
        binding.addTagButton.setOnClickListener {
            showAddTagDialog()
        }
    }
    
    private fun refreshTagChips() {
        binding.tagsChipGroup.removeAllViews()
        
        // 显示已选标签（可删除）
        selectedTags.forEach { tagName ->
            val chip = Chip(requireContext()).apply {
                text = tagName
                isCloseIconVisible = true
                isCheckable = false
                textSize = 12f
                chipMinHeight = 28f.dpToPx()
                
                setOnCloseIconClickListener {
                    selectedTags.remove(tagName)
                    refreshTagChips()
                }
            }
            binding.tagsChipGroup.addView(chip)
        }
    }
    
    private fun showAddTagDialog() {
        // 获取未选择的预设标签
        val availablePresetTags = CardTag.PRESET_TAGS
            .map { it.name }
            .filter { !selectedTags.contains(it) }
        
        val options = availablePresetTags + "自定义..."
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("添加标签")
            .setItems(options.toTypedArray()) { _, which ->
                if (which < availablePresetTags.size) {
                    // 选择预设标签
                    selectedTags.add(availablePresetTags[which])
                    refreshTagChips()
                } else {
                    // 自定义标签
                    showCustomTagDialog()
                }
            }
            .show()
    }
    
    private fun showCustomTagDialog() {
        val input = com.google.android.material.textfield.TextInputEditText(requireContext()).apply {
            hint = "输入标签名称"
            setPadding(48, 32, 48, 32)
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("自定义标签")
            .setView(input)
            .setPositiveButton("添加") { _, _ ->
                val tagName = input.text?.toString()?.trim()
                if (!tagName.isNullOrEmpty() && !selectedTags.contains(tagName)) {
                    selectedTags.add(tagName)
                    refreshTagChips()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun Float.dpToPx(): Float {
        return this * resources.displayMetrics.density
    }
    
    private fun setupInputListeners() {
        // 卡号实时预览
        binding.cardNumberInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val cardNumber = s?.toString() ?: ""
                if (cardNumber.isNotEmpty()) {
                    binding.previewCardNumber.visibility = View.VISIBLE
                    binding.previewCardNumber.text = cardNumber.chunked(4).joinToString(" ")
                } else {
                    binding.previewCardNumber.visibility = View.GONE
                }
            }
        })
        
        // 有效期实时预览
        binding.expiryInput.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false
            
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isFormatting) return
                isFormatting = true
                
                val input = s?.toString()?.replace("/", "") ?: ""
                if (input.length >= 2) {
                    val formatted = "${input.substring(0, 2)}/${input.substring(2)}"
                    s?.replace(0, s.length, formatted)
                }
                
                val expiry = s?.toString() ?: ""
                if (expiry.isNotEmpty()) {
                    binding.previewExpiry.visibility = View.VISIBLE
                    binding.previewExpiry.text = expiry
                } else {
                    binding.previewExpiry.visibility = View.GONE
                }
                
                isFormatting = false
            }
        })
        
        // 持卡人姓名实时预览
        binding.holderNameInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val name = s?.toString() ?: ""
                if (name.isNotEmpty()) {
                    binding.previewHolderName.visibility = View.VISIBLE
                    binding.previewHolderName.text = name.uppercase()
                } else {
                    binding.previewHolderName.visibility = View.GONE
                }
            }
        })
    }
    
    // 数据已在 onViewCreated 中加载
    
    private fun populateForm(card: Card) {
        binding.cardNameInput.setText(card.name)
        binding.cardNumberInput.setText(card.cardNumber)
        binding.expiryInput.setText(card.expiryDate)
        binding.cvvInput.setText(card.cvv)
        binding.holderNameInput.setText(card.holderName)
        
        // 设置卡片预览
        updateCardPreview(card)
        
        // 设置银行
        card.bankId?.let { bankId ->
            val bank = banks.find { it.id == bankId }
            bank?.let {
                binding.bankInput.setText(it.name, false)
                selectedBankId = bankId
                updateBankLogo(it)
            }
        }
        
        // 设置账务信息（信用卡）
        if (card.cardType == CardType.CREDIT) {
            card.creditLimit?.let { 
                binding.creditLimitInput.setText(it.toString()) 
            }
            card.billingDay?.let { 
                binding.billingDayInput.setText(it.toString()) 
            }
            card.dueDay?.let { 
                binding.dueDayInput.setText(it.toString()) 
            }
        }
        
        // 设置标签
        selectedTags.clear()
        selectedTags.addAll(card.tags)
        setupTagChips()
    }
    
    private fun updateCardPreview(card: Card) {
        // 隐藏扫描提示，显示预览内容
        binding.scanHint.visibility = View.GONE
        binding.previewContentGroup.visibility = View.VISIBLE
        
        // 设置卡号（格式化显示）
        binding.previewCardNumber.text = formatCardNumberForPreview(card.cardNumber)
        
        // 设置持卡人姓名
        binding.previewHolderName.text = card.holderName.uppercase()
        
        // 设置有效期
        binding.previewExpiry.text = card.expiryDate
        
        // 设置卡片品牌 Logo
        when (card.cardBrand) {
            CardBrand.VISA -> binding.cardBrandLogo.setImageResource(R.drawable.ic_visa_logo)
            CardBrand.MASTERCARD -> binding.cardBrandLogo.setImageResource(R.drawable.ic_mastercard_logo)
            CardBrand.UNIONPAY -> binding.cardBrandLogo.setImageResource(R.drawable.ic_unionpay_logo)
            else -> binding.cardBrandLogo.setImageResource(R.drawable.ic_credit_card)
        }
    }
    
    private fun formatCardNumberForPreview(cardNumber: String): String {
        if (cardNumber.length < 4) return cardNumber
        val first4 = cardNumber.take(4)
        val last4 = cardNumber.takeLast(4)
        return "$first4 •••• •••• $last4"
    }
    
    private fun saveCard() {
        // 获取输入值
        val name = binding.cardNameInput.text?.toString()?.trim() ?: ""
        val cardNumber = binding.cardNumberInput.text?.toString()?.replace(" ", "") ?: ""
        val expiry = binding.expiryInput.text?.toString() ?: ""
        val cvv = binding.cvvInput.text?.toString() ?: ""
        val holderName = binding.holderNameInput.text?.toString()?.trim()?.uppercase() ?: ""
        
        // 验证必填字段
        if (name.isEmpty()) {
            binding.cardNameLayout.error = "请输入卡片名称"
            return
        }
        if (cardNumber.length < 13) {
            binding.cardNumberLayout.error = "请输入有效的卡号"
            return
        }
        if (expiry.length < 5) {
            binding.expiryLayout.error = "请输入有效期"
            return
        }
        if (cvv.length < 3) {
            binding.cvvLayout.error = "请输入CVV"
            return
        }
        if (holderName.isEmpty()) {
            binding.holderNameLayout.error = "请输入持卡人姓名"
            return
        }
        
        // 检测卡片品牌
        val cardBrand = detectCardBrand(cardNumber)
        
        // 获取信用卡额外信息
        val creditLimit = binding.creditLimitInput.text?.toString()?.toDoubleOrNull()
        val billingDay = binding.billingDayInput.text?.toString()?.toIntOrNull()
        val dueDay = binding.dueDayInput.text?.toString()?.toIntOrNull()
        
        // 创建或更新卡片
        val card = Card(
            id = cardId ?: 0,
            name = name,
            cardNumber = cardNumber,
            cardType = cardType,
            cardBrand = cardBrand,
            bankId = selectedBankId,
            holderName = holderName,
            expiryDate = expiry,
            cvv = cvv,
            creditLimit = if (cardType == CardType.CREDIT) creditLimit else null,
            billingDay = if (cardType == CardType.CREDIT) billingDay else null,
            dueDay = if (cardType == CardType.CREDIT) dueDay else null,
            tags = selectedTags,
            sortOrder = existingCard?.sortOrder ?: 0,
            createdAt = existingCard?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        
        lifecycleScope.launch {
            if (cardId != null) {
                cardRepository.update(card)
            } else {
                cardRepository.insert(card)
            }
            
            Toast.makeText(requireContext(), R.string.msg_card_saved, Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }
    
    private fun detectCardBrand(cardNumber: String): CardBrand {
        return when {
            cardNumber.startsWith("4") -> CardBrand.VISA
            cardNumber.startsWith("5") || cardNumber.startsWith("2") -> CardBrand.MASTERCARD
            cardNumber.startsWith("62") || cardNumber.startsWith("81") -> CardBrand.UNIONPAY
            cardNumber.startsWith("34") || cardNumber.startsWith("37") -> CardBrand.AMEX
            cardNumber.startsWith("35") -> CardBrand.JCB
            cardNumber.startsWith("6011") || cardNumber.startsWith("65") -> CardBrand.DISCOVER
            else -> CardBrand.OTHER
        }
    }
    
    private fun setupDeleteButton() {
        if (cardId != null) {
            binding.deleteButton.visibility = View.VISIBLE
            binding.deleteButton.setOnClickListener {
                showDeleteConfirmDialog()
            }
        } else {
            binding.deleteButton.visibility = View.GONE
        }
    }

    private fun showDeleteConfirmDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("删除卡片")
            .setMessage("确定要删除这张卡片吗？此操作不可撤销。")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    cardId?.let { cardRepository.deleteById(it) }
                    // Navigate back twice (to list) or just up? 
                    // Since we are in Edit (AddCardFragment), Up goes to Detail.
                    // But Detail will fail if card is gone? No, Detail observes flow.
                    // If card is deleted, Detail should probably exit.
                    // Or we navigate to CardList.
                    // Easier: Pop to CardList.
                    findNavController().popBackStack(R.id.cardListFragment, false)
                    Toast.makeText(requireContext(), R.string.msg_card_deleted, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
