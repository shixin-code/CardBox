package com.freeme.cardbox.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.CardType

// 排序类型
enum class SortType {
    NONE, BILLING_DAY, DUE_DAY
}

// 排序方向
enum class SortOrder {
    ASC, DESC
}

/**
 * 过滤排序栏组件
 */
@Composable
fun FilterSortBar(
    banks: List<Bank>,
    allTags: List<String>,
    selectedCardType: CardType?,
    selectedBankId: Long?,
    selectedTag: String?,
    sortType: SortType,
    sortOrder: SortOrder,
    onCardTypeChange: (CardType?) -> Unit,
    onBankChange: (Long?) -> Unit,
    onTagChange: (String?) -> Unit,
    onSortChange: (SortType, SortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧: 过滤项
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. 卡类型过滤
            FilterDropdownChip(
                label = when (selectedCardType) {
                    CardType.CREDIT -> "信用卡"
                    CardType.DEBIT -> "储蓄卡"
                    else -> "类型"
                },
                isSelected = selectedCardType != null
            ) { onDismiss ->
                DropdownMenuItem(
                    text = { Text("全部") },
                    onClick = { onCardTypeChange(null); onDismiss() }
                )
                DropdownMenuItem(
                    text = { Text("信用卡") },
                    onClick = { onCardTypeChange(CardType.CREDIT); onDismiss() }
                )
                DropdownMenuItem(
                    text = { Text("储蓄卡") },
                    onClick = { onCardTypeChange(CardType.DEBIT); onDismiss() }
                )
            }

            // 2. 银行过滤
            FilterDropdownChip(
                label = banks.find { it.id == selectedBankId }?.name ?: "银行",
                isSelected = selectedBankId != null
            ) { onDismiss ->
                DropdownMenuItem(
                    text = { Text("全部") },
                    onClick = { onBankChange(null); onDismiss() }
                )
                banks.forEach { bank ->
                    DropdownMenuItem(
                        text = { Text(bank.name) },
                        onClick = { onBankChange(bank.id); onDismiss() }
                    )
                }
            }

            // 3. 标签过滤
            FilterDropdownChip(
                label = selectedTag ?: "标签",
                isSelected = selectedTag != null
            ) { onDismiss ->
                DropdownMenuItem(
                    text = { Text("全部") },
                    onClick = { onTagChange(null); onDismiss() }
                )
                allTags.forEach { tag ->
                    DropdownMenuItem(
                        text = { Text(tag) },
                        onClick = { onTagChange(tag); onDismiss() }
                    )
                }
            }
        }

        // 右侧: 排序按钮
        SortButton(
            sortType = sortType,
            sortOrder = sortOrder,
            onSortChange = onSortChange
        )
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    dropdownContent: @Composable (onDismiss: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = MaterialTheme.shapes.small,
            color = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            else 
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            contentColor = if (isSelected)
                MaterialTheme.colorScheme.onPrimaryContainer
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            dropdownContent { expanded = false }
        }
    }
}

@Composable
private fun SortButton(
    sortType: SortType,
    sortOrder: SortOrder,
    onSortChange: (SortType, SortOrder) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_grid_view),
                contentDescription = "排序",
                tint = if (sortType != SortType.NONE) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("默认排序") },
                onClick = { 
                    onSortChange(SortType.NONE, SortOrder.ASC)
                    expanded = false 
                }
            )
            HorizontalDivider()
            
            // 账单日排序
            DropdownMenuItem(
                text = { Text("账单日 (升序)") },
                trailingIcon = { 
                    Icon(Icons.Default.KeyboardArrowUp, null, Modifier.size(16.dp)) 
                },
                onClick = { 
                    onSortChange(SortType.BILLING_DAY, SortOrder.ASC)
                    expanded = false 
                }
            )
            DropdownMenuItem(
                text = { Text("账单日 (降序)") },
                trailingIcon = { 
                    Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(16.dp)) 
                },
                onClick = { 
                    onSortChange(SortType.BILLING_DAY, SortOrder.DESC)
                    expanded = false 
                }
            )
            
            HorizontalDivider()
            
            // 还款日排序
            DropdownMenuItem(
                text = { Text("还款日 (升序)") },
                trailingIcon = { 
                    Icon(Icons.Default.KeyboardArrowUp, null, Modifier.size(16.dp)) 
                },
                onClick = { 
                    onSortChange(SortType.DUE_DAY, SortOrder.ASC)
                    expanded = false 
                }
            )
            DropdownMenuItem(
                text = { Text("还款日 (降序)") },
                trailingIcon = { 
                    Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(16.dp)) 
                },
                onClick = { 
                    onSortChange(SortType.DUE_DAY, SortOrder.DESC)
                    expanded = false 
                }
            )
        }
    }
}
