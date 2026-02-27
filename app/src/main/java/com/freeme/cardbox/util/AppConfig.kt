package com.freeme.cardbox.util

import android.content.Context
import android.content.SharedPreferences
import com.freeme.cardbox.ui.components.SortOrder
import com.freeme.cardbox.ui.components.SortType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 全局应用配置和状态管理 */
object AppConfig {
    private const val PREFS_NAME = "cardbox_prefs"
    private const val KEY_SORT_TYPE = "sort_type"
    private const val KEY_SORT_ORDER = "sort_order"

    private lateinit var prefs: SharedPreferences

    /** 初始化，需在 Application.onCreate 中调用 */
    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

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

    // ==================== 排序参数持久化 ====================

    fun saveSortPreference(
        type: SortType,
        order: SortOrder,
    ) {
        prefs
            .edit()
            .putString(KEY_SORT_TYPE, type.name)
            .putString(KEY_SORT_ORDER, order.name)
            .apply()
    }

    fun getSavedSortType(): SortType {
        val name = prefs.getString(KEY_SORT_TYPE, SortType.NONE.name) ?: SortType.NONE.name
        return try {
            SortType.valueOf(name)
        } catch (_: Exception) {
            SortType.NONE
        }
    }

    fun getSavedSortOrder(): SortOrder {
        val name = prefs.getString(KEY_SORT_ORDER, SortOrder.ASC.name) ?: SortOrder.ASC.name
        return try {
            SortOrder.valueOf(name)
        } catch (_: Exception) {
            SortOrder.ASC
        }
    }
}
