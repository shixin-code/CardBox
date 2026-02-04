package com.freeme.cardbox.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class CardDetailUiState(
    val card: Card? = null,
    val bank: Bank? = null,
    val isLoading: Boolean = true
)

class CardDetailViewModel(
    private val cardRepository: CardRepository,
    private val bankRepository: BankRepository,
    private val cardId: Long
) : ViewModel() {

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
                    _uiState.value = CardDetailUiState(
                        card = card,
                        bank = bank,
                        isLoading = false
                    )
                } else {
                     _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }
}

class CardDetailViewModelFactory(
    private val cardRepository: CardRepository,
    private val bankRepository: BankRepository,
    private val cardId: Long
) : ViewModelProvider.NewInstanceFactory() {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CardDetailViewModel::class.java)) {
            return CardDetailViewModel(cardRepository, bankRepository, cardId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
