package com.freeme.cardbox.ui.card

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.databinding.ItemCardBinding

/**
 * 卡片列表适配器
 */
class CardAdapter(
    private val onCardClick: (Card) -> Unit,
    private val onCardLongClick: (Card) -> Unit = {},
    private val onSelectionChanged: (Int) -> Unit = {}
) : ListAdapter<Card, CardAdapter.CardViewHolder>(CardDiffCallback()) {
    
    private var banksMap: Map<Long, Bank> = emptyMap()
    
    fun setBanks(banks: List<Bank>) {
        this.banksMap = banks.associateBy { it.id }
        notifyDataSetChanged()
    }

    private fun getBankLogoResId(context: android.content.Context, bankId: Long?): Int {
        val bank = bankId?.let { banksMap[it] }
        return if (bank != null) {
            com.freeme.cardbox.ui.dialog.BankSelectorDialog.getBankLogoResId(context, bank)
        } else {
            R.drawable.ic_bank_default
        }
    }
    
    // 是否处于编辑模式
    var isEditMode = false
        set(value) {
            field = value
            selectedCards.clear()
            notifyDataSetChanged()
        }
    
    // 选中的卡片ID集合
    val selectedCards = mutableSetOf<Long>()
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val binding = ItemCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CardViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    fun toggleSelection(cardId: Long) {
        if (selectedCards.contains(cardId)) {
            selectedCards.remove(cardId)
        } else {
            selectedCards.add(cardId)
        }
        notifyDataSetChanged()
        onSelectionChanged(selectedCards.size)
    }
    
    /**
     * 全选/取消全选
     */
    fun selectAll(select: Boolean) {
        if (select) {
            currentList.forEach { selectedCards.add(it.id) }
        } else {
            selectedCards.clear()
        }
        notifyDataSetChanged()
        onSelectionChanged(selectedCards.size)
    }
    
    private fun Int.dpToPx(context: android.content.Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }
    
    inner class CardViewHolder(
        private val binding: ItemCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(card: Card) {
            val context = binding.root.context
            
            // 设置卡片名称
            binding.cardNameText.text = card.name
            
            // 设置卡号（隐藏前面部分）
            binding.cardNumberText.text = card.getMaskedCardNumber()
            
            // 设置卡片类型标签
            when (card.cardType) {
                CardType.CREDIT -> {
                    binding.cardTypeBadge.text = context.getString(R.string.card_type_credit)
                    binding.cardTypeBadge.setBackgroundResource(R.drawable.bg_badge_credit)
                    binding.cardTypeBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.badge_credit_text_dark)
                    )
                }
                CardType.DEBIT -> {
                    binding.cardTypeBadge.text = context.getString(R.string.card_type_debit)
                    binding.cardTypeBadge.setBackgroundResource(R.drawable.bg_badge_debit)
                    binding.cardTypeBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.badge_debit_text_dark)
                    )
                }
            }
            
            // 设置银行 Logo
            val logoResId = getBankLogoResId(context, card.bankId)
            binding.cardBrandIcon.setImageResource(logoResId)
            if (logoResId == R.drawable.ic_bank_default) {
                binding.cardBrandIcon.imageTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.primary)
                )
            } else {
                binding.cardBrandIcon.imageTintList = null
            }
            
            // 编辑模式下的显示
            if (isEditMode) {
                binding.checkContainer.visibility = View.VISIBLE
                binding.dragHandle.visibility = View.VISIBLE
                binding.cardInfoContainer.visibility = View.GONE
                
                // 增加边距以适应选择框
                val params = binding.contentLayout.layoutParams as android.view.ViewGroup.MarginLayoutParams
                params.marginStart = 16.dpToPx(context)
                binding.contentLayout.layoutParams = params
                
                val isSelected = selectedCards.contains(card.id)
                if (isSelected) {
                    binding.checkCircle.setBackgroundResource(R.drawable.bg_check_circle_selected)
                    binding.checkIcon.visibility = View.VISIBLE
                    binding.selectionOverlay.visibility = View.VISIBLE
                } else {
                    binding.checkCircle.setBackgroundResource(R.drawable.bg_check_circle)
                    binding.checkIcon.visibility = View.GONE
                    binding.selectionOverlay.visibility = View.GONE
                }
            } else {
                binding.checkContainer.visibility = View.GONE
                binding.dragHandle.visibility = View.GONE
                binding.selectionOverlay.visibility = View.GONE
                
                // 恢复边距
                val params = binding.contentLayout.layoutParams as android.view.ViewGroup.MarginLayoutParams
                params.marginStart = 0
                binding.contentLayout.layoutParams = params
                
                // 显示状态信息（如有）
                if (card.cardType == CardType.CREDIT && card.dueDay != null) {
                    binding.cardInfoContainer.visibility = View.VISIBLE
                    // TODO: 计算还款日提醒
                } else {
                    binding.cardInfoContainer.visibility = View.GONE
                }
            }
            
            // 点击事件
            binding.root.setOnClickListener {
                if (isEditMode) {
                    toggleSelection(card.id)
                } else {
                    onCardClick(card)
                }
            }
            
            binding.root.setOnLongClickListener {
                onCardLongClick(card)
                true
            }
        }
    }
    
    class CardDiffCallback : DiffUtil.ItemCallback<Card>() {
        override fun areItemsTheSame(oldItem: Card, newItem: Card): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Card, newItem: Card): Boolean {
            return oldItem == newItem
        }
    }
}
