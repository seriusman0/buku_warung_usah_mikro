package com.bukuwarung.app.domain.repository

import com.bukuwarung.app.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun saveTransaction(transaction: Transaction): Long
    fun getTransactionsByDate(startMs: Long, endMs: Long): Flow<List<Transaction>>
    suspend fun getTransactionById(id: Long): Transaction?
    suspend fun voidTransaction(id: Long)
    fun getDailyRevenue(startMs: Long, endMs: Long): Flow<Long>
    fun getDailyTransactionCount(startMs: Long, endMs: Long): Flow<Int>
}
