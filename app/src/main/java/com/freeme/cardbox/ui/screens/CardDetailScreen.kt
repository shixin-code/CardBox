package com.freeme.cardbox.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.components.CopyableDetailRow
import com.freeme.cardbox.ui.components.CreditCardPreview
import com.freeme.cardbox.ui.components.DetailRow
import com.freeme.cardbox.ui.components.IconDetailRow
import com.freeme.cardbox.ui.components.ToggleDetailRow
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.theme.DividerDark
import com.freeme.cardbox.ui.theme.Primary
import com.freeme.cardbox.ui.viewmodel.CardDetailViewModel

@Composable
fun CardDetailScreen(
    viewModel: CardDetailViewModel,
    onBackClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    onScanClick: (Long) -> Unit, // Click on card preview
) {
    val uiState by viewModel.uiState.collectAsState()

    CardDetailContent(
        card = uiState.card,
        bank = uiState.bank,
        isLoading = uiState.isLoading,
        onBackClick = onBackClick,
        onEditClick = { uiState.card?.let { onEditClick(it.id) } },
        onScanClick = { uiState.card?.let { onScanClick(it.id) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailContent(
    card: Card?,
    bank: com.freeme.cardbox.data.model.Bank?,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onScanClick: () -> Unit,
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (card?.cardType == CardType.CREDIT) stringResource(R.string.title_credit_card_detail) else stringResource(R.string.title_debit_card_detail),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit), // Or native icon
                            contentDescription = stringResource(R.string.edit),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent, // Match original transparent AppBar
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
            )
        },
    ) { paddingValues ->
        if (card != null) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
            ) {
                Box(modifier = Modifier) {
                    CreditCardPreview(
                        card = card,
                        bank = bank,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Basic Info Card
                InfoCard {
                    DetailRow(
                        label = stringResource(R.string.label_card_name),
                        value = card.name,
                    )
                    Divider()

                    val bankName = bank?.name ?: stringResource(R.string.val_not_set)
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
                                R.drawable.ic_bank_default
                            }
                        }

                    IconDetailRow(
                        label = stringResource(R.string.label_bank),
                        value = bankName,
                        iconResId = bankIconResId,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sensitive Info Card
                InfoCard {
                    SectionHeader(title = stringResource(R.string.header_sensitive_info))

                    CopyableDetailRow(
                        label = stringResource(R.string.label_card_number),
                        value = card.cardNumber.chunked(4).joinToString(" "),
                        onCopyClick = { copyToClipboard(context, context.getString(R.string.label_card_number), card.cardNumber) },
                    )

                    Divider()

                    Row {
                        DetailRow(
                            label = stringResource(R.string.label_expiry_date),
                            value = card.expiryDate,
                            modifier = Modifier.weight(1f),
                        )

                        var isCvvVisible by remember { mutableStateOf(false) }
                        ToggleDetailRow(
                            label = stringResource(R.string.label_cvv),
                            value = card.cvv,
                            isVisible = isCvvVisible,
                            onToggleClick = { isCvvVisible = !isCvvVisible },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Divider()

                    CopyableDetailRow(
                        label = stringResource(R.string.label_holder_name),
                        value = card.holderName,
                        onCopyClick = { copyToClipboard(context, context.getString(R.string.label_holder_name), card.holderName) },
                    )
                }

                // Billing Settings (Credit Card Only)
                if (card.cardType == CardType.CREDIT) {
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoCard {
                        SectionHeader(stringResource(R.string.label_billing_settings))

                        DetailRow(
                            label = stringResource(R.string.label_credit_limit),
                            value = card.creditLimit?.let { "¥${String.format("%,.2f", it)}" } ?: stringResource(R.string.val_not_set),
                        )

                        Divider()

                        Row {
                            DetailRow(
                                label = stringResource(R.string.label_billing_day),
                                value = card.billingDay?.toString() ?: stringResource(R.string.val_not_set),
                                modifier = Modifier.weight(1f),
                            )
                            DetailRow(
                                label = stringResource(R.string.label_due_day),
                                value = card.dueDay?.toString() ?: stringResource(R.string.val_not_set),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Tags
                if (card.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoCard {
                        SectionHeader(stringResource(R.string.label_tags))
                        Row(modifier = Modifier.padding(top = 8.dp)) {
                            // Simple flow row or just logical row (tags usually wrapped)
                            // For simplicity just listing them or first few?
                            // Material3 FlowRow is experimental.
                            // Let's us Row with horizontal scroll if specific or FlowRow
                            // Since we don't have FlowRow readily available without upgrade to latest Compose Foundation (it's strict there),
                            // let's assume vertical list or simple horizontal scroll row for now.
                            // Wait, ChipGroup wraps.
                            // We'll use a simple Composable wrapper for FlowRow if needed, but for now let's just show them.
                            // Actually, let's just use Text joinToString for simplicity if we don't want to import FlowLayout
                            // Or use a custom simple FlowRow implementation.

                            // Let's implement a very simple horizontal scroll row for now.
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement =
                                    androidx.compose.foundation.layout.Arrangement
                                        .spacedBy(8.dp),
                            ) {
                                items(card.tags.size) { index ->
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(card.tags[index]) },
                                        border = null,
                                        colors =
                                            androidx.compose.material3.SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        } else if (!isLoading) {
            // Error or deleted
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.msg_card_not_found))
            }
        }
    }
}

@Composable
fun InfoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape =
            androidx.compose.foundation.shape
                .RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
fun Divider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 4.dp),
        color = DividerDark,
    )
}

private fun copyToClipboard(
    context: Context,
    label: String,
    value: String,
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText(label, value)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, context.getString(R.string.msg_copied_to_clipboard), Toast.LENGTH_SHORT).show()
}

@Composable
@Preview
fun CardDetailScreenPreview() {
    CardBoxTheme {
        CardDetailContent(
            card =
                Card(
                    name = "Chase Sapphire",
                    cardNumber = "1234567812344242",
                    cardType = CardType.CREDIT,
                    cardBrand = CardBrand.VISA,
                    bankId = 1,
                    holderName = "John Doe",
                    expiryDate = "12/25",
                    cvv = "123",
                    creditLimit = 50000.0,
                    billingDay = 1,
                    dueDay = 20,
                    tags = listOf("Main", "Travel"),
                ),
            bank =
                com.freeme.cardbox.data.model
                    .Bank(name = "招商银行", code = "CMB"),
            isLoading = false,
            onBackClick = {},
            onEditClick = {},
            onScanClick = {},
        )
    }
}
