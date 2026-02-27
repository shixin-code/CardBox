package com.freeme.cardbox.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import com.freeme.cardbox.ui.theme.BadgeCreditBg
import com.freeme.cardbox.ui.theme.BadgeCreditBgDark
import com.freeme.cardbox.ui.theme.BadgeCreditText
import com.freeme.cardbox.ui.theme.BadgeCreditTextDark
import com.freeme.cardbox.ui.theme.BadgeDebitBg
import com.freeme.cardbox.ui.theme.BadgeDebitBgDark
import com.freeme.cardbox.ui.theme.BadgeDebitText
import com.freeme.cardbox.ui.theme.BadgeDebitTextDark
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.theme.CardCreditBgStart
import com.freeme.cardbox.ui.theme.CardDebitBgStart
import com.freeme.cardbox.ui.theme.Primary
import com.freeme.cardbox.ui.theme.SurfaceDark
import com.freeme.cardbox.ui.theme.TextHint

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CardItem(
    card: Card,
    bank: com.freeme.cardbox.data.model.Bank? = null,
    isEditMode: Boolean = false,
    isSelected: Boolean = false,
    onCardClick: (Card) -> Unit,
    onCardLongClick: (Card) -> Unit,
    onSelectionChange: (Boolean) -> Unit,
    onDeleteClick: (Card) -> Unit = {},
    onEditClick: () -> Unit = {},
    isRevealed: Boolean = false,
    onReveal: () -> Unit = {},
    onCollapse: () -> Unit = {},
    isMenuExpanded: Boolean = false,
    onMenuDismiss: () -> Unit = {},
    onMultiSelectClick: () -> Unit = {},
    onCopyClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SwipeableItem(
        modifier = modifier.fillMaxWidth(),
        swipeEnabled = !isEditMode, // Disable swipe in edit mode to avoid conflicts
        isRevealed = isRevealed,
        onReveal = onReveal,
        onCollapse = onCollapse,
        actionWidth = 160.dp,
        actions = {
            Row(
                modifier =
                    Modifier
                        .width(160.dp)
                        .fillMaxHeight()
                        .padding(vertical = 4.dp)
                        .padding(start = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Edit Action
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(16.dp),
                            ).clickable { onEditClick() },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.edit),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.edit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }

                // Delete Action
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(16.dp),
                            ).clickable { onDeleteClick(card) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.cd_delete_button),
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.delete),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        },
    ) {
        Box {
            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                if (isRevealed) {
                                    onCollapse()
                                } else if (isEditMode) {
                                    onSelectionChange(!isSelected)
                                } else {
                                    onCardClick(card)
                                }
                            },
                            onLongClick = { onCardLongClick(card) },
                        ),
                shape = RoundedCornerShape(16.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Edit Mode Selection Circle
                    if (isEditMode) {
                        SelectionCheck(
                            isSelected = isSelected,
                            modifier = Modifier.padding(end = 16.dp),
                        )
                    }

                    // Main Content Area (Logo + Info + Tags)
                    Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Card Icon
                            CardIcon(cardBrand = card.cardBrand, bank = bank)

                            Spacer(modifier = Modifier.width(16.dp))

                            // Card Info
                            Column(
                                modifier = Modifier.weight(1f),
                            ) {
                                val displayName = if (bank != null) "${bank.name} · ${card.name}" else card.name
                                Text(
                                    text = displayName,
                                    style =
                                        MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = card.getMaskedCardNumber(),
                                        style =
                                            MaterialTheme.typography.bodyMedium.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Card Type Badge
                            CardTypeBadge(cardType = card.cardType)
                        }

                        // Bottom Row: Credit Info (Left) & Tags (Right)
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Credit Card Info (Left)
                            if (card.cardType == com.freeme.cardbox.data.model.CardType.CREDIT) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f, fill = false),
                                ) {
                                    val infoItems = mutableListOf<String>()
                                    card.billingDay?.let {
                                        infoItems.add(stringResource(R.string.status_bill_date, it))
                                    }
                                    card.dueDay?.let {
                                        infoItems.add(stringResource(R.string.prefix_due_date, it))
                                    }
                                    card.creditLimit?.let {
                                        val limitText =
                                            if (it >= 10000) {
                                                "${
                                                    String.format(
                                                        "%.1f",
                                                        it / 10000,
                                                    )
                                                }w"
                                            } else {
                                                it.toInt().toString()
                                            }
                                        infoItems.add(stringResource(R.string.prefix_credit_limit, limitText))
                                    }

                                    Text(
                                        text = infoItems.joinToString(" | "),
                                        style =
                                            MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                            ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier =
                                            Modifier
                                                .background(
                                                    color =
                                                        MaterialTheme.colorScheme.secondaryContainer.copy(
                                                            alpha = 0.5f,
                                                        ),
                                                    shape = RoundedCornerShape(4.dp),
                                                ).padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(0.1f)) // Placeholder for debit
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Tags (Aligned Right, Single Line Box Style)
                            if (card.tags.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    // Show tags in boxes, limited to single line
                                    card.tags.forEachIndexed { index, tag ->
                                        Surface(
                                            color =
                                                MaterialTheme.colorScheme.surfaceVariant.copy(
                                                    alpha = 0.5f,
                                                ),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.padding(start = 4.dp),
                                        ) {
                                            Text(
                                                text = tag,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier =
                                                    Modifier.padding(
                                                        horizontal = 4.dp,
                                                        vertical = 2.dp,
                                                    ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Clip, // Each chip clips internal text
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Edit Mode Drag Handle
                    if (isEditMode) {
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            painter = painterResource(id = R.drawable.ic_drag_handle),
                            contentDescription = "Drag Handle",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            MaterialTheme(
                shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp)),
            ) {
                DropdownMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = onMenuDismiss,
                    offset =
                        androidx.compose.ui.unit
                            .DpOffset(x = 16.dp, y = 0.dp),
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_multi_select)) },
                        onClick = onMultiSelectClick,
                        leadingIcon = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                contentDescription = null,
                            )
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit)) },
                        onClick = {
                            onMenuDismiss()
                            onEditClick()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                                contentDescription = null,
                            )
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_copy_info)) },
                        onClick = onCopyClick,
                        leadingIcon = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Info,
                                contentDescription = null,
                            )
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete)) },
                        onClick = { onDeleteClick(card) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        },
                        colors =
                            androidx.compose.material3.MenuDefaults.itemColors(
                                textColor = MaterialTheme.colorScheme.error,
                                leadingIconColor = MaterialTheme.colorScheme.error,
                            ),
                    )
                }
            }
        }
    }
}

