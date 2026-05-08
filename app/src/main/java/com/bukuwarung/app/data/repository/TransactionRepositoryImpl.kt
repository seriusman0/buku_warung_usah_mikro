package com.bukuwarung.app.data.repository

import com.bukuwarung.app.data.db.dao.TransactionDao
import com.bukuwarung.app.data.db.entity.TransactionEntity
import com.bukuwarung.app.data.db.entity.TransactionItemEntity
import com.bukuwarung.app.domain.model.Transaction
import com.bukuwarung.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(private val dao: TransactionDao) : TransactionRepository {

    override suspend fun saveTransaction(transaction: Transaction): Long {
        val entity = TransactionEntity(
            timestamp = transaction.timestamp,
            discountAmount = transaction.discountAmount,
            paymentMethod = transaction.paymentMethod.name,
            amountPaid = transaction.amountPaid,
            status = transaction.status.name,
            cashierName = transaction.cashierName
        )
        val txId = dao.insertTransaction(entity)
        val itemEntities = transaction.items.map { item ->
            TransactionItemEntity(
                transactionId = txId,
                productId = item.productId,
                productName = item.productName,
                priceSnapshot = item.priceSnapshot,
                quantity = item.quantity
            )
        }
        dao.insertItems(itemEntities)
        return txId
    }

    override fun getTransactionsByDate(startMs: Long, endMs: Long): Flow<List<Transaction>> =
        dao.getTransactionsByDate(startMs, endMs).map { list -> list.map { it.toDomain() } }

    override suspend fun getTransactionById(id: Long): Transaction? =
        dao.getById(id)?.toDomain()

    override suspend fun voidTransaction(id: Long) = dao.voidTransaction(id)

    override fun getDailyRevenue(startMs: Long, endMs: Long): Flow<Long> =
        dao.getDailyRevenue(startMs, endMs)

    override fun getDailyTransactionCount(startMs: Long, endMs: Long): Flow<Int> =
        dao.getDailyCount(startMs, endMs)
}
