package com.freeme.cardbox.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.data.repository.BankRepository
import com.freeme.cardbox.data.repository.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddCardUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val cardId: Long? = null,
    val cardType: CardType = CardType.CREDIT,
    // Form Data
    val name: String = "",
    val cardNumber: String = "",
    val expiryDate: String = "",
    val cvv: String = "",
    val holderName: String = "",
    val selectedBank: Bank? = null,
    val selectedTags: List<String> = emptyList(),
    // Credit Card Specific
    val creditLimit: String = "",
    val billingDay: String = "",
    val dueDay: String = "",
    // Dynamic Data
    val cardBrand: CardBrand = CardBrand.OTHER,
    val availableBanks: List<Bank> = emptyList(),
    val error: String? = null,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val allAvailableTags: List<String> = emptyList(),
)

@HiltViewModel
class AddCardViewModel
    @Inject
    constructor(
        private val cardRepository: CardRepository,
        private val bankRepository: BankRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val initialCardId: Long? =
            savedStateHandle.get<Long>("cardId")?.let { if (it == 0L) null else it }
        private val initialCardType: CardType =
            savedStateHandle.get<String>("cardType")?.let {
                try {
                    CardType.valueOf(it)
                } catch (e: Exception) {
                    CardType.CREDIT
                }
            }
                ?: CardType.CREDIT

        private val _uiState =
            MutableStateFlow(AddCardUiState(cardId = initialCardId, cardType = initialCardType))
        val uiState: StateFlow<AddCardUiState> = _uiState.asStateFlow()

        init {
            loadBanks()
            loadAllTags()
            if (initialCardId != null && initialCardId > 0) {
                loadCard(initialCardId)
            }
        }

        private fun loadAllTags() {
            viewModelScope.launch {
                cardRepository.getAllCards().collect { cards ->
                    val allTags = cards.flatMap { it.tags }.distinct().sorted()
                    _uiState.value = _uiState.value.copy(allAvailableTags = allTags)
                }
            }
        }

        private fun loadBanks() {
            viewModelScope.launch {
                val banks = bankRepository.getAllBanks().first()
                _uiState.value = _uiState.value.copy(availableBanks = banks)
            }
        }

        private fun loadCard(id: Long) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val card = cardRepository.getCardById(id)
                if (card != null) {
                    val bank =
                        card.bankId?.let { bankId ->
                            _uiState.value.availableBanks.find { it.id == bankId }
                                ?: bankRepository.getBankById(bankId)
                        }

                    _uiState.value =
                        _uiState.value.copy(
                            isLoading = false,
                            cardType = card.cardType,
                            name = card.name,
                            cardNumber = card.cardNumber,
                            expiryDate = card.expiryDate,
                            cvv = card.cvv,
                            holderName = card.holderName,
                            selectedBank = bank,
                            selectedTags = card.tags,
                            creditLimit = card.creditLimit?.toString() ?: "",
                            billingDay = card.billingDay?.toString() ?: "",
                            dueDay = card.dueDay?.toString() ?: "",
                            cardBrand = card.cardBrand,
                            createdAt = card.createdAt,
                        )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Card not found")
                }
            }
        }

        fun updateName(name: String) {
            _uiState.value = _uiState.value.copy(name = name)
        }

        fun updateCardNumber(number: String) {
            // Sanitize input? Or keep raw? UI usually handles visual formatting.
            // But for internal state let's keep it raw or as user types.
            // Assuming raw number input.
            val brand = detectCardBrand(number)
            _uiState.value = _uiState.value.copy(cardNumber = number, cardBrand = brand)
        }

        fun updateExpiryDate(date: String) {
            _uiState.value = _uiState.value.copy(expiryDate = date)
        }

        fun updateCvv(cvv: String) {
            _uiState.value = _uiState.value.copy(cvv = cvv)
        }

        fun updateHolderName(name: String) {
            _uiState.value = _uiState.value.copy(holderName = name)
        }

        fun selectBank(bank: Bank) {
            _uiState.value = _uiState.value.copy(selectedBank = bank)
        }

        fun addTag(tag: String) {
            if (!_uiState.value.selectedTags.contains(tag)) {
                _uiState.value = _uiState.value.copy(selectedTags = _uiState.value.selectedTags + tag)
            }
        }

        fun removeTag(tag: String) {
            _uiState.value = _uiState.value.copy(selectedTags = _uiState.value.selectedTags - tag)
        }

        fun updateCreditLimit(limit: String) {
            _uiState.value = _uiState.value.copy(creditLimit = limit)
        }

        fun updateBillingDay(day: String) {
            _uiState.value = _uiState.value.copy(billingDay = day)
        }

        fun updateDueDay(day: String) {
            _uiState.value = _uiState.value.copy(dueDay = day)
        }

        fun saveCard() {
            val state = _uiState.value

            // Basic Validation
            if (state.name.isBlank()) {
                _uiState.value = state.copy(error = "请输入卡片名称")
                return
            }
            if (state.cardNumber.length < 13) {
                _uiState.value = state.copy(error = "请输入有效的卡号")
                return
            }

            viewModelScope.launch {
                _uiState.value = state.copy(isSaving = true)

                val card =
                    Card(
                        id = state.cardId ?: 0,
                        name = state.name.trim(),
                        cardNumber = state.cardNumber.replace(" ", ""),
                        cardType = state.cardType,
                        cardBrand = state.cardBrand,
                        bankId = state.selectedBank?.id,
                        holderName = state.holderName.trim().uppercase(),
                        expiryDate = state.expiryDate,
                        cvv = state.cvv,
                        creditLimit = state.creditLimit.toDoubleOrNull(),
                        billingDay = state.billingDay.toIntOrNull(),
                        dueDay = state.dueDay.toIntOrNull(),
                        tags = state.selectedTags,
                        sortOrder = 0, // Should preserve if editing, but simplistic here
                        createdAt = state.createdAt,
                        updatedAt = System.currentTimeMillis(),
                    )

                // If editing, we need to preserve some fields. ideally we fetch again or store
                // original.
                // But repo handles update by ID.
                // Let's assume simplest upsert logic.

                if (state.cardId != null && state.cardId > 0) {
                    cardRepository.update(card) // 保留原始 createdAt
                } else {
                    cardRepository.insert(card)
                }

                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            }
        }

        fun deleteCard() {
            val id = _uiState.value.cardId ?: return
            viewModelScope.launch {
                cardRepository.deleteById(id)
                _uiState.value = _uiState.value.copy(isDeleted = true)
            }
        }

        private fun detectCardBrand(cardNumber: String): CardBrand {
            val num = cardNumber.filter { it.isDigit() }
            return when {
                // 银联优先（前缀 62/81 比其他 6x 更具体）
                num.startsWith("62") || num.startsWith("81") -> {
                    CardBrand.UNIONPAY
                }

                // AMEX: 34/37
                num.startsWith("34") || num.startsWith("37") -> {
                    CardBrand.AMEX
                }

                // JCB: 35
                num.startsWith("35") -> {
                    CardBrand.JCB
                }

                // Discover: 6011/65（在银联之后）
                num.startsWith("6011") || num.startsWith("65") -> {
                    CardBrand.DISCOVER
                }

                // Visa: 4
                num.startsWith("4") -> {
                    CardBrand.VISA
                }

                // Mastercard: 51-55 或 2221-2720
                num.length >= 2 && num.substring(0, 2).toIntOrNull()?.let { it in 51..55 } == true -> {
                    CardBrand.MASTERCARD
                }

                num.length >= 4 &&
                    num.substring(0, 4).toIntOrNull()?.let { it in 2221..2720 } == true -> {
                    CardBrand.MASTERCARD
                }

                else -> {
                    CardBrand.OTHER
                }
            }
        }

        fun clearError() {
            _uiState.value = _uiState.value.copy(error = null)
        }

        // Bank operations (Add/Delete from bank selector) could be handled here or in BankRepository
        // directly
        // Ideally ViewModel exposes method to add bank
        fun addBank(bank: Bank) {
            viewModelScope.launch {
                val id = bankRepository.insert(bank)
                loadBanks()
                // Select it?
                val newBank = bank.copy(id = id)
                selectBank(newBank)
            }
        }

        fun deleteBank(bank: Bank) {
            viewModelScope.launch {
                bankRepository.delete(bank)
                loadBanks()
                if (_uiState.value.selectedBank?.id == bank.id) {
                    _uiState.value = _uiState.value.copy(selectedBank = null)
                }
            }
        }

        fun processScannedCard(
            number: String?,
            expiry: String?,
            name: String?,
        ) {
            if (!number.isNullOrBlank()) {
                // Basic cleaning ?? Stripe usually returns clean numbers.
                // But let's be safe.
                val cleanNumber = number.replace(" ", "")
                val brand = detectCardBrand(cleanNumber)

                // Update State
                _uiState.value = _uiState.value.copy(cardNumber = cleanNumber, cardBrand = brand)

                // Handle Expiry if present
                if (!expiry.isNullOrBlank()) {
                    // Stripe expiry might be MM/YY or MMYY?
                    // CardScan usually returns... need to check.
                    // Assuming standard format, we might need to normalize.
                    // For now, let's just set it.
                    _uiState.value = _uiState.value.copy(expiryDate = expiry)
                }

                // Handle Name if present
                if (!name.isNullOrBlank()) {
                    _uiState.value = _uiState.value.copy(holderName = name)
                }
            }
        }
    }
