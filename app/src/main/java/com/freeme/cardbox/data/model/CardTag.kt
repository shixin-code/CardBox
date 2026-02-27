package com.freeme.cardbox.data.model

/**
 * 卡片标签数据类
 */
data class CardTag(
    val id: Long = 0,
    val name: String,
    val icon: String? = null,
    val color: Int? = null,
) {
    companion object {
        // 预定义的标签
        val PRESET_TAGS =
            listOf(
                CardTag(id = 1, name = "个人卡片", icon = "person"),
                CardTag(id = 2, name = "商务工作", icon = "work"),
                CardTag(id = 3, name = "日常购物", icon = "shopping_bag"),
                CardTag(id = 4, name = "线上支付", icon = "payments"),
                CardTag(id = 5, name = "生活服务", icon = "home"),
                CardTag(id = 6, name = "出行", icon = "flight"),
                CardTag(id = 7, name = "工资", icon = "account_balance_wallet"),
                CardTag(id = 8, name = "理财", icon = "trending_up"),
                CardTag(id = 9, name = "房贷代扣", icon = "house"),
            )
    }
}
