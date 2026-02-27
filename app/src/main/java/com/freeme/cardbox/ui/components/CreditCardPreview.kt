package com.freeme.cardbox.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.theme.CardCreditBgEnd
import com.freeme.cardbox.ui.theme.CardCreditBgStart
import com.freeme.cardbox.ui.theme.CardDebitBgEnd
import com.freeme.cardbox.ui.theme.CardDebitBgStart

@Composable
fun CreditCardPreview(
    card: Card,
    bank: Bank? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Gradient Background
    val gradientBrush =
        remember(card.cardType) {
            Brush.linearGradient(
                colors =
                    if (card.cardType == CardType.CREDIT) {
                        listOf(CardCreditBgStart, CardCreditBgEnd) // Blue gradients
                    } else {
                        listOf(CardDebitBgStart, CardDebitBgEnd) // Green gradients
                    },
            )
        }

    // Resolve Bank Icon
    val bankIconResId =
        remember(bank) {
            if (bank?.iconResName != null) {
                context.resources
                    .getIdentifier(
                        bank.iconResName,
                        "drawable",
                        context.packageName,
                    ).takeIf { it != 0 } ?: R.drawable.ic_bank_default
            } else {
                null
            }
        }

    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(1.586f),
        // Standard credit card ratio
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(gradientBrush)
                    .padding(24.dp),
        ) {
            // Background Pattern (Placeholder for bg_card_preview)
            // If we have distinct drawable, we use Image, but gradient is fine for now

            // Top Row: Bank Info (Left) & Contactless/Brand (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Bank Info
                if (bank != null && bankIconResId != null) {
                    Image(
                        painter = painterResource(id = bankIconResId),
                        contentDescription = bank.name,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = bank.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Contactless Icon
                Image(
                    painter = painterResource(id = R.drawable.ic_contactless_payment),
                    contentDescription = "Contactless",
                    modifier = Modifier.size(32.dp),
                    alpha = 0.5f,
                    colorFilter =
                        androidx.compose.ui.graphics.ColorFilter
                            .tint(Color.White),
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Brand Logo
                val brandIconRes =
                    when (card.cardBrand) {
                        CardBrand.VISA -> R.drawable.ic_visa_logo
                        CardBrand.MASTERCARD -> R.drawable.ic_mastercard_logo
                        CardBrand.UNIONPAY -> R.drawable.ic_unionpay_logo
                        else -> R.drawable.ic_credit_card
                    }
                Image(
                    painter = painterResource(id = brandIconRes),
                    contentDescription = card.cardBrand.name,
                    modifier = Modifier.size(width = 48.dp, height = 32.dp),
                    contentScale = ContentScale.Fit,
                )
            }

            // Chip & Card Number (Left Aligned)
            Column(
                modifier =
                    Modifier
                        .padding(top = 48.dp)
                        .fillMaxWidth(),
            ) {
                // Chip
                Box(
                    modifier =
                        Modifier
                            .size(width = 48.dp, height = 36.dp)
                            .background(
                                color = Color(0xFFEAB308), // Goldish
                                shape = RoundedCornerShape(4.dp),
                            ),
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Card Number
                Text(
                    text = card.getMaskedCardNumber(),
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Bottom Row: Holder Name & Expiry
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Holder Name
                Column {
                    Text(
                        text = "持卡人",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp,
                    )
                    Text(
                        text = card.holderName.uppercase(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Expiry
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "有效期",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp,
                    )
                    Text(
                        text = card.expiryDate,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}

private fun formatCardNumber(cardNumber: String): String {
    // 4 groups of 4, or Masked...
    // The requirement says "previewCardNumber" formated
    // But detail view shows full number visually formatted?
    // Fragment used "formatCardNumberForPreview" which masks middle: 1234 •••• •••• 1234
    // Checking Fragment code: formatCardNumberForPreview

    if (cardNumber.length < 4) return cardNumber
    val first4 = cardNumber.take(4)
    val last4 = cardNumber.takeLast(4)
    return "$first4 •••• •••• $last4"
}

@Preview
@Composable
fun CreditCardPreviewPreview() {
    CardBoxTheme {
        val sampleCard =
            Card(
                name = "Chase Sapphire Reserve",
                cardNumber = "1234567812344242",
                cardType = CardType.CREDIT,
                cardBrand = CardBrand.VISA,
                bankId = null,
                holderName = "John Doe",
                expiryDate = "12/25",
                cvv = "123",
            )
        val sampleBank = Bank(name = "招商银行", code = "CMB")

        Column(Modifier.padding(16.dp)) {
            CreditCardPreview(card = sampleCard, bank = sampleBank)
        }
    }
}
