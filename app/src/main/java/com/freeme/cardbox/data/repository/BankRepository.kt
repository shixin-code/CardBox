package com.freeme.cardbox.data.repository

import com.freeme.cardbox.data.dao.BankDao
import com.freeme.cardbox.data.model.Bank
import kotlinx.coroutines.flow.Flow

/**
 * 银行数据仓库
 */
class BankRepository(private val bankDao: BankDao) {
    
    /**
     * 获取所有银行
     */
    fun getAllBanks(): Flow<List<Bank>> = bankDao.getAllBanks()
    
    /**
     * 根据ID获取银行
     */
    suspend fun getBankById(bankId: Long): Bank? = bankDao.getBankById(bankId)
    
    /**
     * 根据代码获取银行
     */
    suspend fun getBankByCode(code: String): Bank? = bankDao.getBankByCode(code)
    
    /**
     * 插入银行
     */
    suspend fun insert(bank: Bank): Long = bankDao.insert(bank)
    
    /**
     * 批量插入银行
     */
    suspend fun insertAll(banks: List<Bank>) = bankDao.insertAll(banks)
    
    /**
     * 更新银行
     */
    suspend fun update(bank: Bank) = bankDao.update(bank)
    
    /**
     * 删除银行
     */
    suspend fun delete(bank: Bank) = bankDao.delete(bank)
    
    /**
     * 获取银行数量
     */
    suspend fun getBankCount(): Int = bankDao.getBankCount()
}
