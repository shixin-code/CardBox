package com.freeme.cardbox.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.components.BankSelectorSheet
import com.freeme.cardbox.ui.components.CreditCardPreview
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.viewmodel.AddCardUiState
import com.freeme.cardbox.ui.viewmodel.AddCardViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddCardScreen(
        viewModel: AddCardViewModel,
        onBackClick: () -> Unit,
        onSaveSuccess: () -> Unit,
        onDeleteSuccess: () -> Unit,
        onScanClick: () -> Unit
) {
        val uiState by viewModel.uiState.collectAsState()
        val context = LocalContext.current

        // 通过 CompositionLocal 获取在 MainActivity 中创建的 CardScanSheet
        val cardScanSheet = com.freeme.cardbox.LocalCardScanSheet.current

        // 设置扫描回调，用于接收扫描结果
        val activity = context as? com.freeme.cardbox.MainActivity
        LaunchedEffect(Unit) {
                activity?.onCardScanned = { pan, expiry, name ->
                        viewModel.processScannedCard(number = pan, expiry = expiry, name = name)
                }
        }

        // Handle Events
        LaunchedEffect(uiState.isSaved) {
                if (uiState.isSaved) {
                        Toast.makeText(
                                        context,
                                        context.getString(R.string.add_card_save_success),
                                        Toast.LENGTH_SHORT
                                )
                                .show()
                        onSaveSuccess()
                }
        }

        LaunchedEffect(uiState.isDeleted) {
                if (uiState.isDeleted) {
                        Toast.makeText(
                                        context,
                                        context.getString(R.string.add_card_delete_success),
                                        Toast.LENGTH_SHORT
                                )
                                .show()
                        onDeleteSuccess()
                }
        }

        LaunchedEffect(uiState.error) {
                uiState.error?.let {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearError()
                }
        }

        AddCardContent(
                uiState = uiState,
                onBackClick = onBackClick,
                onScanClick = { cardScanSheet?.present() },
                onSaveClick = viewModel::saveCard,
                onNameChange = viewModel::updateName,
                onCardNumberChange = viewModel::updateCardNumber,
                onExpiryDateChange = viewModel::updateExpiryDate,
                onCvvChange = viewModel::updateCvv,
                onHolderNameChange = viewModel::updateHolderName,
                onBankSelected = viewModel::selectBank,
                onAddBank = viewModel::addBank,
                onCreditLimitChange = viewModel::updateCreditLimit,
                onBillingDayChange = viewModel::updateBillingDay,
                onDueDayChange = viewModel::updateDueDay,
                onAddTag = viewModel::addTag,
                onRemoveTag = viewModel::removeTag,
                onDeleteClick = viewModel::deleteCard
        )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddCardContent(
        uiState: AddCardUiState,
        onBackClick: () -> Unit = {},
        onScanClick: () -> Unit = {},
        onSaveClick: () -> Unit = {},
        onNameChange: (String) -> Unit = {},
        onCardNumberChange: (String) -> Unit = {},
        onExpiryDateChange: (String) -> Unit = {},
        onCvvChange: (String) -> Unit = {},
        onHolderNameChange: (String) -> Unit = {},
        onBankSelected: (Bank) -> Unit = {},
        onAddBank: (Bank) -> Unit = {},
        onCreditLimitChange: (String) -> Unit = {},
        onBillingDayChange: (String) -> Unit = {},
        onDueDayChange: (String) -> Unit = {},
        onAddTag: (String) -> Unit = {},
        onRemoveTag: (String) -> Unit = {},
        onDeleteClick: () -> Unit = {}
) {
        val context = LocalContext.current
        var showBankSheet by remember { mutableStateOf(false) }
        var showAddTagDialog by remember { mutableStateOf(false) }
        var showDeleteConfirmDialog by remember { mutableStateOf(false) }
        var showAddBankDialog by remember { mutableStateOf(false) }

        if (showBankSheet) {
                BankSelectorSheet(
                        banks = uiState.availableBanks,
                        onDismissRequest = { showBankSheet = false },
                        onBankSelected = { bank ->
                                onBankSelected(bank)
                                showBankSheet = false
                        },
                        onAddBankClick = {
                                showBankSheet = false
                                showAddBankDialog = true
                        },
                        onManageBankClick = {
                                Toast.makeText(
                                                context,
                                                context.getString(
                                                        R.string.msg_manage_banks_not_implemented
                                                ),
                                                Toast.LENGTH_SHORT
                                        )
                                        .show()
                        }
                )
        }

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Text(
                                                text =
                                                        if (uiState.cardId != null)
                                                                stringResource(
                                                                        R.string.title_edit_card
                                                                )
                                                        else stringResource(R.string.title_add_card)
                                        )
                                },
                                navigationIcon = {
                                        IconButton(onClick = onBackClick) {
                                                Icon(
                                                        Icons.Default.Close,
                                                        contentDescription =
                                                                stringResource(R.string.cd_back)
                                                )
                                        }
                                },
                                actions = {
                                        IconButton(onClick = onScanClick) {
                                                Icon(
                                                        painter =
                                                                painterResource(
                                                                        id =
                                                                                R.drawable
                                                                                        .ic_photo_camera
                                                                ),
                                                        contentDescription =
                                                                stringResource(R.string.scan_card)
                                                )
                                        }
                                        IconButton(onClick = onSaveClick) {
                                                Icon(
                                                        Icons.Default.Check,
                                                        contentDescription =
                                                                stringResource(R.string.save)
                                                )
                                        }
                                },
                                colors =
                                        TopAppBarDefaults.topAppBarColors(
                                                containerColor = Color.Transparent
                                        )
                        )
                }
        ) { paddingValues ->
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .padding(paddingValues)
                                        .verticalScroll(rememberScrollState())
                                        .padding(16.dp)
                ) {
                        // Preview
                        val nameText =
                                uiState.name.ifEmpty { stringResource(R.string.preview_card_name) }
                        val numberText = uiState.cardNumber.ifEmpty { "0000 0000 0000 0000" }
                        val holderText =
                                uiState.holderName.ifEmpty {
                                        stringResource(R.string.preview_holder_name)
                                }
                        val expiryText =
                                uiState.expiryDate.ifEmpty {
                                        stringResource(R.string.preview_expiry_date)
                                }

                        val previewCard =
                                Card(
                                        id = 0,
                                        name = nameText,
                                        cardNumber = numberText,
                                        cardType = uiState.cardType,
                                        cardBrand = uiState.cardBrand,
                                        bankId = uiState.selectedBank?.id,
                                        holderName = holderText,
                                        expiryDate = expiryText,
                                        cvv = uiState.cvv,
                                        tags = emptyList(),
                                        createdAt = 0L,
                                        updatedAt = 0L
                                )
                        Box(modifier = Modifier.clickable { onScanClick() }) {
                                CreditCardPreview(card = previewCard, bank = uiState.selectedBank)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Name
                        OutlinedTextField(
                                value = uiState.name,
                                onValueChange = onNameChange,
                                label = { Text(stringResource(R.string.label_card_name)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Card Number
                        OutlinedTextField(
                                value = uiState.cardNumber,
                                onValueChange = onCardNumberChange,
                                label = { Text(stringResource(R.string.label_card_number)) },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions =
                                        KeyboardOptions(
                                                keyboardType = KeyboardType.Number,
                                                imeAction = ImeAction.Next
                                        ),
                                singleLine = true
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Expiry & CVV
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                var expiryValue by
                                        remember(uiState.expiryDate) {
                                                mutableStateOf(
                                                        TextFieldValue(
                                                                text = uiState.expiryDate,
                                                                selection =
                                                                        TextRange(
                                                                                uiState.expiryDate
                                                                                        .length
                                                                        )
                                                        )
                                                )
                                        }
                                OutlinedTextField(
                                        value = expiryValue,
                                        onValueChange = { newValue ->
                                                var filtered =
                                                        newValue.text.filter {
                                                                it.isDigit() || it == '/'
                                                        }
                                                if (filtered.length > 5) {
                                                        filtered = filtered.take(5)
                                                }
                                                // Automatically append '/' after 2 digits if typing
                                                // forward
                                                if (filtered.length == 2 &&
                                                                uiState.expiryDate.length < 2
                                                ) {
                                                        filtered += "/"
                                                }

                                                onExpiryDateChange(filtered)
                                                // If we modified the text (e.g. added '/'), ensure
                                                // cursor is at the end
                                                expiryValue =
                                                        newValue.copy(
                                                                text = filtered,
                                                                selection =
                                                                        TextRange(filtered.length)
                                                        )
                                        },
                                        label = {
                                                Text(
                                                        stringResource(
                                                                R.string.label_expiry_date_format
                                                        )
                                                )
                                        },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions =
                                                KeyboardOptions(
                                                        keyboardType = KeyboardType.Text,
                                                        imeAction = ImeAction.Next
                                                ),
                                        singleLine = true
                                )

                                var isCvvVisible by remember { mutableStateOf(false) }
                                OutlinedTextField(
                                        value = uiState.cvv,
                                        onValueChange = onCvvChange,
                                        label = { Text(stringResource(R.string.label_cvv)) },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions =
                                                KeyboardOptions(
                                                        keyboardType = KeyboardType.NumberPassword,
                                                        imeAction = ImeAction.Next
                                                ),
                                        visualTransformation =
                                                if (isCvvVisible) VisualTransformation.None
                                                else PasswordVisualTransformation(),
                                        trailingIcon = {
                                                IconButton(
                                                        onClick = { isCvvVisible = !isCvvVisible }
                                                ) {
                                                        Icon(
                                                                painter =
                                                                        painterResource(
                                                                                id =
                                                                                        if (isCvvVisible
                                                                                        )
                                                                                                R.drawable
                                                                                                        .ic_visibility_off
                                                                                        else
                                                                                                R.drawable
                                                                                                        .ic_visibility
                                                                        ),
                                                                contentDescription =
                                                                        if (isCvvVisible)
                                                                                stringResource(
                                                                                        R.string
                                                                                                .cd_hide_cvv
                                                                                )
                                                                        else
                                                                                stringResource(
                                                                                        R.string
                                                                                                .cd_show_cvv
                                                                                ),
                                                                modifier = Modifier.size(20.dp)
                                                        )
                                                }
                                        },
                                        singleLine = true
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Holder Name
                        OutlinedTextField(
                                value = uiState.holderName,
                                onValueChange = onHolderNameChange,
                                label = { Text(stringResource(R.string.label_holder_name)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions =
                                        KeyboardOptions(
                                                imeAction =
                                                        if (uiState.cardType == CardType.CREDIT)
                                                                ImeAction.Next
                                                        else ImeAction.Done
                                        )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bank Selector
                        Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                        value = uiState.selectedBank?.name ?: "",
                                        onValueChange = {},
                                        label = { Text(stringResource(R.string.label_bank)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = false,
                                        readOnly = true,
                                        leadingIcon = {
                                                val bank = uiState.selectedBank
                                                val resName = bank?.iconResName
                                                if (resName != null) {
                                                        val resId =
                                                                context.resources.getIdentifier(
                                                                        resName,
                                                                        "drawable",
                                                                        context.packageName
                                                                )
                                                        if (resId != 0) {
                                                                androidx.compose.foundation.Image(
                                                                        painter =
                                                                                painterResource(
                                                                                        resId
                                                                                ),
                                                                        contentDescription = null,
                                                                        modifier =
                                                                                Modifier.padding(
                                                                                                8.dp
                                                                                        )
                                                                                        .size(24.dp)
                                                                )
                                                        } else {
                                                                Icon(
                                                                        painterResource(
                                                                                R.drawable
                                                                                        .ic_bank_default
                                                                        ),
                                                                        null
                                                                )
                                                        }
                                                } else {
                                                        Icon(
                                                                painterResource(
                                                                        R.drawable.ic_bank_default
                                                                ),
                                                                null
                                                        )
                                                }
                                        },
                                        colors =
                                                androidx.compose.material3.TextFieldDefaults.colors(
                                                        disabledTextColor =
                                                                MaterialTheme.colorScheme.onSurface,
                                                        disabledContainerColor = Color.Transparent,
                                                        disabledIndicatorColor =
                                                                MaterialTheme.colorScheme.outline,
                                                        disabledLabelColor =
                                                                MaterialTheme.colorScheme
                                                                        .onSurfaceVariant
                                                )
                                )

                                Box(Modifier.matchParentSize().clickable { showBankSheet = true })
                        }

                        // Credit Card Specifics
                        if (uiState.cardType == CardType.CREDIT) {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                        stringResource(R.string.label_billing_settings),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                )

                                OutlinedTextField(
                                        value = uiState.creditLimit,
                                        onValueChange = onCreditLimitChange,
                                        label = {
                                                Text(stringResource(R.string.label_credit_limit))
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        keyboardOptions =
                                                KeyboardOptions(
                                                        keyboardType = KeyboardType.Number,
                                                        imeAction = ImeAction.Next
                                                ),
                                        prefix = { Text("¥ ") },
                                        singleLine = true
                                )

                                Row(
                                        Modifier.padding(top = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                        OutlinedTextField(
                                                value = uiState.billingDay,
                                                onValueChange = onBillingDayChange,
                                                label = {
                                                        Text(
                                                                stringResource(
                                                                        R.string.label_billing_day
                                                                )
                                                        )
                                                },
                                                modifier = Modifier.weight(1f),
                                                keyboardOptions =
                                                        KeyboardOptions(
                                                                keyboardType = KeyboardType.Number,
                                                                imeAction = ImeAction.Next
                                                        ),
                                                suffix = {
                                                        Text(stringResource(R.string.suffix_day))
                                                },
                                                singleLine = true
                                        )
                                        OutlinedTextField(
                                                value = uiState.dueDay,
                                                onValueChange = onDueDayChange,
                                                label = {
                                                        Text(stringResource(R.string.label_due_day))
                                                },
                                                modifier = Modifier.weight(1f),
                                                keyboardOptions =
                                                        KeyboardOptions(
                                                                keyboardType = KeyboardType.Number,
                                                                imeAction = ImeAction.Done
                                                        ),
                                                suffix = {
                                                        Text(stringResource(R.string.suffix_day))
                                                },
                                                singleLine = true
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Tags
                        Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                        stringResource(R.string.label_tags),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { showAddTagDialog = true }) {
                                        Icon(Icons.Default.Add, null)
                                        Text(stringResource(R.string.add_tag))
                                }
                        }

                        FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                                uiState.selectedTags.forEach { tag: String ->
                                        InputChip(
                                                selected = true,
                                                onClick = { onRemoveTag(tag) },
                                                label = { Text(tag) },
                                                trailingIcon = {
                                                        Icon(
                                                                Icons.Default.Close,
                                                                null,
                                                                modifier = Modifier.size(16.dp)
                                                        )
                                                },
                                                border = null,
                                                colors =
                                                        androidx.compose.material3.InputChipDefaults
                                                                .inputChipColors(
                                                                        selectedContainerColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .primary
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.1f
                                                                                        ),
                                                                        selectedLabelColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .primary,
                                                                        selectedTrailingIconColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .primary
                                                                )
                                        )
                                }
                        }

                        if (uiState.cardId != null) {
                                Spacer(modifier = Modifier.height(32.dp))
                                OutlinedButton(
                                        onClick = { showDeleteConfirmDialog = true },
                                        colors =
                                                ButtonDefaults.outlinedButtonColors(
                                                        contentColor =
                                                                MaterialTheme.colorScheme.error
                                                ),
                                        modifier = Modifier.fillMaxWidth()
                                ) {
                                        Icon(Icons.Default.Delete, null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.delete_card))
                                }
                        }

                        Spacer(modifier = Modifier.height(48.dp))
                }
        }

        // Dialogs
        if (showAddTagDialog) {
                AddTagDialog(
                        availableTags = uiState.allAvailableTags,
                        onDismiss = { showAddTagDialog = false },
                        onTagAdded = {
                                onAddTag(it)
                                showAddTagDialog = false
                        }
                )
        }

        if (showDeleteConfirmDialog) {
                AlertDialog(
                        onDismissRequest = { showDeleteConfirmDialog = false },
                        title = { Text(stringResource(R.string.delete_card)) },
                        text = { Text(stringResource(R.string.delete_card_confirm_message)) },
                        confirmButton = {
                                Button(
                                        onClick = {
                                                onDeleteClick()
                                                showDeleteConfirmDialog = false
                                        },
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor =
                                                                MaterialTheme.colorScheme.error
                                                )
                                ) { Text(stringResource(R.string.delete)) }
                        },
                        dismissButton = {
                                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                                        Text(stringResource(R.string.cancel))
                                }
                        }
                )
        }

        if (showAddBankDialog) {
                var bankName by remember { mutableStateOf("") }
                AlertDialog(
                        onDismissRequest = { showAddBankDialog = false },
                        title = { Text(stringResource(R.string.add_bank)) },
                        text = {
                                OutlinedTextField(
                                        value = bankName,
                                        onValueChange = { bankName = it },
                                        label = { Text(stringResource(R.string.label_bank_name)) },
                                        singleLine = true
                                )
                        },
                        confirmButton = {
                                Button(
                                        onClick = {
                                                if (bankName.isNotBlank()) {
                                                        // Simple bank creation, icon default
                                                        val newBank =
                                                                Bank(
                                                                        id = 0,
                                                                        name = bankName,
                                                                        code = "",
                                                                        iconResName = null
                                                                )
                                                        onAddBank(newBank)
                                                        showAddBankDialog = false
                                                }
                                        }
                                ) { Text(stringResource(R.string.confirm)) }
                        },
                        dismissButton = {
                                TextButton(onClick = { showAddBankDialog = false }) {
                                        Text(stringResource(R.string.cancel))
                                }
                        }
                )
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddTagDialog(availableTags: List<String>, onDismiss: () -> Unit, onTagAdded: (String) -> Unit) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.add_tag)) },
                text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                        value = text,
                                        onValueChange = { text = it },
                                        label = { Text(stringResource(R.string.label_tag_name)) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                )

                                if (availableTags.isNotEmpty()) {
                                        Text(
                                                text = stringResource(R.string.common_tags),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.fillMaxWidth()
                                        ) {
                                                availableTags.forEach { tag ->
                                                        androidx.compose.material3.SuggestionChip(
                                                                onClick = { onTagAdded(tag) },
                                                                label = { Text(tag) },
                                                                border = null,
                                                                colors =
                                                                        androidx.compose.material3
                                                                                .SuggestionChipDefaults
                                                                                .suggestionChipColors(
                                                                                        containerColor =
                                                                                                MaterialTheme
                                                                                                        .colorScheme
                                                                                                        .surfaceVariant
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.5f
                                                                                                        ),
                                                                                        labelColor =
                                                                                                MaterialTheme
                                                                                                        .colorScheme
                                                                                                        .onSurfaceVariant
                                                                                )
                                                        )
                                                }
                                        }
                                }
                        }
                },
                confirmButton = {
                        Button(onClick = { if (text.isNotBlank()) onTagAdded(text) }) {
                                Text(stringResource(R.string.confirm))
                        }
                },
                dismissButton = {
                        TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                }
        )
}

@Preview(showBackground = true)
@Composable
fun AddCardScreen_AddPreview() {
        CardBoxTheme {
                AddCardContent(
                        uiState =
                                AddCardUiState(
                                        name = "我的信用卡",
                                        cardNumber = "6214 8888 8888 8888",
                                        expiryDate = "12/28",
                                        holderName = "ZHANG SAN",
                                        cardType = CardType.CREDIT,
                                        cardBrand = CardBrand.UNIONPAY,
                                        selectedBank = Bank(1, "招商银行", "CMB", "ic_bank_cmb")
                                )
                )
        }
}

@Preview(showBackground = true)
@Composable
fun AddCardScreen_EditPreview() {
        CardBoxTheme {
                AddCardContent(
                        uiState =
                                AddCardUiState(
                                        cardId = 1L,
                                        name = "快捷支付卡",
                                        cardNumber = "4556 1234 5678 9012",
                                        expiryDate = "05/26",
                                        holderName = "LI SI",
                                        cardType = CardType.DEBIT,
                                        cardBrand = CardBrand.VISA,
                                        selectedBank = Bank(2, "中国工商银行", "ICBC", "ic_bank_icbc"),
                                        selectedTags = listOf("生活", "旅行")
                                )
                )
        }
}
