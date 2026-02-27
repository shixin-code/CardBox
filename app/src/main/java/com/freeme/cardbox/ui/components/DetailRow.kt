package com.freeme.cardbox.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freeme.cardbox.R
import com.freeme.cardbox.ui.theme.CardBoxTheme
import com.freeme.cardbox.ui.theme.Primary
import com.freeme.cardbox.ui.theme.TextHint

@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    BaseDetailRow(label = label, modifier = modifier) {
        Text(
            text = value,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun CopyableDetailRow(
    label: String,
    value: String,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BaseDetailRowContent(
        label = label,
        modifier =
            modifier
                .fillMaxWidth(),
        trailingContent = {
            IconButton(
                onClick = onCopyClick,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_content_copy),
                    contentDescription = "Copy",
                    tint = Primary,
                )
            }
        },
    ) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun ToggleDetailRow(
    label: String,
    value: String,
    isVisible: Boolean,
    onToggleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BaseDetailRowContent(
        label = label,
        modifier =
            modifier
                .fillMaxWidth(),
        trailingContent = {
            IconButton(
                onClick = onToggleClick,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    painter =
                        painterResource(
                            id = if (isVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility,
                        ),
                    contentDescription = "Toggle Visibility",
                    tint = Primary,
                )
            }
        },
    ) {
        Text(
            text = if (isVisible) value else "•••",
            fontSize = 16.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun IconDetailRow(
    label: String,
    value: String,
    iconResId: Int,
    modifier: Modifier = Modifier,
) {
    BaseDetailRow(label = label, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = iconResId),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(24.dp)
                        .padding(end = 8.dp),
            )

            Text(
                text = value,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BaseDetailRow(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BaseDetailRowContent(
        label = label,
        modifier = modifier.fillMaxWidth(),
        content = content,
    )
}

@Composable
private fun BaseDetailRowContent(
    label: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier =
            modifier
                .padding(vertical = 8.dp),
    ) {
        Text(
            text = label.uppercase(),
            fontSize = 12.sp,
            color = TextHint,
            letterSpacing = 0.5.sp, // Approx 0.05em
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
            trailingContent?.invoke()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailRowsPreview() {
    CardBoxTheme {
        Column(Modifier.padding(16.dp)) {
            DetailRow(label = "Card Name", value = "Chase Sapphire")
            CopyableDetailRow(label = "Card Number", value = "4242 4242 4242 4242", onCopyClick = {})
            ToggleDetailRow(label = "CVV", value = "123", isVisible = false, onToggleClick = {})
            IconDetailRow(label = "Bank", value = "Chase", iconResId = R.drawable.ic_bank_default)
        }
    }
}
