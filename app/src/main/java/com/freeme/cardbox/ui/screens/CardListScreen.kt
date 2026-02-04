package com.freeme.cardbox.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.components.AddCardTypeSheet
import com.freeme.cardbox.ui.components.CardItem
import com.freeme.cardbox.ui.components.FilterSortBar
import com.freeme.cardbox.ui.viewmodel.CardListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardListScreen(
    viewModel: CardListViewModel,
    onCardClick: (Long) -> Unit,
    onAddCardClick: (CardType) -> Unit,
    onSettingsClick: () -> Unit,
    onLockClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Back Handling for edit mode
    BackHandler(enabled = uiState.isEditMode) {
        viewModel.toggleEditMode(false)
    }
    
    var showAddCardSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (uiState.isEditMode) {
                SelectionTopBar(
                    selectedCount = uiState.selectedIds.size,
                    isAllSelected = uiState.selectedIds.size == uiState.cards.size && uiState.cards.isNotEmpty(),
                    onCloseSelection = { viewModel.toggleEditMode(false) },
                    onSelectAll = { viewModel.selectAll(uiState.selectedIds.size != uiState.cards.size) },
                    onDeleteClick = { showDeleteDialog = true }
                )
            } else {
                SimpleTopBar(
                    title = "我的卡包",
                    onSettingsClick = onSettingsClick,
                    onLockClick = onLockClick
                )
            }
        },

        floatingActionButton = {
            if (!uiState.isEditMode) {
                FloatingActionButton(onClick = { showAddCardSheet = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Card")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 过滤排序栏 (非编辑模式时显示)
            if (!uiState.isEditMode) {
                FilterSortBar(
                    banks = uiState.banks.values.toList(),
                    allTags = uiState.allTags,
                    selectedCardType = uiState.filterCardType,
                    selectedBankId = uiState.filterBankId,
                    selectedTag = uiState.filterTag,
                    sortType = uiState.sortType,
                    sortOrder = uiState.sortOrder,
                    onCardTypeChange = viewModel::setCardTypeFilter,
                    onBankChange = viewModel::setBankFilter,
                    onTagChange = viewModel::setTagFilter,
                    onSortChange = viewModel::setSort
                )
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (uiState.cards.isEmpty()) {
                    EmptyState(
                        modifier = Modifier.align(Alignment.Center),
                        message = "暂无卡片，点击右下角添加"
                    )
                } else {
                    BoxWithConstraints {
                        val minHeight = maxHeight + 1.dp
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .heightIn(min = minHeight)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.cards.forEach { card ->
                                val bank = uiState.banks[card.bankId]
                                CardItem(
                                    card = card,
                                    bank = bank,
                                    isEditMode = uiState.isEditMode,
                                    isSelected = uiState.selectedIds.contains(card.id),
                                    onCardClick = { onCardClick(card.id) },
                                    onCardLongClick = { 
                                        viewModel.toggleEditMode(true)
                                        viewModel.toggleSelection(card.id)
                                    },
                                    onSelectionChange = { viewModel.toggleSelection(card.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Dialogs
    if (showAddCardSheet) {
        AddCardTypeSheet(
            onDismissRequest = { showAddCardSheet = false },
            onCreditCardClick = { 
                showAddCardSheet = false
                onAddCardClick(CardType.CREDIT) 
            },
            onDebitCardClick = { 
                showAddCardSheet = false
                onAddCardClick(CardType.DEBIT) 
            }
        )
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("删除卡片") },
            text = { Text("确定要删除选中的 ${uiState.selectedIds.size} 张卡片吗？") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSelectedCards()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("取消") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTopBar(
    title: String,
    onSettingsClick: () -> Unit,
    onLockClick: () -> Unit
) {
    TopAppBar(
        title = { Text(title) },
        actions = {
            IconButton(onClick = onLockClick) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock App"
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionTopBar(
    selectedCount: Int,
    isAllSelected: Boolean,
    onCloseSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onDeleteClick: () -> Unit
) {
    TopAppBar(
        title = { Text("已选择 $selectedCount 项") },
        navigationIcon = {
            IconButton(onClick = onCloseSelection) {
                Icon(Icons.Default.Close, contentDescription = "Close Selection")
            }
        },
        actions = {
            IconButton(onClick = onSelectAll) {
                Icon(
                    imageVector = if (isAllSelected) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = if (isAllSelected) "Deselect All" else "Select All",
                    tint = if (isAllSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

@Composable
fun EmptyState(
    modifier: Modifier = Modifier,
    message: String
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_credit_card),
            contentDescription = null,
            modifier = Modifier.padding(bottom = 16.dp).size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
