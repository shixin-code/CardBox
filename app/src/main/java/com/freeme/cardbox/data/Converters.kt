package com.freeme.cardbox.data

import androidx.room.TypeConverter
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType

/**
 * Room 类型转换器
 */
class Converters {
    @TypeConverter
    fun fromCardType(value: CardType): String = value.name

    @TypeConverter
    fun toCardType(value: String): CardType = CardType.valueOf(value)

    @TypeConverter
    fun fromCardBrand(value: CardBrand): String = value.name

    @TypeConverter
    fun toCardBrand(value: String): CardBrand = CardBrand.valueOf(value)

    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(",")

    @TypeConverter
    fun toStringList(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split(",")
}
