package com.freeme.cardbox.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.freeme.cardbox.data.Converters

/**
 * 卡片类型枚举
 */
enum class CardType {
    CREDIT,  // 信用卡
    DEBIT    // 储蓄卡
}

/**
 * 卡片品牌枚举
 */
enum class CardBrand {
    VISA,
    MASTERCARD,
    UNIONPAY,
    AMEX,
    JCB,
    DISCOVER,
    OTHER
}

/**
 * 银行卡数据实体
 */
@Entity(
    tableName = "cards",
    foreignKeys = [
        ForeignKey(
            entity = Bank::class,
            parentColumns = ["id"],
            childColumns = ["bank_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
@TypeConverters(Converters::class)
data class Card(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** 卡片名称，如"主消费 Visa 卡" */
    @ColumnInfo(name = "name")
    val name: String,
    
    /** 加密后的完整卡号 */
    @ColumnInfo(name = "card_number")
    val cardNumber: String,
    
    /** 卡片类型：信用卡/储蓄卡 */
    @ColumnInfo(name = "card_type")
    val cardType: CardType,
    
    /** 卡片品牌：Visa/Mastercard/银联等 */
    @ColumnInfo(name = "card_brand")
    val cardBrand: CardBrand,
    
    /** 关联银行ID */
    @ColumnInfo(name = "bank_id", index = true)
    val bankId: Long?,
    
    /** 持卡人姓名 */
    @ColumnInfo(name = "holder_name")
    val holderName: String,
    
    /** 有效期，格式：MM/YY */
    @ColumnInfo(name = "expiry_date")
    val expiryDate: String,
    
    /** 加密后的CVV */
    @ColumnInfo(name = "cvv")
    val cvv: String,
    
    /** 信用额度（仅信用卡） */
    @ColumnInfo(name = "credit_limit")
    val creditLimit: Double? = null,
    
    /** 账单日（仅信用卡），1-31 */
    @ColumnInfo(name = "billing_day")
    val billingDay: Int? = null,
    
    /** 还款日（仅信用卡），1-31 */
    @ColumnInfo(name = "due_day")
    val dueDay: Int? = null,
    
    /** 当前可用余额（储蓄卡） */
    @ColumnInfo(name = "balance")
    val balance: Double? = null,
    
    /** 是否开启自动还款 */
    @ColumnInfo(name = "auto_pay_enabled")
    val autoPayEnabled: Boolean = false,
    
    /** 卡片标签列表 */
    @ColumnInfo(name = "tags")
    val tags: List<String> = emptyList(),
    
    /** 卡片背景图片路径（用户自定义） */
    @ColumnInfo(name = "background_image")
    val backgroundImage: String? = null,
    
    /** 排序顺序 */
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,
    
    /** 创建时间 */
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    /** 更新时间 */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * 获取卡号后四位（用于显示）
     */
    fun getLastFourDigits(): String {
        return if (cardNumber.length >= 4) {
            cardNumber.takeLast(4)
        } else {
            cardNumber
        }
    }
    
    /**
     * 获取格式化的卡号显示（带掩码）
     */
    fun getMaskedCardNumber(): String {
        if (cardNumber.length < 8) return cardNumber
        val first4 = cardNumber.take(4)
        val last4 = cardNumber.takeLast(4)
        return "$first4 •••• •••• $last4"
    }
}
