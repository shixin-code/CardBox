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
    /** 自定义 Logo 路径（用于用户添加的银行） */
    @ColumnInfo(name = "custom_logo_path")
    val customLogoPath: String? = null,
    /** 是否为内置银行 */
    @ColumnInfo(name = "is_built_in")
    val isBuiltIn: Boolean = true,
    /** 银行颜色（主题色） */
    @ColumnInfo(name = "color")
    val color: Int? = null,
) {
    companion object {
        // 预定义的常用银行
        val PRESET_BANKS =
            listOf(
                Bank(id = 1, name = "招商银行", code = "CMB", iconResName = "ic_bank_cmb", isBuiltIn = true),
                Bank(id = 2, name = "工商银行", code = "ICBC", iconResName = "ic_bank_icbc", isBuiltIn = true),
                Bank(id = 3, name = "建设银行", code = "CCB", iconResName = "ic_bank_ccb", isBuiltIn = true),
                Bank(id = 4, name = "农业银行", code = "ABC", iconResName = "ic_bank_abc", isBuiltIn = true),
                Bank(id = 5, name = "中国银行", code = "BOC", iconResName = "ic_bank_boc", isBuiltIn = true),
                Bank(id = 6, name = "交通银行", code = "COMM", iconResName = "ic_bank_comm", isBuiltIn = true),
                Bank(id = 7, name = "邮储银行", code = "PSBC", iconResName = "ic_bank_psbc", isBuiltIn = true),
                Bank(id = 8, name = "民生银行", code = "CMBC", iconResName = "ic_bank_cmbc", isBuiltIn = true),
                Bank(id = 9, name = "浦发银行", code = "SPDB", iconResName = "ic_bank_spdb", isBuiltIn = true),
                Bank(id = 10, name = "兴业银行", code = "CIB", iconResName = "ic_bank_cib", isBuiltIn = true),
                Bank(id = 11, name = "中信银行", code = "CITIC", iconResName = "ic_bank_citic", isBuiltIn = true),
                Bank(id = 12, name = "光大银行", code = "CEB", iconResName = "ic_bank_ceb", isBuiltIn = true),
                Bank(id = 13, name = "平安银行", code = "PAB", iconResName = "ic_bank_pab", isBuiltIn = true),
                Bank(id = 14, name = "华夏银行", code = "HXB", iconResName = "ic_bank_hxb", isBuiltIn = true),
                Bank(id = 15, name = "广发银行", code = "CGB", iconResName = "ic_bank_cgb", isBuiltIn = true),
                Bank(id = 16, name = "北京银行", code = "BOB", iconResName = "ic_bank_bob", isBuiltIn = true),
                Bank(id = 17, name = "上海银行", code = "BOS", iconResName = "ic_bank_bos", isBuiltIn = true),
                Bank(id = 18, name = "江苏银行", code = "BOJS", iconResName = "ic_bank_bojs", isBuiltIn = true),
                Bank(id = 19, name = "南京银行", code = "BON", iconResName = "ic_bank_bon", isBuiltIn = true),
                Bank(id = 20, name = "宁波银行", code = "NBCB", iconResName = "ic_bank_nbcb", isBuiltIn = true),
                Bank(id = 21, name = "徽商银行", code = "HSB", iconResName = "ic_bank_hsb", isBuiltIn = true),
                Bank(id = 22, name = "杭州银行", code = "BOHZ", iconResName = "ic_bank_bohz", isBuiltIn = true),
                Bank(id = 23, name = "广州银行", code = "BOGZ", iconResName = "ic_bank_bogz", isBuiltIn = true),
                Bank(id = 24, name = "成都银行", code = "BOCD", iconResName = "ic_bank_bocd", isBuiltIn = true),
                Bank(id = 25, name = "重庆银行", code = "BOCQ", iconResName = "ic_bank_bocq", isBuiltIn = true),
                Bank(id = 26, name = "西安银行", code = "BOXA", iconResName = "ic_bank_boxa", isBuiltIn = true),
                Bank(id = 27, name = "大连银行", code = "BODL", iconResName = "ic_bank_bodl", isBuiltIn = true),
                Bank(id = 28, name = "吉林银行", code = "BOJL", iconResName = "ic_bank_bojl", isBuiltIn = true),
                Bank(id = 29, name = "河北银行", code = "BOHB", iconResName = "ic_bank_bohb", isBuiltIn = true),
                Bank(id = 30, name = "青岛银行", code = "BOQD", iconResName = "ic_bank_boqd", isBuiltIn = true),
                Bank(id = 31, name = "汇丰银行", code = "HSBC", iconResName = "ic_bank_hsbc", isBuiltIn = true),
                Bank(id = 32, name = "恒生银行", code = "HANGSENG", iconResName = "ic_bank_hangseng", isBuiltIn = true),
                Bank(id = 33, name = "渣打银行", code = "STANCHART", iconResName = "ic_bank_stanchart", isBuiltIn = true),
                Bank(id = 34, name = "中银香港", code = "BOCHK", iconResName = "ic_bank_bochk", isBuiltIn = true),
                Bank(id = 35, name = "东亚银行", code = "BEA", iconResName = "ic_bank_bea", isBuiltIn = true),
            )
    }
}
