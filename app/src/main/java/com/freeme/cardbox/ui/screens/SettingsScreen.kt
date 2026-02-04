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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.freeme.cardbox.R
import com.freeme.cardbox.ui.theme.Primary
import com.freeme.cardbox.ui.theme.TextHint
import com.freeme.cardbox.util.SecurityManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val securityManager = remember { SecurityManager.getInstance(context) }
    
    // State from SecurityManager
    var isDarkTheme by remember { mutableStateOf(false) }
    var hasPassword by remember { mutableStateOf(securityManager.hasPassword()) }
    var isFingerprintEnabled by remember { mutableStateOf(securityManager.isFingerprintEnabled()) }
    
    // Dialog states
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showClearPasswordDialog by remember { mutableStateOf(false) }
    
    // Check biometric availability
    val biometricManager = remember { BiometricManager.from(context) }
    val canUseBiometric = remember {
        biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == 
            BiometricManager.BIOMETRIC_SUCCESS
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Display Section
            SettingsSectionHeader(title = "显示")
            
            SettingsSwitchItem(
                icon = R.drawable.ic_dark_mode,
                title = "黑色主题",
                subtitle = "使用深色背景减少眼睛疲劳",
                checked = isDarkTheme,
                onCheckedChange = { isDarkTheme = it }
            )
            
            SettingsDivider()
            
            // Security Section
            SettingsSectionHeader(title = "安全配置")
            
            SettingsClickableItem(
                icon = R.drawable.ic_lock,
                title = if (hasPassword) "修改/清除密码" else "设置保护密码",
                subtitle = if (hasPassword) "已设置密码保护" else "应用启动时需要输入密码",
                onClick = {
                    if (hasPassword) {
                        showClearPasswordDialog = true
                    } else {
                        showPasswordDialog = true
                    }
                }
            )
            
            SettingsSwitchItem(
                icon = R.drawable.ic_fingerprint,
                title = "启用指纹解锁",
                subtitle = if (!hasPassword) "需要先设置密码" 
                          else if (!canUseBiometric) "设备不支持指纹" 
                          else "使用指纹快速解锁应用",
                checked = isFingerprintEnabled,
                enabled = hasPassword && canUseBiometric,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        // Verify biometric before enabling
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            val executor = ContextCompat.getMainExecutor(context)
                            val biometricPrompt = BiometricPrompt(activity, executor,
                                object : BiometricPrompt.AuthenticationCallback() {
                                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                        securityManager.setFingerprintEnabled(true)
                                        isFingerprintEnabled = true
                                        Toast.makeText(context, "指纹解锁已启用", Toast.LENGTH_SHORT).show()
                                    }
                                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                        Toast.makeText(context, "验证失败: $errString", Toast.LENGTH_SHORT).show()
                                    }
                                    override fun onAuthenticationFailed() {
                                        Toast.makeText(context, "指纹不匹配", Toast.LENGTH_SHORT).show()
                                    }
                                })
                            
                            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                                .setTitle("验证指纹")
                                .setSubtitle("请验证指纹以启用指纹解锁")
                                .setNegativeButtonText("取消")
                                .build()
                            
                            biometricPrompt.authenticate(promptInfo)
                        }
                    } else {
                        securityManager.setFingerprintEnabled(false)
                        isFingerprintEnabled = false
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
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
                Toast.makeText(context, "密码已设置", Toast.LENGTH_SHORT).show()
            }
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
                Toast.makeText(context, "密码已清除", Toast.LENGTH_SHORT).show()
            },
            onChangePassword = {
                showClearPasswordDialog = false
                showPasswordDialog = true
            }
        )
    }
}

@Composable
private fun PasswordSetupDialog(
    onDismiss: () -> Unit,
    onPasswordSet: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("设置密码") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                        errorMessage = null
                    },
                    label = { Text("输入密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { 
                        confirmPassword = it
                        errorMessage = null
                    },
                    label = { Text("确认密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    password.length < 4 -> errorMessage = "密码至少4位"
                    password != confirmPassword -> errorMessage = "两次密码不一致"
                    else -> onPasswordSet(password)
                }
            }) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun ClearPasswordDialog(
    securityManager: SecurityManager,
    onDismiss: () -> Unit,
    onPasswordCleared: () -> Unit,
    onChangePassword: () -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("密码管理") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("请输入当前密码以继续操作")
                
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { 
                        currentPassword = it
                        errorMessage = null
                    },
                    label = { Text("当前密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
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
                        errorMessage = "密码错误"
                    }
                }) {
                    Text("清除密码", color = MaterialTheme.colorScheme.error)
                }
                
                Button(onClick = {
                    if (securityManager.verifyPassword(currentPassword)) {
                        onChangePassword()
                    } else {
                        errorMessage = "密码错误"
                    }
                }) {
                    Text("修改密码")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = Primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun SettingsSwitchItem(
    icon: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else TextHint,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else TextHint
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextHint
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun SettingsClickableItem(
    icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextHint
            )
        }
        
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextHint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}