@Composable
fun SelectionCheck(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) Primary else Color.Transparent,
                )
                // Assuming bg_check_circle is essentially a border or background
                // Use simple border for unselected state for now if drawable analysis is complex
                // But let's verify drawable resource usage later. simpler is better.
                .let { m ->
                    // Add border if not selected to mimic checkbox logic,
                    // or just use the drawable logic if needed.
                    // For now, simple implementation:
                    if (!isSelected) {
                        // Check circle background - usually a gray ring
                        // But let's assume simple UI for now
                        m.background(Color.LightGray.copy(alpha = 0.3f), CircleShape)
                    } else {
                        m
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_check),
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun CardIcon(
    cardBrand: CardBrand,
    bank: com.freeme.cardbox.data.model.Bank? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bankIconResId =
        remember(bank?.iconResName) {
            val resName = bank?.iconResName
            if (resName != null) {
                val id =
                    context.resources.getIdentifier(
                        resName,
                        "drawable",
                        context.packageName,
                    )
                if (id != 0) id else null
            } else {
                null
            }
        }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 2.dp,
        modifier = modifier.size(width = 56.dp, height = 40.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(6.dp),
        ) {
            if (bankIconResId != null) {
                Image(
                    painter = painterResource(id = bankIconResId),
                    contentDescription = bank?.name,
                    contentScale = ContentScale.Fit,
                )
            } else {
                // 回退到卡组织图标
                val brandIconRes =
                    when (cardBrand) {
                        CardBrand.VISA -> R.drawable.ic_visa_logo
                        CardBrand.MASTERCARD -> R.drawable.ic_mastercard_logo
                        CardBrand.UNIONPAY -> R.drawable.ic_unionpay_logo
                        else -> R.drawable.ic_credit_card
                    }
                Image(
                    painter = painterResource(id = brandIconRes),
                    contentDescription = cardBrand.name,
                    colorFilter =
                        if (brandIconRes == R.drawable.ic_credit_card) {
                            ColorFilter.tint(
                                Primary,
                            )
                        } else {
                            null
                        },
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@Composable
fun CardTypeBadge(
    cardType: CardType,
    modifier: Modifier = Modifier,
) {
    val (bgColor, textColor, textRes) =
        when (cardType) {
            CardType.CREDIT -> {
                Triple(
                    if (isSystemInDarkTheme()) BadgeCreditBgDark else BadgeCreditBg,
                    if (isSystemInDarkTheme()) BadgeCreditTextDark else BadgeCreditText,
                    stringResource(R.string.card_type_credit),
                )
            }

            CardType.DEBIT -> {
                Triple(
                    if (isSystemInDarkTheme()) BadgeDebitBgDark else BadgeDebitBg,
                    if (isSystemInDarkTheme()) BadgeDebitTextDark else BadgeDebitText,
                    stringResource(R.string.card_type_debit),
                )
            }
        }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp), // bg_badge_credit usually has small corners
        modifier = modifier,
    ) {
        Text(
            text = textRes,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CardItemPreview() {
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

        Column(Modifier.padding(16.dp)) {
            CardItem(
                card = sampleCard,
                onCardClick = {},
                onCardLongClick = {},
                onSelectionChange = {},
            )

            Spacer(Modifier.height(16.dp))

            CardItem(
                card = sampleCard,
                isEditMode = true,
                isSelected = true,
                onCardClick = {},
                onCardLongClick = {},
                onSelectionChange = {},
            )
        }
    }
}
