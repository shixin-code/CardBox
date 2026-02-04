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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.components.AddCardTypeSheet
import com.freeme.cardbox.ui.components.CardItem
import com.freeme.cardbox.ui.components.DrawerContent
import com.freeme.cardbox.ui.components.FilterSortBar
import com.freeme.cardbox.ui.viewmodel.CardListViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardListScreen(
    viewModel: CardListViewModel,
    onCardClick: (Long) -> Unit,
    onAddCardClick: (CardType) -> Unit,
    onMenuClick: () -> Unit // Kept for API compatibility, integrated with drawer locally
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    // Back Handling
    BackHandler(enabled = uiState.isSearchMode || uiState.isEditMode || drawerState.isOpen) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (uiState.isSearchMode) {
            viewModel.toggleSearchMode(false)
        } else if (uiState.isEditMode) {
            viewModel.toggleEditMode(false)
        }
    }
    
    var showAddCardSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            androidx.compose.material3.ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = Color(0xFF161B22), // Pass background color here
                drawerContentColor = Color.White
            ) {
                DrawerContent(
                    onSettingsClick = {
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (uiState.isSearchMode) {
                    SearchTopBar(
                        query = uiState.searchQuery,
                        onQueryChange = viewModel::updateSearchQuery,
                        onCloseSearch = { viewModel.toggleSearchMode(false) }
                    )
                } else if (uiState.isEditMode) {
                    SelectionTopBar(
                        selectedCount = uiState.selectedIds.size,
                        isAllSelected = uiState.selectedIds.size == uiState.cards.size && uiState.cards.isNotEmpty(),
                        onCloseSelection = { viewModel.toggleEditMode(false) },
                        onSelectAll = { viewModel.selectAll(uiState.selectedIds.size != uiState.cards.size) },
                        onDeleteClick = { showDeleteDialog = true }
                    )
                } else {
                    DefaultTopBar(
                        title = "我的卡包",
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onSearchClick = { viewModel.toggleSearchMode(true) }
                    )
                }
            },
            floatingActionButton = {
                if (!uiState.isEditMode && !uiState.isSearchMode) {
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
                // 过滤排序栏 (非编辑/搜索模式时显示)
                if (!uiState.isEditMode && !uiState.isSearchMode) {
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
                            message = if (uiState.searchQuery.isNotEmpty()) "没有找到相关卡片" else "暂无卡片，点击右下角添加"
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
    }
    
    // Dialogs (Outside Drawer, inside Screen)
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
fun DefaultTopBar(
    title: String,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = "Menu")
            }
        },
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit
) {
    TopAppBar(
        title = {
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("搜索卡片...") },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        navigationIcon = {
            IconButton(onClick = onCloseSearch) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear")
                }
            }
        }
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
