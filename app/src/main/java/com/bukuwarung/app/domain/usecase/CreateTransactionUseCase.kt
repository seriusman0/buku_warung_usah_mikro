package com.bukuwarung.app.domain.usecase

import com.bukuwarung.app.data.db.entity.StockLogEntity
import com.bukuwarung.app.data.db.dao.StockLogDao
import com.bukuwarung.app.domain.model.StockChangeReason
import com.bukuwarung.app.domain.model.StockLog
import com.bukuwarung.app.domain.model.Transaction
import com.bukuwarung.app.domain.repository.ProductRepository
import com.bukuwarung.app.domain.repository.TransactionRepository

class CreateTransactionUseCase(
    private val transactionRepo: TransactionRepository,
    private val productRepo: ProductRepository,
    private val stockLogDao: StockLogDao
) {
    suspend operator fun invoke(transaction: Transaction): Result<Long> = runCatching {
        require(transaction.items.isNotEmpty()) { "Transaksi kosong" }
        require(transaction.total > 0) { "Total transaksi harus lebih dari 0" }
        require(transaction.amountPaid >= transaction.total) { "Uang bayar kurang" }

        val txId = transactionRepo.saveTransaction(transaction)

        // Deduct stock and write log for each item
        transaction.items.forEach { item ->
            productRepo.updateStock(item.productId, -item.quantity)
            stockLogDao.insert(
                StockLogEntity.fromDomain(
                    StockLog(
                        productId = item.productId,
                        productName = item.productName,
                        delta = -item.quantity,
                        reason = StockChangeReason.SALE,
                        note = "Transaksi #$txId",
                        timestamp = transaction.timestamp
                    )
                )
            )
        }
        txId
    }
}
