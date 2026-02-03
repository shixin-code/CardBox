package com.freeme.cardbox.ui.dialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.databinding.DialogBankSelectorBinding
import com.freeme.cardbox.databinding.DialogAddBankBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * 银行选择对话框
 */
class BankSelectorDialog(
    private val context: Context,
    private val banks: MutableList<Bank>,
    private val onBankSelected: (Bank) -> Unit,
    private val onBankDeleted: (Bank) -> Unit,
    private val onBankAdded: (Bank) -> Unit
) {
    private var isManageMode = false
    private lateinit var adapter: BankAdapter
    private lateinit var dialog: BottomSheetDialog
    private var filteredBanks = banks.toMutableList()
    
    fun show() {
        val binding = DialogBankSelectorBinding.inflate(LayoutInflater.from(context))
        
        adapter = BankAdapter(
            banks = filteredBanks,
            isManageMode = { isManageMode },
            onBankClick = { bank ->
                if (!isManageMode) {
                    onBankSelected(bank)
                    dialog.dismiss()
                }
            },
            onDeleteClick = { bank ->
                showDeleteConfirmDialog(bank)
            }
        )
        
        binding.bankList.layoutManager = LinearLayoutManager(context)
        binding.bankList.adapter = adapter
        
        binding.searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterBanks(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        
        binding.manageButton.setOnClickListener {
            isManageMode = !isManageMode
            binding.manageButton.setIconResource(if (isManageMode) R.drawable.ic_check else R.drawable.ic_edit)
            adapter.notifyDataSetChanged()
        }
        
        binding.addBankButton.setOnClickListener {
            showAddBankDialog()
        }
        
        dialog = BottomSheetDialog(context)
        dialog.setContentView(binding.root)
        dialog.show()
    }
    
    private fun filterBanks(query: String) {
        filteredBanks.clear()
        if (query.isEmpty()) {
            filteredBanks.addAll(banks)
        } else {
            val lowerCaseQuery = query.lowercase()
            banks.filterTo(filteredBanks) {
                it.name.lowercase().contains(lowerCaseQuery) || 
                it.code.lowercase().contains(lowerCaseQuery)
            }
        }
        adapter.notifyDataSetChanged()
    }
    
    private fun showDeleteConfirmDialog(bank: Bank) {
        MaterialAlertDialogBuilder(context)
            .setTitle("删除银行")
            .setMessage("确定要删除 ${bank.name} 吗？")
            .setPositiveButton("删除") { _, _ ->
                banks.remove(bank)
                filterBanks("") // 重置过滤
                onBankDeleted(bank)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun showAddBankDialog() {
        val binding = DialogAddBankBinding.inflate(LayoutInflater.from(context))
        
        // 添加未在列表中的内置银行作为快捷选项
        val existingCodes = banks.map { it.code }.toSet()
        val availableBuiltInBanks = Bank.PRESET_BANKS.filter { it.code !in existingCodes }
        
        availableBuiltInBanks.forEach { bank ->
            val chip = Chip(context).apply {
                text = bank.name
                isCheckable = true
                tag = bank
            }
            binding.builtInBanksGroup.addView(chip)
        }
        
        if (availableBuiltInBanks.isEmpty()) {
            binding.builtInHint.visibility = View.GONE
            binding.builtInBanksGroup.visibility = View.GONE
        }
        
        MaterialAlertDialogBuilder(context)
            .setTitle("添加银行")
            .setView(binding.root)
            .setPositiveButton("添加") { _, _ ->
                // 检查是否选择了内置银行
                val checkedChipId = binding.builtInBanksGroup.checkedChipId
                if (checkedChipId != View.NO_ID) {
                    val chip = binding.builtInBanksGroup.findViewById<Chip>(checkedChipId)
                    val selectedBank = chip.tag as Bank
                    banks.add(selectedBank)
                    filterBanks("") // 重置或根据当前搜索重新过滤比较复杂，这里简单重置
                    onBankAdded(selectedBank)
                } else {
                    // 自定义银行
                    val bankName = binding.bankNameInput.text?.toString()?.trim()
                    if (!bankName.isNullOrEmpty()) {
                        val newBank = Bank(
                            name = bankName,
                            code = "CUSTOM_${System.currentTimeMillis()}",
                            iconResName = null,
                            isBuiltIn = false
                        )
                        banks.add(newBank)
                        filterBanks("") // 重置
                        onBankAdded(newBank)
                    }
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private class BankAdapter(
        private val banks: List<Bank>,
        private val isManageMode: () -> Boolean,
        private val onBankClick: (Bank) -> Unit,
        private val onDeleteClick: (Bank) -> Unit
    ) : RecyclerView.Adapter<BankAdapter.ViewHolder>() {
        
        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val logo: ImageView = view.findViewById(R.id.bankLogo)
            val name: TextView = view.findViewById(R.id.bankName)
            val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)
        }
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_bank, parent, false)
            return ViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val bank = banks[position]
            holder.name.text = bank.name
            
            // 设置银行 logo
            val logoResId = getBankLogoResId(holder.itemView.context, bank)
            holder.logo.setImageResource(logoResId)
            
            // 管理模式显示删除按钮
            holder.deleteButton.visibility = if (isManageMode()) View.VISIBLE else View.GONE
            
            holder.itemView.setOnClickListener {
                onBankClick(bank)
            }
            
            holder.deleteButton.setOnClickListener {
                onDeleteClick(bank)
            }
        }
        
        override fun getItemCount() = banks.size
        
        private fun getBankLogoResId(context: Context, bank: Bank): Int {
            if (bank.iconResName != null) {
                val resId = context.resources.getIdentifier(
                    bank.iconResName, "drawable", context.packageName
                )
                if (resId != 0) return resId
            }
            return R.drawable.ic_bank_default
        }
    }
    
    companion object {
        fun getBankLogoResId(context: Context, bank: Bank?): Int {
            if (bank?.iconResName != null) {
                val resId = context.resources.getIdentifier(
                    bank.iconResName, "drawable", context.packageName
                )
                if (resId != 0) return resId
            }
            return R.drawable.ic_bank_default
        }
    }
}
