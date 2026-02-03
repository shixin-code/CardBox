package com.freeme.cardbox.ui.card

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.freeme.cardbox.R
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.databinding.FragmentCardDetailBinding
import com.freeme.cardbox.ui.dialog.BankSelectorDialog
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle

/**
 * 卡片详情页面
 */
class CardDetailFragment : Fragment() {
    
    private var _binding: FragmentCardDetailBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var cardRepository: CardRepository
    private lateinit var bankRepository: BankRepository
    
    private var cardId: Long = 0
    private var currentCard: Card? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCardDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 获取卡片ID
        cardId = arguments?.getLong("cardId") ?: 0
        
        // 初始化仓库
        val database = AppDatabase.getDatabase(requireContext())
        cardRepository = CardRepository(database.cardDao())
        bankRepository = BankRepository(database.bankDao())
        
        setupToolbar()

        observeCard()
    }
    
    private fun setupToolbar() {
        // binding.toolbar.title = getString(R.string.title_card_detail) // Moved to displayCard
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    navigateToEdit()
                    true
                }
                else -> false
            }
        }
    }
    

    
    private fun observeCard() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                cardRepository.getCardByIdFlow(cardId).collectLatest { card ->
                    card?.let { 
                        currentCard = it
                        displayCard(it)
                    }
                }
            }
        }
    }
    
    private fun displayCard(card: Card) {
        // 安全地访问 binding
        val binding = _binding ?: return
        
        // 设置标题
        binding.toolbar.title = if (card.cardType == CardType.CREDIT) {
            getString(R.string.title_credit_card_detail)
        } else {
            getString(R.string.title_debit_card_detail)
        }

        // 设置卡片预览
        binding.previewCardNumber.text = formatCardNumberForPreview(card.cardNumber)
        binding.previewExpiryDate.text = card.expiryDate
        binding.previewHolderName.text = card.holderName.uppercase()
        
        // 设置卡片品牌 Logo
        when (card.cardBrand) {
            CardBrand.VISA -> binding.cardBrandLogo.setImageResource(R.drawable.ic_visa_logo)
            CardBrand.MASTERCARD -> binding.cardBrandLogo.setImageResource(R.drawable.ic_mastercard_logo)
            CardBrand.UNIONPAY -> binding.cardBrandLogo.setImageResource(R.drawable.ic_unionpay_logo)
            else -> binding.cardBrandLogo.setImageResource(R.drawable.ic_credit_card)
        }
        
        // 设置卡片名称
        setDetailRow(binding.cardNameRow.root, getString(R.string.label_card_name), card.name)
        
        // 设置银行
        viewLifecycleOwner.lifecycleScope.launch {
            val bank = card.bankId?.let { bankRepository.getBankById(it) }
            _binding?.let { binding ->
                if (bank != null) {
                    // 更新详情行
                    val bankRow = binding.bankRow.root
                    bankRow.findViewById<TextView>(R.id.labelText)?.text = getString(R.string.label_bank)
                    bankRow.findViewById<TextView>(R.id.valueText)?.text = bank.name
                    val logoResId = BankSelectorDialog.getBankLogoResId(requireContext(), bank)
                    bankRow.findViewById<android.widget.ImageView>(R.id.iconImage)?.setImageResource(logoResId)
                    
                    // 更新卡片预览中的银行信息
                    binding.previewBankLogo.setImageResource(logoResId)
                    binding.previewBankName.text = bank.name
                    binding.previewBankInfo.visibility = View.VISIBLE
                    binding.previewContentGroup.visibility = View.VISIBLE
                } else {
                    setDetailRow(binding.bankRow.root, getString(R.string.label_bank), "未设置")
                    binding.previewBankInfo.visibility = View.GONE
                }
            }
        }
        
        // 设置卡号（可复制）
        setupCopyableRow(
            binding.cardNumberRow.root,
            getString(R.string.label_card_number),
            formatCardNumber(card.cardNumber),
            card.cardNumber
        )
        
        // 设置有效期（只读，无按钮）
        setDetailRow(
            binding.expiryRow.root,
            getString(R.string.label_expiry_date),
            card.expiryDate
        )
        
        // 设置 CVV（显示/隐藏切换）
        setupCvvToggle(card.cvv)
        
        // 设置持卡人姓名（可复制）
        setupCopyableRow(
            binding.holderNameRow.root,
            getString(R.string.label_holder_name),
            card.holderName,
            card.holderName
        )
        
        // 信用卡专属设置
        if (card.cardType == CardType.CREDIT) {
            binding.billingSettingsCard.isVisible = true
            
            setDetailRow(
                binding.creditLimitRow.root,
                getString(R.string.label_credit_limit),
                card.creditLimit?.let { "¥${String.format("%,.2f", it)}" } ?: "未设置"
            )
            setDetailRow(
                binding.billingDayRow.root,
                getString(R.string.label_billing_day),
                card.billingDay?.let { getString(R.string.format_billing_day, it) } ?: "未设置"
            )
            setDetailRow(
                binding.dueDayRow.root,
                getString(R.string.label_due_day),
                card.dueDay?.let { getString(R.string.format_billing_day, it) } ?: "未设置"
            )
        } else {
            binding.billingSettingsCard.isVisible = false
        }
        
        // 设置标签
        binding.tagsChipGroup.removeAllViews()
        card.tags.forEach { tag ->
            val chip = Chip(requireContext()).apply {
                text = tag
                isClickable = false
                isCheckable = false
            }
            binding.tagsChipGroup.addView(chip)
        }
        
        // 点击卡片预览进入扫描页面
        binding.cardPreviewContainer.setOnClickListener {
            val bundle = Bundle().apply {
                putLong("cardId", cardId)
            }
            findNavController().navigate(R.id.action_cardDetail_to_scanCard, bundle)
        }
    }
    
    private fun setDetailRow(row: View, label: String, value: String) {
        row.findViewById<TextView>(R.id.labelText)?.text = label
        row.findViewById<TextView>(R.id.valueText)?.text = value
    }
    
    private fun setupCopyableRow(row: View, label: String, displayValue: String, copyValue: String) {
        row.findViewById<TextView>(R.id.labelText)?.text = label
        row.findViewById<TextView>(R.id.valueText)?.text = displayValue
        row.findViewById<ImageButton>(R.id.copyButton)?.setOnClickListener {
            copyToClipboard(label, copyValue)
        }
    }
    
    private var isCvvVisible = false
    
    private fun setupCvvToggle(cvv: String) {
        val row = binding.cvvRow.root
        row.findViewById<TextView>(R.id.labelText)?.text = getString(R.string.label_cvv)
        val valueText = row.findViewById<TextView>(R.id.valueText)
        val toggleButton = row.findViewById<ImageButton>(R.id.toggleButton)
        
        // 默认隐藏CVV
        valueText?.text = "•••"
        isCvvVisible = false
        
        toggleButton?.setOnClickListener {
            isCvvVisible = !isCvvVisible
            if (isCvvVisible) {
                valueText?.text = cvv
                toggleButton.setImageResource(R.drawable.ic_visibility_off)
            } else {
                valueText?.text = "•••"
                toggleButton.setImageResource(R.drawable.ic_visibility)
            }
        }
    }
    
    private fun copyToClipboard(label: String, value: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, value)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(requireContext(), R.string.msg_copied_to_clipboard, Toast.LENGTH_SHORT).show()
    }
    
    private fun formatCardNumber(cardNumber: String): String {
        return cardNumber.chunked(4).joinToString(" ")
    }

    private fun formatCardNumberForPreview(cardNumber: String): String {
        if (cardNumber.length < 4) return cardNumber
        val first4 = cardNumber.take(4)
        val last4 = cardNumber.takeLast(4)
        return "$first4 •••• •••• $last4"
    }
    
    private fun navigateToEdit() {
        val bundle = Bundle().apply {
            putLong("cardId", cardId)
            putString("cardType", currentCard?.cardType?.name)
        }
        findNavController().navigate(R.id.action_cardDetail_to_addCard, bundle)
    }
    
    
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
