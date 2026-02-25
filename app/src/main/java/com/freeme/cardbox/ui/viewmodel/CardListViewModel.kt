package com.freeme.cardbox.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import com.freeme.cardbox.ui.components.SortOrder
import com.freeme.cardbox.ui.components.SortType
import com.freeme.cardbox.util.AppConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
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
        val searchQuery: String = "",
        // Filter & Sort
        val allTags: List<String> = emptyList(),
        val filterCardType: CardType? = null,
        val filterBankId: Long? = null,
        val filterTag: String? = null,
        val sortType: SortType = SortType.NONE,
        val sortOrder: SortOrder = SortOrder.ASC
)

@HiltViewModel
class CardListViewModel
@Inject
constructor(
        private val cardRepository: CardRepository,
        private val bankRepository: BankRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isSearchMode = MutableStateFlow(false)
    private val _isEditMode = MutableStateFlow(false)
    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())

    // Filter & Sort states
    private val _filterCardType = MutableStateFlow<CardType?>(null)
    private val _filterBankId = MutableStateFlow<Long?>(null)
    private val _filterTag = MutableStateFlow<String?>(null)
    private val _sortType = MutableStateFlow(AppConfig.getSavedSortType())
    private val _sortOrder = MutableStateFlow(AppConfig.getSavedSortOrder())

    private val _allCards = cardRepository.getAllCards()
    private val _allBanks = bankRepository.getAllBanks()

    val uiState: StateFlow<CardListUiState> =
            combine(_allCards, _allBanks, _searchQuery, _isSearchMode, _isEditMode) {
                            cards,
                            banks,
                            query,
                            isSearchMode,
                            isEditMode ->
                        CardListInputs(cards, banks, query, isSearchMode, isEditMode)
                    }
                    .combine(
                            combine(_selectedIds, _filterCardType, _filterBankId, _filterTag) {
                                    sel,
                                    type,
                                    bank,
                                    tag ->
                                FilterState(sel, type, bank, tag)
                            }
                    ) { inputs, filter -> Pair(inputs, filter) }
                    .combine(combine(_sortType, _sortOrder) { type, order -> Pair(type, order) }) {
                            (inputs, filter),
                            (sortType, sortOrder) ->
                        val bankMap = inputs.banks.associateBy { it.id }

                        // 1. Apply text search filter
                        var filteredCards =
                                inputs.cards.filter { card ->
                                    val matchQuery =
                                            inputs.query.isEmpty() ||
                                                    card.name.contains(
                                                            inputs.query,
                                                            ignoreCase = true
                                                    ) ||
                                                    card.cardNumber.contains(inputs.query) ||
                                                    card.holderName.contains(
                                                            inputs.query,
                                                            ignoreCase = true
                                                    ) ||
                                                    (bankMap[card.bankId]?.name?.contains(
                                                            inputs.query,
                                                            ignoreCase = true
                                                    )
                                                            ?: false)

                                    val matchType =
                                            filter.cardType == null ||
                                                    card.cardType == filter.cardType
                                    val matchBank =
                                            filter.bankId == null || card.bankId == filter.bankId
                                    val matchTag =
                                            filter.tag == null || card.tags.contains(filter.tag)

                                    matchQuery && matchType && matchBank && matchTag
                                }

                        // 2. Apply sorting
                        filteredCards =
                                when (sortType) {
                                    SortType.BILLING_DAY -> {
                                        if (sortOrder == SortOrder.ASC)
                                                filteredCards.sortedBy {
                                                    it.billingDay ?: Int.MAX_VALUE
                                                }
                                        else
                                                filteredCards.sortedByDescending {
                                                    it.billingDay ?: Int.MIN_VALUE
                                                }
                                    }
                                    SortType.DUE_DAY -> {
                                        if (sortOrder == SortOrder.ASC)
                                                filteredCards.sortedBy {
                                                    it.dueDay ?: Int.MAX_VALUE
                                                }
                                        else
                                                filteredCards.sortedByDescending {
                                                    it.dueDay ?: Int.MIN_VALUE
                                                }
                                    }
                                    SortType.NONE -> filteredCards
                                }

                        // Collect all tags for filter dropdown
                        val allTags = inputs.cards.flatMap { it.tags }.distinct().sorted()

                        // Only include banks that have cards
                        val usedBankIds = inputs.cards.map { it.bankId }.toSet()
                        val filteredBankMap = bankMap.filterKeys { it in usedBankIds }

                        CardListUiState(
                                cards = filteredCards,
                                banks = filteredBankMap,
                                selectedIds = filter.selectedIds,
                                isEditMode = inputs.isEditMode,
                                isSearchMode = inputs.isSearchMode,
                                searchQuery = inputs.query,
                                allTags = allTags,
                                filterCardType = filter.cardType,
                                filterBankId = filter.bankId,
                                filterTag = filter.tag,
                                sortType = sortType,
                                sortOrder = sortOrder
                        )
                    }
                    .stateIn(
                            scope = viewModelScope,
                            started = SharingStarted.WhileSubscribed(5000),
                            initialValue = CardListUiState()
                    )

    // Helper data classes
    private data class CardListInputs(
            val cards: List<Card>,
            val banks: List<Bank>,
            val query: String,
            val isSearchMode: Boolean,
            val isEditMode: Boolean
    )

    private data class FilterState(
            val selectedIds: Set<Long>,
            val cardType: CardType?,
            val bankId: Long?,
            val tag: String?
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearchMode(enabled: Boolean) {
        _isSearchMode.value = enabled
        if (!enabled) {
            _searchQuery.value = ""
            clearFilters()
        }
    }

    // Filter & Sort setters
    fun setCardTypeFilter(type: CardType?) {
        _filterCardType.value = type
    }

    fun setBankFilter(bankId: Long?) {
        _filterBankId.value = bankId
    }

    fun setTagFilter(tag: String?) {
        _filterTag.value = tag
    }

    fun setSort(type: SortType, order: SortOrder) {
        _sortType.value = type
        _sortOrder.value = order
        AppConfig.saveSortPreference(type, order)
    }

    fun clearFilters() {
        _filterCardType.value = null
        _filterBankId.value = null
        _filterTag.value = null
        _sortType.value = SortType.NONE
        _sortOrder.value = SortOrder.ASC
        AppConfig.saveSortPreference(SortType.NONE, SortOrder.ASC)
    }

    fun resetFilters() {
        _filterCardType.value = null
        _filterBankId.value = null
        _filterTag.value = null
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

    fun deleteCard(cardId: Long) {
        viewModelScope.launch { cardRepository.deleteByIds(listOf(cardId)) }
    }
}
