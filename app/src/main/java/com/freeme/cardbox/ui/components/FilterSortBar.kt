package com.freeme.cardbox.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.CardType

// 排序类型
enum class SortType {
    NONE,
    BILLING_DAY,
    DUE_DAY,
}

// 排序方向
enum class SortOrder {
    ASC,
    DESC,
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
    onResetClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 左侧: 过滤项
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 1. 卡类型过滤
            FilterDropdownChip(
                label =
                    when (selectedCardType) {
                        CardType.CREDIT -> stringResource(R.string.card_type_credit)
                        CardType.DEBIT -> stringResource(R.string.card_type_debit)
                        else -> stringResource(R.string.sort_filter_type)
                    },
                isSelected = selectedCardType != null,
            ) { onDismiss ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.filter_all)) },
                    onClick = {
                        onCardTypeChange(null)
                        onDismiss()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.card_type_credit)) },
                    onClick = {
                        onCardTypeChange(CardType.CREDIT)
                        onDismiss()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.card_type_debit)) },
                    onClick = {
                        onCardTypeChange(CardType.DEBIT)
                        onDismiss()
                    },
                )
            }

            // 2. 银行过滤
            FilterDropdownChip(
                label = banks.find { it.id == selectedBankId }?.name ?: stringResource(R.string.label_bank_short),
                isSelected = selectedBankId != null,
            ) { onDismiss ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.filter_all)) },
                    onClick = {
                        onBankChange(null)
                        onDismiss()
                    },
                )
                banks.forEach { bank ->
                    DropdownMenuItem(
                        text = { Text(bank.name) },
                        onClick = {
                            onBankChange(bank.id)
                            onDismiss()
                        },
                    )
                }
            }

            // 3. 标签过滤
            FilterDropdownChip(
                label = selectedTag ?: stringResource(R.string.label_tags),
                isSelected = selectedTag != null,
            ) { onDismiss ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.filter_all)) },
                    onClick = {
                        onTagChange(null)
                        onDismiss()
                    },
                )
                allTags.forEach { tag ->
                    DropdownMenuItem(
                        text = { Text(tag) },
                        onClick = {
                            onTagChange(tag)
                            onDismiss()
                        },
                    )
                }
            }

            // 4. 重置按钮 (如果有过滤项被选中则显示)
            if (selectedCardType != null || selectedBankId != null || selectedTag != null) {
                IconButton(
                    onClick = onResetClick,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.reset_filters),
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 右侧: 排序按钮
        SortButton(
            sortType = sortType,
            sortOrder = sortOrder,
            onSortChange = onSortChange,
        )
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    dropdownContent: @Composable (onDismiss: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = MaterialTheme.shapes.small,
            color =
                if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                },
            contentColor =
                if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium,
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        MaterialTheme(
            shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp)),
        ) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                dropdownContent { expanded = false }
            }
        }
    }
}

@Composable
private fun SortButton(
    sortType: SortType,
    sortOrder: SortOrder,
    onSortChange: (SortType, SortOrder) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_grid_view),
                contentDescription = stringResource(R.string.cd_sort),
                tint =
                    if (sortType != SortType.NONE) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        }

        MaterialTheme(
            shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp)),
        ) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_default)) },
                    onClick = {
                        onSortChange(SortType.NONE, SortOrder.ASC)
                        expanded = false
                    },
                )
                HorizontalDivider()

                // 账单日排序
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_billing_day_asc)) },
                    trailingIcon = {
                        Icon(painterResource(R.drawable.ic_arrow_up), null, Modifier.size(16.dp))
                    },
                    onClick = {
                        onSortChange(SortType.BILLING_DAY, SortOrder.ASC)
                        expanded = false
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_billing_day_desc)) },
                    trailingIcon = {
                        Icon(painterResource(R.drawable.ic_arrow_down), null, Modifier.size(16.dp))
                    },
                    onClick = {
                        onSortChange(SortType.BILLING_DAY, SortOrder.DESC)
                        expanded = false
                    },
                )

                HorizontalDivider()

                // 还款日排序
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_due_day_asc)) },
                    trailingIcon = {
                        Icon(painterResource(R.drawable.ic_arrow_up), null, Modifier.size(16.dp))
                    },
                    onClick = {
                        onSortChange(SortType.DUE_DAY, SortOrder.ASC)
                        expanded = false
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_due_day_desc)) },
                    trailingIcon = {
                        Icon(painterResource(R.drawable.ic_arrow_down), null, Modifier.size(16.dp))
                    },
                    onClick = {
                        onSortChange(SortType.DUE_DAY, SortOrder.DESC)
                        expanded = false
                    },
                )
            }
        }
    }
}
