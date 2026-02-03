package com.freeme.cardbox.data.dao

import androidx.room.*
import com.freeme.cardbox.data.model.Bank
import kotlinx.coroutines.flow.Flow

/**
 * 银行数据访问对象
 */
@Dao
interface BankDao {
    
    /**
     * 获取所有银行
     */
    @Query("SELECT * FROM banks ORDER BY name ASC")
    fun getAllBanks(): Flow<List<Bank>>
    
    /**
     * 根据ID获取银行
     */
    @Query("SELECT * FROM banks WHERE id = :bankId")
    suspend fun getBankById(bankId: Long): Bank?
    
    /**
     * 根据代码获取银行
     */
    @Query("SELECT * FROM banks WHERE code = :code")
    suspend fun getBankByCode(code: String): Bank?
    
    /**
     * 插入银行
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bank: Bank): Long
    
    /**
     * 批量插入银行
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(banks: List<Bank>)
    
    /**
     * 更新银行
     */
    @Update
    suspend fun update(bank: Bank)
    
    /**
     * 删除银行
     */
    @Delete
    suspend fun delete(bank: Bank)
    
    /**
     * 获取银行数量
     */
    @Query("SELECT COUNT(*) FROM banks")
    suspend fun getBankCount(): Int
}
