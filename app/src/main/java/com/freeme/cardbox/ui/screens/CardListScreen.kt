package com.freeme.cardbox.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
        onEditCardClick: (Long) -> Unit,
        onSettingsClick: () -> Unit,
        onLockClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Back Handling for edit mode
    BackHandler(enabled = uiState.isEditMode) { viewModel.toggleEditMode(false) }

    var showAddCardSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var cardToDelete by remember { mutableStateOf<com.freeme.cardbox.data.model.Card?>(null) }
    var revealedCardId by remember { mutableStateOf<Long?>(null) }
    var activeMenuCardId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
            topBar = {
                if (uiState.isEditMode) {
                    SelectionTopBar(
                            selectedCount = uiState.selectedIds.size,
                            isAllSelected =
                                    uiState.selectedIds.size == uiState.cards.size &&
                                            uiState.cards.isNotEmpty(),
                            onCloseSelection = {
                                viewModel.toggleEditMode(false)
                                revealedCardId = null
                            },
                            onSelectAll = {
                                viewModel.selectAll(uiState.selectedIds.size != uiState.cards.size)
                            },
                            onDeleteClick = { showDeleteDialog = true }
                    )
                } else {
                    SimpleTopBar(
                            title = stringResource(R.string.title_my_cards),
                            onSettingsClick = onSettingsClick,
                            onLockClick = onLockClick
                    )
                }
            },
            floatingActionButton = {
                if (!uiState.isEditMode) {
                    FloatingActionButton(onClick = { showAddCardSheet = true }) {
                        Icon(
                                Icons.Default.Add,
                                contentDescription = stringResource(R.string.cd_add_card)
                        )
                    }
                }
            }
    ) { paddingValues ->
        Column(
                modifier =
                        Modifier.fillMaxSize().padding(paddingValues).clickable(
                                        interactionSource =
                                                remember {
                                                    androidx.compose.foundation.interaction
                                                            .MutableInteractionSource()
                                                },
                                        indication = null
                                ) { if (revealedCardId != null) revealedCardId = null }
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
                        onSortChange = viewModel::setSort,
                        onResetClick = viewModel::resetFilters
                )
            }

            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                if (uiState.cards.isEmpty()) {
                    EmptyState(
                            modifier = Modifier.align(Alignment.Center),
                            message = stringResource(R.string.empty_state_message)
                    )
                } else {
                    LazyColumn(
                            modifier =
                                    Modifier.fillMaxSize().padding(horizontal = 16.dp).pointerInput(
                                                    Unit
                                            ) {
                                        detectTapGestures {
                                            if (revealedCardId != null) revealedCardId = null
                                        }
                                    },
                            contentPadding = PaddingValues(vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = uiState.cards, key = { it.id }) { card ->
                            val bank = uiState.banks[card.bankId]
                            CardItem(
                                    card = card,
                                    bank = bank,
                                    isEditMode = uiState.isEditMode,
                                    isSelected = uiState.selectedIds.contains(card.id),
                                    isRevealed = revealedCardId == card.id,
                                    onReveal = {
                                        revealedCardId = card.id
                                        activeMenuCardId = null
                                    },
                                    onCollapse = {
                                        if (revealedCardId == card.id) revealedCardId = null
                                    },
                                    onCardClick = {
                                        if (revealedCardId != null || activeMenuCardId != null) {
                                            revealedCardId = null
                                            activeMenuCardId = null
                                        } else {
                                            onCardClick(card.id)
                                        }
                                    },
                                    onCardLongClick = {
                                        revealedCardId = null
                                        activeMenuCardId = card.id
                                    },
                                    isMenuExpanded = activeMenuCardId == card.id,
                                    onMenuDismiss = { activeMenuCardId = null },
                                    onMultiSelectClick = {
                                        activeMenuCardId = null
                                        viewModel.toggleEditMode(true)
                                        viewModel.toggleSelection(card.id)
                                    },
                                    onCopyClick = {
                                        activeMenuCardId = null
                                        val clipboard =
                                                androidx.core.content.ContextCompat
                                                        .getSystemService(
                                                                context,
                                                                android.content
                                                                                .ClipboardManager::class
                                                                        .java
                                                        )
                                        val clip =
                                                android.content.ClipData.newPlainText(
                                                        context.getString(R.string.label_card_info),
                                                        "${bank?.name ?: ""} | ${card.holderName} | ${card.cardNumber}"
                                                )
                                        clipboard?.setPrimaryClip(clip)
                                        android.widget.Toast.makeText(
                                                        context,
                                                        context.getString(
                                                                R.string.format_copied_card,
                                                                "${bank?.name ?: ""} ${card.holderName} ${card.cardNumber}"
                                                        ),
                                                        android.widget.Toast.LENGTH_SHORT
                                                )
                                                .show()
                                    },
                                    onEditClick = {
                                        activeMenuCardId = null
                                        onEditCardClick(card.id)
                                    },
                                    onSelectionChange = { viewModel.toggleSelection(card.id) },
                                    onDeleteClick = {
                                        cardToDelete = it
                                        showDeleteDialog = true
                                        revealedCardId = null
                                        activeMenuCardId = null
                                    }
                            )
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
        val deleteCount = if (cardToDelete != null) 1 else uiState.selectedIds.size
        AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                    cardToDelete = null
                },
                title = { Text(stringResource(R.string.delete_card)) },
                text = {
                    Text(stringResource(R.string.delete_dialog_message_template, deleteCount))
                },
                confirmButton = {
                    Button(
                            onClick = {
                                if (cardToDelete != null) {
                                    // Single delete
                                    // We don't have single delete in VM exposed directly for list
                                    // screen usage conveniently
                                    // But we can assume we might need to add it or use select logic
                                    // Actually AddCardViewModel has deleteCard, but
                                    // CardListViewModel has deleteSelectedCards
                                    // Let's modify CardListViewModel to support deleting a specific
                                    // list of IDs or just update selection
                                    viewModel.deleteCard(cardToDelete!!.id)
                                } else {
                                    viewModel.deleteSelectedCards()
                                }
                                showDeleteDialog = false
                                cardToDelete = null
                            },
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                    )
                    ) { Text(stringResource(R.string.delete)) }
                },
                dismissButton = {
                    TextButton(
                            onClick = {
                                showDeleteDialog = false
                                cardToDelete = null
                            }
                    ) { Text(stringResource(R.string.cancel)) }
                }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTopBar(title: String, onSettingsClick: () -> Unit, onLockClick: () -> Unit) {
    TopAppBar(
            title = { Text(title) },
            actions = {
                IconButton(onClick = onLockClick) {
                    Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = stringResource(R.string.cd_lock_app)
                    )
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.action_settings)
                    )
                }
            },
            colors =
                    TopAppBarDefaults.topAppBarColors(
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
            title = { Text(stringResource(R.string.selection_title_template, selectedCount)) },
            navigationIcon = {
                IconButton(onClick = onCloseSelection) {
                    Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close_selection)
                    )
                }
            },
            actions = {
                IconButton(onClick = onSelectAll) {
                    Icon(
                            imageVector =
                                    if (isAllSelected) Icons.Default.CheckCircle
                                    else Icons.Outlined.CheckCircle,
                            contentDescription =
                                    if (isAllSelected) stringResource(R.string.cd_deselect_all)
                                    else stringResource(R.string.cd_select_all),
                            tint =
                                    if (isAllSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.cd_delete)
                    )
                }
            },
            colors =
                    TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
    )
}

@Composable
fun EmptyState(modifier: Modifier = Modifier, message: String) {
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
