package com.freeme.cardbox.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.freeme.cardbox.data.dao.BankDao
import com.freeme.cardbox.data.dao.CardDao
import com.freeme.cardbox.data.model.Bank
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardBrand
import com.freeme.cardbox.data.model.CardType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** CardBox 应用数据库 */
@Database(entities = [Card::class, Bank::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cardDao(): CardDao
    abstract fun bankDao(): BankDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE
                    ?: synchronized(this) {
                        val instance =
                                Room.databaseBuilder(
                                                context.applicationContext,
                                                AppDatabase::class.java,
                                                "cardbox_database"
                                        )
                                        .addCallback(DatabaseCallback())
                                        .build()
                        INSTANCE = instance
                        instance
                    }
        }
    }

    /** 数据库回调，用于初始化预置数据 */
    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.bankDao(), database.cardDao())
                }
            }
        }

        private suspend fun populateDatabase(bankDao: BankDao, cardDao: CardDao) {
            // 插入预置银行数据
            bankDao.insertAll(Bank.PRESET_BANKS)

            // 仅在 Debug 构建中插入测试卡片数据
            if (com.freeme.cardbox.BuildConfig.DEBUG) {
                val testCards =
                        listOf(
                                Card(
                                        name = "主消费 Visa 卡",
                                        cardNumber = "4242424242429821",
                                        cardType = CardType.CREDIT,
                                        cardBrand = CardBrand.VISA,
                                        bankId = 1L, // 招商银行
                                        holderName = "JONATHAN DOE",
                                        expiryDate = "12/26",
                                        cvv = "123",
                                        creditLimit = 15000.00,
                                        billingDay = 12,
                                        dueDay = 1,
                                        tags = listOf("线上支付", "主力卡", "购物", "出行"),
                                        sortOrder = 0
                                ),
                                Card(
                                        name = "工资储蓄卡",
                                        cardNumber = "6222021234567890123",
                                        cardType = CardType.DEBIT,
                                        cardBrand = CardBrand.UNIONPAY,
                                        bankId = 2L, // 工商银行
                                        holderName = "ZHANG SAN",
                                        expiryDate = "08/28",
                                        cvv = "456",
                                        balance = 28500.00,
                                        tags = listOf("工资卡", "储蓄"),
                                        sortOrder = 1
                                ),
                                Card(
                                        name = "万事达黑金卡",
                                        cardNumber = "5555555555554444",
                                        cardType = CardType.CREDIT,
                                        cardBrand = CardBrand.MASTERCARD,
                                        bankId = 3L, // 建设银行
                                        holderName = "LI SI",
                                        expiryDate = "03/27",
                                        cvv = "789",
                                        creditLimit = 50000.00,
                                        billingDay = 25,
                                        dueDay = 15,
                                        tags = listOf("高端卡", "旅行", "购物"),
                                        sortOrder = 2
                                )
                        )

                testCards.forEach { card -> cardDao.insert(card) }
            }
        }
    }
}
