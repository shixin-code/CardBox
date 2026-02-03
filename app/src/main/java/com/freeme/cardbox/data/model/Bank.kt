package com.freeme.cardbox.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 银行数据实体
 */
@Entity(tableName = "banks")
data class Bank(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** 银行名称 */
    @ColumnInfo(name = "name")
    val name: String,
    
    /** 银行代码 */
    @ColumnInfo(name = "code")
    val code: String,
    
    /** 银行图标资源名称 */
    @ColumnInfo(name = "icon_res_name")
    val iconResName: String? = null,
    
    /** 银行颜色（主题色） */
    @ColumnInfo(name = "color")
    val color: Int? = null
) {
    companion object {
        // 预定义的常用银行
        val PRESET_BANKS = listOf(
            Bank(id = 1, name = "招商银行", code = "CMB"),
            Bank(id = 2, name = "工商银行", code = "ICBC"),
            Bank(id = 3, name = "建设银行", code = "CCB"),
            Bank(id = 4, name = "农业银行", code = "ABC"),
            Bank(id = 5, name = "中国银行", code = "BOC"),
            Bank(id = 6, name = "交通银行", code = "COMM"),
            Bank(id = 7, name = "邮储银行", code = "PSBC"),
            Bank(id = 8, name = "民生银行", code = "CMBC"),
            Bank(id = 9, name = "浦发银行", code = "SPDB"),
            Bank(id = 10, name = "兴业银行", code = "CIB"),
            Bank(id = 11, name = "中信银行", code = "CITIC"),
            Bank(id = 12, name = "光大银行", code = "CEB"),
            Bank(id = 13, name = "平安银行", code = "PAB"),
            Bank(id = 14, name = "华夏银行", code = "HXB"),
            Bank(id = 15, name = "广发银行", code = "CGB")
        )
    }
}
