package com.freeme.cardbox.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.freeme.cardbox.data.AppDatabase
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CardListUiState(
    val cards: List<Card> = emptyList(),
    val banks: Map<Long, Bank> = emptyMap(),
    val selectedIds: Set<Long> = emptySet(),
    val isEditMode: Boolean = false,
    val isSearchMode: Boolean = false,
    val searchQuery: String = ""
)

class CardListViewModel(
    private val cardRepository: CardRepository,
    private val bankRepository: BankRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isSearchMode = MutableStateFlow(false)
    private val _isEditMode = MutableStateFlow(false)
    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())

    private val _allCards = cardRepository.getAllCards()
    private val _allBanks = bankRepository.getAllBanks()

    val uiState: StateFlow<CardListUiState> = combine(
        combine(_allCards, _allBanks, _searchQuery) { cards, banks, query ->
            Triple(cards, banks, query)
        },
        combine(_isSearchMode, _isEditMode, _selectedIds) { isSearch, isEdit, selected ->
            Triple(isSearch, isEdit, selected)
        }
    ) { (cards, banks, query), (isSearchMode, isEditMode, selectedIds) ->
        val bankMap = banks.associateBy { it.id }

        val filteredCards = if (query.isNotEmpty()) {
            cards.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.cardNumber.contains(query) ||
                it.holderName.contains(query, ignoreCase = true) ||
                (bankMap[it.bankId]?.name?.contains(query, ignoreCase = true) ?: false)
            }
        } else {
            cards
        }
        
        CardListUiState(
            cards = filteredCards,
            banks = bankMap,
            selectedIds = selectedIds,
            isEditMode = isEditMode,
            isSearchMode = isSearchMode,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CardListUiState()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearchMode(enabled: Boolean) {
        _isSearchMode.value = enabled
        if (!enabled) {
            _searchQuery.value = ""
        }
    }

    fun toggleEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
        if (!enabled) {
            _selectedIds.value = emptySet()
        }
    }

    fun toggleSelection(cardId: Long) {
        _selectedIds.update { current ->
            if (current.contains(cardId)) {
                current - cardId
            } else {
                current + cardId
            }
        }
        if (!_isEditMode.value && _selectedIds.value.isNotEmpty()) {
            _isEditMode.value = true
        } else if (_isEditMode.value && _selectedIds.value.isEmpty()) {
            // Optional: Auto exit edit mode if last item deselected? 
            // Usually keeping edit mode until explicit exit is better UX for multi-select
        }
    }

    fun selectAll(select: Boolean) {
        if (select) {
            val allIds = uiState.value.cards.map { it.id }.toSet()
            _selectedIds.value = allIds
        } else {
            _selectedIds.value = emptySet()
        }
    }

    fun deleteSelectedCards() {
        viewModelScope.launch {
            val ids = _selectedIds.value.toList()
            if (ids.isNotEmpty()) {
                cardRepository.deleteByIds(ids)
                toggleEditMode(false)
            }
        }
    }
}

class CardListViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CardListViewModel::class.java)) {
            val database = AppDatabase.getDatabase(context)
            val cardRepository = CardRepository(database.cardDao())
            val bankRepository = BankRepository(database.bankDao())
            @Suppress("UNCHECKED_CAST")
            return CardListViewModel(cardRepository, bankRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
