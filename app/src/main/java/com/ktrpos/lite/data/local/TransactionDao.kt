package com.ktrpos.lite.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Transaction
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeAllTransactions(): Flow<List<TransactionWithItems>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE timestamp >= :startMs AND timestamp <= :endMs ORDER BY timestamp DESC")
    fun observeTransactionsInRange(startMs: Long, endMs: Long): Flow<List<TransactionWithItems>>

    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :startMs AND timestamp <= :endMs")
    suspend fun countTransactionsInRange(startMs: Long, endMs: Long): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :startMs AND timestamp <= :endMs")
    fun observeTransactionCountInRange(startMs: Long, endMs: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransactionItems(items: List<TransactionItemEntity>)

    @Transaction
    suspend fun recordSaleAndDecrementStock(
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>,
        productDao: ProductDao
    ): Long {
        val now = System.currentTimeMillis()
        for (item in items) {
            val updatedRows = productDao.decrementStockIfAvailable(item.productId, item.quantity, now)
            if (updatedRows == 0) {
                throw IllegalStateException("Stok ${item.productName} tidak mencukupi")
            }
        }
        val txId = insertTransaction(transaction)
        val mapped = items.map { it.copy(id = 0L, transactionId = txId) }
        insertTransactionItems(mapped)
        return txId
    }
}
