package com.bukuwarung.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.bukuwarung.app.data.db.entity.TransactionEntity
import com.bukuwarung.app.data.db.entity.TransactionItemEntity
import com.bukuwarung.app.data.db.entity.TransactionWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItems(items: List<TransactionItemEntity>)

    @Transaction
    @Query("SELECT * FROM transaction_header WHERE timestamp BETWEEN :startMs AND :endMs ORDER BY timestamp DESC")
    fun getTransactionsByDate(startMs: Long, endMs: Long): Flow<List<TransactionWithItems>>

    @Transaction
    @Query("SELECT * FROM transaction_header WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionWithItems?

    @Query("UPDATE transaction_header SET status = 'VOIDED' WHERE id = :id")
    suspend fun voidTransaction(id: Long)

    @Query("SELECT COALESCE(SUM(amountPaid - discountAmount), 0) FROM transaction_header WHERE timestamp BETWEEN :startMs AND :endMs AND status = 'COMPLETED'")
    fun getDailyRevenue(startMs: Long, endMs: Long): Flow<Long>

    @Query("SELECT COUNT(*) FROM transaction_header WHERE timestamp BETWEEN :startMs AND :endMs AND status = 'COMPLETED'")
    fun getDailyCount(startMs: Long, endMs: Long): Flow<Int>
}
