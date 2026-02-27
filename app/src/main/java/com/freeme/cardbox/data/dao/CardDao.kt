package com.freeme.cardbox.data.dao

import androidx.room.*
import com.freeme.cardbox.data.model.Card
import com.freeme.cardbox.data.model.CardType
import kotlinx.coroutines.flow.Flow

/**
 * 卡片数据访问对象
 */
@Dao
interface CardDao {
    /**
     * 获取所有卡片，按排序顺序和创建时间排序
     */
    @Query("SELECT * FROM cards ORDER BY sort_order ASC, created_at DESC")
    fun getAllCards(): Flow<List<Card>>

    /**
     * 根据ID获取卡片
     */
    @Query("SELECT * FROM cards WHERE id = :cardId")
    suspend fun getCardById(cardId: Long): Card?

    /**
     * 根据ID获取卡片（Flow）
     */
    @Query("SELECT * FROM cards WHERE id = :cardId")
    fun getCardByIdFlow(cardId: Long): Flow<Card?>

    /**
     * 根据银行ID获取卡片
     */
    @Query("SELECT * FROM cards WHERE bank_id = :bankId ORDER BY sort_order ASC")
    fun getCardsByBank(bankId: Long): Flow<List<Card>>

    /**
     * 根据卡片类型获取卡片
     */
    @Query("SELECT * FROM cards WHERE card_type = :cardType ORDER BY sort_order ASC")
    fun getCardsByType(cardType: CardType): Flow<List<Card>>

    /**
     * 根据标签搜索卡片
     */
    @Query("SELECT * FROM cards WHERE tags LIKE '%' || :tag || '%' ORDER BY sort_order ASC")
    fun getCardsByTag(tag: String): Flow<List<Card>>

    /**
     * 搜索卡片（按名称或持卡人姓名）
     */
    @Query(
        """
        SELECT * FROM cards 
        WHERE name LIKE '%' || :query || '%' 
           OR holder_name LIKE '%' || :query || '%'
           OR card_number LIKE '%' || :query
        ORDER BY sort_order ASC
    """,
    )
    fun searchCards(query: String): Flow<List<Card>>

    /**
     * 获取各银行的卡片数量
     */
    @Query("SELECT bank_id, COUNT(*) as count FROM cards WHERE bank_id IS NOT NULL GROUP BY bank_id")
    fun getCardCountByBank(): Flow<List<BankCardCount>>

    /**
     * 插入卡片
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: Card): Long

    /**
     * 更新卡片
     */
    @Update
    suspend fun update(card: Card)

    /**
     * 删除卡片
     */
    @Delete
    suspend fun delete(card: Card)

    /**
     * 根据ID删除卡片
     */
    @Query("DELETE FROM cards WHERE id = :cardId")
    suspend fun deleteById(cardId: Long)

    /**
     * 批量删除卡片
     */
    @Query("DELETE FROM cards WHERE id IN (:cardIds)")
    suspend fun deleteByIds(cardIds: List<Long>)

    /**
     * 更新卡片排序
     */
    @Query("UPDATE cards SET sort_order = :sortOrder WHERE id = :cardId")
    suspend fun updateSortOrder(
        cardId: Long,
        sortOrder: Int,
    )

    /**
     * 更新卡片标签
     */
    @Query("UPDATE cards SET tags = :tags, updated_at = :updatedAt WHERE id IN (:cardIds)")
    suspend fun updateTags(
        cardIds: List<Long>,
        tags: String,
        updatedAt: Long = System.currentTimeMillis(),
    )
}

/**
 * 银行卡片数量统计
 */
data class BankCardCount(
    @ColumnInfo(name = "bank_id") val bankId: Long,
    @ColumnInfo(name = "count") val count: Int,
)
