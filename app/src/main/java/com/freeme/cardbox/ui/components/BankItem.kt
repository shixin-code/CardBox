package com.freeme.cardbox.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.theme.Error

@Composable
fun BankItem(
    bank: Bank,
    onBankClick: (Bank) -> Unit,
    onDeleteClick: ((Bank) -> Unit)? = null, // Nullable implies visibility
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Resolve helper for dynamic icon resource
    val iconResId =
        remember(bank.iconResName) {
            if (!bank.iconResName.isNullOrEmpty()) {
                context.resources
                    .getIdentifier(
                        bank.iconResName,
                        "drawable",
                        context.packageName,
                    ).takeIf { it != 0 } ?: R.drawable.ic_bank_default
            } else {
                R.drawable.ic_bank_default
            }
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable { onBankClick(bank) }
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Bank Icon
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = bank.name,
            modifier = Modifier.size(40.dp),
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Bank Name
        Text(
            text = bank.name,
            modifier = Modifier.weight(1f),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Delete Button (if provided)
        if (onDeleteClick != null) {
            IconButton(
                onClick = { onDeleteClick(bank) },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete),
                    contentDescription = "Delete",
                    tint = Error,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BankItemPreview() {
    CardBoxTheme {
        val sampleBank =
            Bank(
                id = 1,
                name = "招商银行",
                code = "CMB",
                iconResName = "ic_bank_cmb", // Assumes this resource exists or falls back
            )

        BankItem(
            bank = sampleBank,
            onBankClick = {},
            onDeleteClick = {},
        )
    }
}
