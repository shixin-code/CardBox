package com.freeme.cardbox.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.components.BankItem
import com.freeme.cardbox.ui.components.CardItem
import com.freeme.cardbox.ui.components.DetailRow
import com.freeme.cardbox.ui.theme.CardBoxTheme

@Composable
fun Greeting(name: String) {
    Text(text = "Hello $name!")
}

@Preview(showBackground = true)
@Composable
fun AllComponentsPreview() {
    CardBoxTheme {
        Surface {
            Column(
                modifier =
                    Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
            ) {
                Text("Card Item:")
                val sampleCard =
                    Card(
                        name = "Test Card",
                        cardNumber = "1234567812344242",
                        cardType = CardType.CREDIT,
                        cardBrand = CardBrand.VISA,
                        bankId = null,
                        holderName = "User",
                        expiryDate = "12/99",
                        cvv = "123",
                    )
                CardItem(card = sampleCard, onCardClick = {}, onCardLongClick = {}, onSelectionChange = {})

                Text("Bank Item:")
                val sampleBank = Bank(name = "Test Bank", code = "TEST", iconResName = null)
                BankItem(bank = sampleBank, onBankClick = {})

                Text("Detail Rows:")
                DetailRow("Label", "Value")
            }
        }
    }
}
