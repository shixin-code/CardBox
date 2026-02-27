package com.freeme.cardbox.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardDetailUiState(
    val card: Card? = null,
    val bank: Bank? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class CardDetailViewModel
    @Inject
    constructor(
        private val cardRepository: CardRepository,
        private val bankRepository: BankRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val cardId: Long = savedStateHandle.get<Long>("cardId") ?: 0L

        private val _uiState = MutableStateFlow(CardDetailUiState())
        val uiState: StateFlow<CardDetailUiState> = _uiState.asStateFlow()

        init {
            loadCard()
        }

        private fun loadCard() {
            viewModelScope.launch {
                if (cardId == 0L) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    return@launch
                }

                cardRepository.getCardByIdFlow(cardId).collectLatest { card ->
                    if (card != null) {
                        val bank = card.bankId?.let { bankRepository.getBankById(it) }
                        _uiState.value = CardDetailUiState(card = card, bank = bank, isLoading = false)
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    }
                }
            }
        }
    }
