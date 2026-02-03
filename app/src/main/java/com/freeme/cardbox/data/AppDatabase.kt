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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * CardBox 应用数据库
 */
@Database(
    entities = [Card::class, Bank::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun cardDao(): CardDao
    abstract fun bankDao(): BankDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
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
    
    /**
     * 数据库回调，用于初始化预置数据
     */
    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.bankDao())
                }
            }
        }
        
        private suspend fun populateDatabase(bankDao: BankDao) {
            // 插入预置银行数据
            bankDao.insertAll(Bank.PRESET_BANKS)
        }
    }
}
