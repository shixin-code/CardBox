package com.freeme.cardbox.data.repository

import com.freeme.cardbox.data.dao.BankCardCount
import com.freeme.cardbox.data.dao.CardDao
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardType
import kotlinx.coroutines.flow.Flow

/**
 * 卡片数据仓库
 */
class CardRepository(private val cardDao: CardDao) {
    
    /**
     * 获取所有卡片
     */
    fun getAllCards(): Flow<List<Card>> = cardDao.getAllCards()
    
    /**
     * 根据ID获取卡片
     */
    suspend fun getCardById(cardId: Long): Card? = cardDao.getCardById(cardId)
    
    /**
     * 根据ID获取卡片（Flow）
     */
    fun getCardByIdFlow(cardId: Long): Flow<Card?> = cardDao.getCardByIdFlow(cardId)
    
    /**
     * 根据银行获取卡片
     */
    fun getCardsByBank(bankId: Long): Flow<List<Card>> = cardDao.getCardsByBank(bankId)
    
    /**
     * 根据类型获取卡片
     */
    fun getCardsByType(cardType: CardType): Flow<List<Card>> = cardDao.getCardsByType(cardType)
    
    /**
     * 根据标签获取卡片
     */
    fun getCardsByTag(tag: String): Flow<List<Card>> = cardDao.getCardsByTag(tag)
    
    /**
     * 搜索卡片
     */
    fun searchCards(query: String): Flow<List<Card>> = cardDao.searchCards(query)
    
    /**
     * 获取各银行卡片数量
     */
    fun getCardCountByBank(): Flow<List<BankCardCount>> = cardDao.getCardCountByBank()
    
    /**
     * 插入卡片
     */
    suspend fun insert(card: Card): Long = cardDao.insert(card)
    
    /**
     * 更新卡片
     */
    suspend fun update(card: Card) = cardDao.update(card)
    
    /**
     * 删除卡片
     */
    suspend fun delete(card: Card) = cardDao.delete(card)
    
    /**
     * 根据ID删除卡片
     */
    suspend fun deleteById(cardId: Long) = cardDao.deleteById(cardId)
    
    /**
     * 批量删除卡片
     */
    suspend fun deleteByIds(cardIds: List<Long>) = cardDao.deleteByIds(cardIds)
    
    /**
     * 更新排序
     */
    suspend fun updateSortOrder(cardId: Long, sortOrder: Int) = 
        cardDao.updateSortOrder(cardId, sortOrder)
    
    /**
     * 更新标签
     */
    suspend fun updateTags(cardIds: List<Long>, tags: List<String>) =
        cardDao.updateTags(cardIds, tags.joinToString(","))
}
