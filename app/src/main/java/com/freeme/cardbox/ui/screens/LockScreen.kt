package com.freeme.cardbox.ui.screens

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.freeme.cardbox.R
import com.freeme.cardbox.util.SecurityManager

@Composable
fun LockScreen(
    autoShowBiometric: Boolean = true,
    onUnlocked: () -> Unit,
) {
    val context = LocalContext.current
    val securityManager = remember { SecurityManager.getInstance(context) }

    var enteredPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Debug logging
    val isFingerprintEnabled = remember { securityManager.isFingerprintEnabled() }
    val biometricManager = remember { BiometricManager.from(context) }
    val canUseBiometric =
        remember {
            biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
        }

    android.util.Log.d("CardBoxLock", "LockScreen init: isFingerprintEnabled(cache)=$isFingerprintEnabled, canUseBiometric=$canUseBiometric")

    // Auto-trigger fingerprint on launch if enabled
    // Intelligent biometric trigger logic
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPassedFirstResume by remember { mutableStateOf(autoShowBiometric) }

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    // If autoShowBiometric is false (manual lock), we skip the first resume trigger
                    // (which happens immediately after navigation).
                    // On subsequent resumes (re-opening app), we trigger.
                    if (hasPassedFirstResume) {
                        val realEnabled = securityManager.isFingerprintEnabled()
                        if (realEnabled && canUseBiometric) {
                            triggerBiometric(context, onUnlocked)
                        }
                    } else {
                        // Mark as passed for next time
                        hasPassedFirstResume = true
                    }
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            // Lock Icon
            Icon(
                painter = painterResource(id = R.drawable.ic_lock),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.lock_screen_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.lock_screen_subtitle),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Password display container
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                // Fixed height to prevent layout jump
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "• ".repeat(enteredPassword.length).ifEmpty { stringResource(R.string.lock_password_hint) },
                    fontSize = if (enteredPassword.isEmpty()) 16.sp else 32.sp,
                    color = if (enteredPassword.isEmpty()) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Error message
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            } else {
                Spacer(modifier = Modifier.height(36.dp)) // Reserve space for error message
            }

            // Number pad
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("⌫", "0", stringResource(R.string.lock_confirm)),
                ).forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        row.forEach { key ->
                            NumberKey(
                                key = key,
                                onClick = {
                                    errorMessage = null
                                    when (key) {
                                        "⌫" -> {
                                            if (enteredPassword.isNotEmpty()) {
                                                enteredPassword = enteredPassword.dropLast(1)
                                            }
                                        }

                                        // Fix: Check against localized string or special key identifier
                                        // The last button in the list is defined as "⌫", "0", stringResource(R.string.lock_confirm)
                                        // So we need to compare `key` with the localized confirm string
                                        context.getString(R.string.lock_confirm) -> {
                                            if (enteredPassword.isNotEmpty()) {
                                                if (securityManager.verifyPassword(enteredPassword)) {
                                                    onUnlocked()
                                                } else {
                                                    errorMessage = context.getString(R.string.lock_error_wrong_password)
                                                    enteredPassword = ""
                                                }
                                            }
                                        }

                                        else -> {
                                            if (enteredPassword.length < 20) { // Reasonable max length
                                                enteredPassword += key
                                            }
                                        }
                                    }
                                },
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Fingerprint button if available
            if (isFingerprintEnabled && canUseBiometric) {
                TextButton(
                    onClick = { triggerBiometric(context, onUnlocked) },
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_fingerprint),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.lock_use_fingerprint), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun NumberKey(
    key: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
        Text(
            text = key,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}

private fun triggerBiometric(
    context: android.content.Context,
    onSuccess: () -> Unit,
) {
    val activity = context as? FragmentActivity ?: return
    val executor = ContextCompat.getMainExecutor(context)

    val biometricPrompt =
        BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence,
                ) {
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                    ) {
                        Toast.makeText(context, context.getString(R.string.lock_biometric_fail, errString), Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onAuthenticationFailed() {
                    Toast.makeText(context, R.string.lock_biometric_nomatch, Toast.LENGTH_SHORT).show()
                }
            },
        )

    val promptInfo =
        BiometricPrompt.PromptInfo
            .Builder()
            .setTitle(context.getString(R.string.lock_biometric_title))
            .setSubtitle(context.getString(R.string.lock_biometric_subtitle))
            .setNegativeButtonText(context.getString(R.string.lock_biometric_negative))
            .build()

    biometricPrompt.authenticate(promptInfo)
}
