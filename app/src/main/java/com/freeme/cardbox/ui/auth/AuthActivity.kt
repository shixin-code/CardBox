package com.freeme.cardbox.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.freeme.cardbox.MainActivity
import com.freeme.cardbox.R
import com.freeme.cardbox.databinding.ActivityAuthBinding
import com.freeme.cardbox.util.AppConfig

/**
 * 安全验证页面
 * 使用指纹或密码解锁卡包
 */
class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 如果本次会话已验证，直接进入主界面
        if (AppConfig.isSessionAuthenticated.value) {
            navigateToMain()
            return
        }

        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupBiometricPrompt()
        setupClickListeners()
        
        // 检查设备是否支持生物识别
        checkBiometricSupport()
    }
    
    override fun onResume() {
        super.onResume()
        // 页面显示时自动弹出指纹验证
        showBiometricPrompt()
    }
    
    private fun setupBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        
        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // 用户取消或其他错误
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                        Toast.makeText(this@AuthActivity, errString, Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    // 验证成功，记录状态并进入主界面
                    AppConfig.setAuthenticated(true)
                    navigateToMain()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    // 验证失败但可以继续尝试
                }
            })
        
        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.auth_biometric_prompt_title))
            .setSubtitle(getString(R.string.auth_biometric_prompt_subtitle))
            .setNegativeButtonText(getString(R.string.auth_biometric_prompt_negative))
            .build()
    }
    
    private fun setupClickListeners() {
        // 点击指纹图标容器，显示验证弹窗
        binding.fingerprintContainer.setOnClickListener {
            showBiometricPrompt()
        }
        
        // 使用密码验证
        binding.usePasswordButton.setOnClickListener {
            showPasswordDialog()
        }
        
        // 帮助链接
        binding.helpButton.setOnClickListener {
            showHelpDialog()
        }
    }
    
    private fun checkBiometricSupport() {
        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                // 设备支持生物识别
                binding.statusText.text = getString(R.string.auth_fingerprint_ready)
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                // 设备没有生物识别硬件
                binding.statusText.text = getString(R.string.msg_fingerprint_not_supported)
                binding.usePasswordButton.performClick()
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                // 生物识别当前不可用
                binding.statusText.text = getString(R.string.msg_fingerprint_unavailable)
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                // 用户未注册生物识别
                binding.statusText.text = getString(R.string.msg_add_fingerprint_first)
            }
        }
    }
    
    private fun showBiometricPrompt() {
        biometricPrompt.authenticate(promptInfo)
    }
    
    private fun showPasswordDialog() {
        // TODO: 实现密码验证对话框
        // 暂时直接进入主界面
        navigateToMain()
    }
    
    private fun showHelpDialog() {
        // TODO: 实现帮助对话框
        Toast.makeText(this, getString(R.string.msg_feature_coming_soon), Toast.LENGTH_SHORT).show()
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
