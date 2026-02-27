package com.freeme.cardbox.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freeme.cardbox.R
import com.freeme.cardbox.data.model.Bank

@Composable
fun DrawerContent(onSettingsClick: () -> Unit) {
    val context = LocalContext.current
    val backgroundColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurface
    val secondaryContentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 24.dp),
    ) {
        // App Header
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Avatar
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2196F3)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "U",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = stringResource(R.string.drawer_app_title),
                    color = contentColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.drawer_security_status),
                    color = secondaryContentColor,
                    fontSize = 12.sp,
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) // Spacer to push settings to bottom

        // Footer: Settings
        DrawerItem(
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.drawer_item_settings),
                    tint = secondaryContentColor,
                    modifier = Modifier.size(24.dp),
                )
            },
            label = stringResource(R.string.drawer_item_settings),
            onClick = onSettingsClick,
            contentColor = contentColor,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

@Composable
fun DrawerItem(
    icon: @Composable () -> Unit,
    label: String,
    badgeCount: Int? = null,
    onClick: () -> Unit,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = label,
            color = contentColor,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f),
        )

        if (badgeCount != null && badgeCount > 0) {
            Box(
                modifier =
                    Modifier
                        .background(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                        ).padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = badgeCount.toString(),
                    color = contentColor.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}
