package com.freeme.cardbox.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 全局应用配置和状态管理 */
object AppConfig {
    /** 标识当前应用会话是否已通过安全验证 (可观察的状态流) */
    private val _isSessionAuthenticated = MutableStateFlow(false)
    val isSessionAuthenticated: StateFlow<Boolean> = _isSessionAuthenticated.asStateFlow()

    /** 更新认证状态 */
    fun setAuthenticated(authenticated: Boolean) {
        _isSessionAuthenticated.value = authenticated
    }

    /** Timestamp when app went to background */
    @Volatile var lastBackgroundTime: Long = 0L

    /** 标识锁屏界面是否正在显示，防止重复导航 */
    @Volatile var isShowingLockScreen: Boolean = false
}
