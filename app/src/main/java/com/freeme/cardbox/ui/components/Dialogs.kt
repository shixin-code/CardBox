package com.freeme.cardbox.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.theme.CardCreditBgStart
import com.freeme.cardbox.ui.theme.CardDebitBgStart
import com.freeme.cardbox.ui.theme.DividerDark
import com.freeme.cardbox.ui.theme.TextHint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardTypeSheet(
        onDismissRequest: () -> Unit,
        onCreditCardClick: () -> Unit,
        onDebitCardClick: () -> Unit,
        sheetState: SheetState = rememberModalBottomSheetState()
) {
    ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            dragHandle = null // Custom drag handle or none
    ) {
        Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
            Text(
                    text = stringResource(R.string.dialog_title_select_card_type),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 24.dp)
            )

            CardTypeOption(
                    title = stringResource(R.string.card_type_credit),
                    subtitle = stringResource(R.string.desc_card_type_credit),
                    iconResId = R.drawable.ic_credit_card, // Assuming same icon
                    iconBgColor = CardCreditBgStart, // Blue
                    onClick = onCreditCardClick
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DividerDark)

            CardTypeOption(
                    title = stringResource(R.string.card_type_debit),
                    subtitle = stringResource(R.string.desc_card_type_debit),
                    iconResId = R.drawable.ic_credit_card, // Reusing icon
                    iconBgColor = CardDebitBgStart, // Green
                    onClick = onDebitCardClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CardTypeOption(
        title: String,
        subtitle: String,
        iconResId: Int,
        iconBgColor: Color,
        onClick: () -> Unit
) {
    Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
                modifier = Modifier.size(48.dp).background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
        ) {
            Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = subtitle, fontSize = 14.sp, color = TextHint)
        }

        Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = TextHint
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankSelectorSheet(
        banks: List<Bank>,
        onDismissRequest: () -> Unit,
        onBankSelected: (Bank) -> Unit,
        onAddBankClick: () -> Unit,
        onManageBankClick: () -> Unit,
        sheetState: SheetState = rememberModalBottomSheetState()
) {
    ModalBottomSheet(onDismissRequest = onDismissRequest, sheetState = sheetState) {
        BankSelectorContent(
                banks = banks,
                onBankSelected = onBankSelected,
                onAddBankClick = onAddBankClick,
                onManageBankClick = onManageBankClick
        )
    }
}

@Composable
fun BankSelectorContent(
        banks: List<Bank>,
        onBankSelected: (Bank) -> Unit,
        onAddBankClick: () -> Unit,
        onManageBankClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredBanks =
            remember(banks, searchQuery) {
                if (searchQuery.isEmpty()) banks
                else banks.filter { it.name.contains(searchQuery, ignoreCase = true) }
            }

    Column(modifier = Modifier.padding(16.dp).fillMaxWidth().height(500.dp)) {
        // Header
        Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text(
                    text = stringResource(R.string.dialog_title_select_bank),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onAddBankClick) {
                Icon(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = stringResource(R.string.cd_add_bank),
                        tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onManageBankClick) {
                Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = stringResource(R.string.cd_manage_banks),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Search Bar
        OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                placeholder = { Text(stringResource(R.string.hint_search_bank)) },
                leadingIcon = {
                    Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = null
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
        )

        // List
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filteredBanks) { bank -> BankItem(bank = bank, onBankClick = onBankSelected) }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BankSelectorPreview() {
    CardBoxTheme {
        val sampleBanks =
                listOf(
                        Bank(1, "招商银行", "CMB", "ic_bank_cmb"),
                        Bank(2, "中国工商银行", "ICBC", "ic_bank_icbc"),
                        Bank(3, "建设银行", "CCB", "ic_bank_ccb"),
                        Bank(4, "农业银行", "ABC", "ic_bank_abc")
                )
        BankSelectorContent(
                banks = sampleBanks,
                onBankSelected = {},
                onAddBankClick = {},
                onManageBankClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddCardTypeSheetPreview() {
    CardBoxTheme {
        Column { // Just content preview
            CardTypeOption(
                    title = "Credit Card",
                    subtitle = "Desc",
                    iconResId = R.drawable.ic_credit_card,
                    iconBgColor = Color.Blue,
                    onClick = {}
            )
        }
    }
}
