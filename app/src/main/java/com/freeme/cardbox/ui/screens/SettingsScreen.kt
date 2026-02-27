package com.freeme.cardbox.ui.screens

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.freeme.cardbox.BuildConfig
import com.freeme.cardbox.R
import com.freeme.cardbox.ui.theme.TextHint
import com.freeme.cardbox.util.LanguageManager
import com.freeme.cardbox.util.SecurityManager
import com.freeme.cardbox.util.ThemeManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val securityManager = remember { SecurityManager.getInstance(context) }
    val languageManager = remember { LanguageManager.getInstance(context) }
    val themeManager = remember { ThemeManager.getInstance(context) }

    // State from SecurityManager
    var currentTheme by remember { mutableStateOf(themeManager.getThemeMode()) }
    var hasPassword by remember { mutableStateOf(securityManager.hasPassword()) }
    var isFingerprintEnabled by remember { mutableStateOf(securityManager.isFingerprintEnabled()) }

    // Dialog states
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showClearPasswordDialog by remember { mutableStateOf(false) }

    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAutoLockDialog by remember { mutableStateOf(false) }

    // Auto Lock State
    var autoLockTimeout by remember { mutableStateOf(securityManager.getAutoLockTimeout()) }
    val biometricManager = remember { BiometricManager.from(context) }
    val canUseBiometric =
        remember {
            biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_settings)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState()),
        ) {
            // Display Section
            SettingsSectionHeader(title = stringResource(R.string.settings_section_display))

            val themeSubtitle =
                when (currentTheme) {
                    ThemeManager.THEME_LIGHT -> stringResource(R.string.theme_light)
                    ThemeManager.THEME_DARK -> stringResource(R.string.theme_dark)
                    else -> stringResource(R.string.theme_system)
                }

            SettingsClickableItem(
                icon = R.drawable.ic_dark_mode,
                title = stringResource(R.string.settings_theme),
                subtitle = themeSubtitle,
                onClick = { showThemeDialog = true },
            )

            SettingsClickableItem(
                icon = R.drawable.ic_language, // Use a language icon if available, or generic settings
                title = stringResource(R.string.settings_language),
                subtitle = stringResource(R.string.settings_language_desc),
                onClick = { showLanguageDialog = true },
            )

            SettingsDivider()

            // Security Section
            SettingsSectionHeader(title = stringResource(R.string.settings_section_security))

            SettingsClickableItem(
                icon = R.drawable.ic_lock,
                title = if (hasPassword) stringResource(R.string.settings_change_clear_password) else stringResource(R.string.settings_set_password),
                subtitle = if (hasPassword) stringResource(R.string.settings_has_password_desc) else stringResource(R.string.settings_set_password_desc),
                onClick = {
                    if (hasPassword) {
                        showClearPasswordDialog = true
                    } else {
                        showPasswordDialog = true
                    }
                },
            )

            // Auto Lock Setting (only if password enabled)
            if (hasPassword) {
                val timeoutText =
                    when (autoLockTimeout) {
                        0 -> stringResource(R.string.timeout_immediately)
                        -1 -> stringResource(R.string.timeout_never)
                        1 -> stringResource(R.string.timeout_1_min)
                        else -> stringResource(R.string.settings_auto_lock_desc, "$autoLockTimeout ${stringResource(R.string.timeout_1_min).replace("1 ", "")}")
                    }

                val timeoutDesc =
                    when (autoLockTimeout) {
                        0 -> stringResource(R.string.settings_auto_lock_desc_immediately)
                        -1 -> stringResource(R.string.settings_auto_lock_desc_never)
                        else -> stringResource(R.string.settings_auto_lock_desc, "$autoLockTimeout")
                    }

                SettingsClickableItem(
                    icon = R.drawable.ic_timer, // Need to ensure icon exists, or use ic_lock
                    title = stringResource(R.string.settings_auto_lock_timeout),
                    subtitle = timeoutDesc,
                    onClick = { showAutoLockDialog = true },
                )
            }

            SettingsSwitchItem(
                icon = R.drawable.ic_fingerprint,
                title = stringResource(R.string.settings_enable_fingerprint),
                subtitle =
                    if (!hasPassword) {
                        stringResource(R.string.settings_fingerprint_need_password)
                    } else if (!canUseBiometric) {
                        stringResource(R.string.settings_fingerprint_unavailable)
                    } else {
                        stringResource(R.string.settings_fingerprint_desc)
                    },
                checked = isFingerprintEnabled,
                enabled = hasPassword && canUseBiometric,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        // Verify biometric before enabling
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            val executor = ContextCompat.getMainExecutor(context)
                            val biometricPrompt =
                                BiometricPrompt(
                                    activity,
                                    executor,
                                    object : BiometricPrompt.AuthenticationCallback() {
                                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                            securityManager.setFingerprintEnabled(true)
                                            isFingerprintEnabled = true
                                            Toast.makeText(context, context.getString(R.string.settings_fingerprint_enabled_toast), Toast.LENGTH_SHORT).show()
                                        }

                                        override fun onAuthenticationError(
                                            errorCode: Int,
                                            errString: CharSequence,
                                        ) {
                                            Toast.makeText(context, context.getString(R.string.lock_biometric_fail, errString), Toast.LENGTH_SHORT).show()
                                        }

                                        override fun onAuthenticationFailed() {
                                            Toast.makeText(context, context.getString(R.string.lock_biometric_nomatch), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                )

                            val promptInfo =
                                BiometricPrompt.PromptInfo
                                    .Builder()
                                    .setTitle(context.getString(R.string.settings_verify_fingerprint_title))
                                    .setSubtitle(context.getString(R.string.settings_verify_fingerprint_subtitle))
                                    .setNegativeButtonText(context.getString(R.string.cancel))
                                    .build()

                            biometricPrompt.authenticate(promptInfo)
                        }
                    } else {
                        securityManager.setFingerprintEnabled(false)
                        isFingerprintEnabled = false
                    }
                },
            )

            Spacer(modifier = Modifier.weight(1f))

            // Version Info
            val versionName =
                remember {
                    val baseVersion = BuildConfig.VERSION_NAME
                    if (BuildConfig.DEBUG) {
                        val sdf = SimpleDateFormat("yyyy.MM.dd.HH:mm", Locale.getDefault())
                        "$baseVersion-${sdf.format(Date(BuildConfig.BUILD_TIME))}"
                    } else {
                        baseVersion
                    }
                }
            Text(
                text = stringResource(R.string.settings_version, versionName),
                style = MaterialTheme.typography.bodySmall,
                color = TextHint,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }

    // Password Setup Dialog
    if (showPasswordDialog) {
        PasswordSetupDialog(
            onDismiss = { showPasswordDialog = false },
            onPasswordSet = { password ->
                securityManager.setPassword(password)
                hasPassword = true
                showPasswordDialog = false
                Toast.makeText(context, context.getString(R.string.settings_password_set_toast), Toast.LENGTH_SHORT).show()
            },
        )
    }

    // Clear Password Dialog
    if (showClearPasswordDialog) {
        ClearPasswordDialog(
            securityManager = securityManager,
            onDismiss = { showClearPasswordDialog = false },
            onPasswordCleared = {
                securityManager.clearPassword()
                hasPassword = false
                isFingerprintEnabled = false
                showClearPasswordDialog = false
                Toast.makeText(context, context.getString(R.string.settings_password_cleared_toast), Toast.LENGTH_SHORT).show()
            },
            onChangePassword = {
                showClearPasswordDialog = false
                showPasswordDialog = true
            },
        )
    }

    // Theme Selection Dialog
    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = currentTheme,
            onDismiss = { showThemeDialog = false },
            onThemeSelected = { themeMode ->
                themeManager.setThemeMode(themeMode)
                currentTheme = themeMode
                showThemeDialog = false
            },
        )
    }

    // Language Selection Dialog
    if (showLanguageDialog) {
        val currentLanguage = languageManager.getLanguage()
        LanguageSelectionDialog(
            currentLanguage = currentLanguage,
            onDismiss = { showLanguageDialog = false },
            onLanguageSelected = { langCode ->
                languageManager.setLanguage(langCode)
                showLanguageDialog = false
                // Recreate activity to apply changes immediately
                (context as? FragmentActivity)?.recreate()
            },
        )
    }

    // Auto Lock Dialog
    if (showAutoLockDialog) {
        val options =
            listOf(
                0 to stringResource(R.string.timeout_immediately),
                1 to stringResource(R.string.timeout_1_min),
                5 to stringResource(R.string.timeout_5_min),
                10 to stringResource(R.string.timeout_10_min),
                30 to stringResource(R.string.timeout_30_min),
                -1 to stringResource(R.string.timeout_never),
            )

        AlertDialog(
            onDismissRequest = { showAutoLockDialog = false },
            title = { Text(stringResource(R.string.dialog_title_auto_lock)) },
            text = {
                Column {
                    options.forEach { (value, label) ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        securityManager.setAutoLockTimeout(value)
                                        autoLockTimeout = value
                                        showAutoLockDialog = false
                                    }.padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = (autoLockTimeout == value),
                                onClick = {
                                    securityManager.setAutoLockTimeout(value)
                                    autoLockTimeout = value
                                    showAutoLockDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAutoLockDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun PasswordSetupDialog(
    onDismiss: () -> Unit,
    onPasswordSet: (String) -> Unit,
) {
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_setup_password_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.settings_input_password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.settings_confirm_password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    password.length < 4 -> errorMessage = context.getString(R.string.settings_error_password_length)
                    password != confirmPassword -> errorMessage = context.getString(R.string.settings_error_password_mismatch)
                    else -> onPasswordSet(password)
                }
            }) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun ClearPasswordDialog(
    securityManager: SecurityManager,
    onDismiss: () -> Unit,
    onPasswordCleared: () -> Unit,
    onChangePassword: () -> Unit,
) {
    val context = LocalContext.current
    var currentPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_manage_password_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.settings_enter_current_password))

                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = {
                        currentPassword = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.settings_current_password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    if (securityManager.verifyPassword(currentPassword)) {
                        onPasswordCleared()
                    } else {
                        errorMessage = context.getString(R.string.lock_error_wrong_password)
                    }
                }) {
                    Text(stringResource(R.string.settings_clear_password_action), color = MaterialTheme.colorScheme.error)
                }

                Button(onClick = {
                    if (securityManager.verifyPassword(currentPassword)) {
                        onChangePassword()
                    } else {
                        errorMessage = context.getString(R.string.lock_error_wrong_password)
                    }
                }) {
                    Text(stringResource(R.string.settings_change_password_action))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
private fun SettingsSwitchItem(
    icon: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else TextHint,
            modifier = Modifier.size(24.dp),
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else TextHint,
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextHint,
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun SettingsClickableItem(
    icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextHint,
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextHint,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
}

@Composable
private fun LanguageSelectionDialog(
    currentLanguage: String,
    onDismiss: () -> Unit,
    onLanguageSelected: (String) -> Unit,
) {
    val languages =
        listOf(
            Triple(LanguageManager.LANGUAGE_SYSTEM, stringResource(R.string.language_system), "System"),
            Triple(LanguageManager.LANGUAGE_ENGLISH, stringResource(R.string.language_english), "En"),
            Triple(LanguageManager.LANGUAGE_CHINESE, stringResource(R.string.language_chinese), "Zh"),
        )

    // Remember selected option to show immediately
    var selectedOption by remember { mutableStateOf(currentLanguage) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_language)) },
        text = {
            Column {
                languages.forEach { (code, label, _) ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { selectedOption = code }
                                .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = (code == selectedOption),
                            onClick = { selectedOption = code },
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onLanguageSelected(selectedOption) }) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun ThemeSelectionDialog(
    currentTheme: String,
    onDismiss: () -> Unit,
    onThemeSelected: (String) -> Unit,
) {
    val themes =
        listOf(
            Triple(ThemeManager.THEME_SYSTEM, stringResource(R.string.theme_system), "System"),
            Triple(ThemeManager.THEME_LIGHT, stringResource(R.string.theme_light), "Light"),
            Triple(ThemeManager.THEME_DARK, stringResource(R.string.theme_dark), "Dark"),
        )

    // Remember selected option to show immediately
    var selectedOption by remember { mutableStateOf(currentTheme) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_title_theme)) },
        text = {
            Column {
                themes.forEach { (mode, label, _) ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { selectedOption = mode }
                                .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = (mode == selectedOption),
                            onClick = { selectedOption = mode },
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onThemeSelected(selectedOption) }) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}
