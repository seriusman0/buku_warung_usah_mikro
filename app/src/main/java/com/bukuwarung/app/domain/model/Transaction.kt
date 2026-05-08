package com.bukuwarung.app.domain.model

data class Transaction(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val items: List<TransactionItem> = emptyList(),
    val discountAmount: Long = 0,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val amountPaid: Long = 0,
    val status: TransactionStatus = TransactionStatus.COMPLETED,
    val cashierName: String = ""
) {
    val subtotal: Long get() = items.sumOf { it.subtotal }
    val total: Long get() = subtotal - discountAmount
    val change: Long get() = amountPaid - total
}

data class TransactionItem(
    val id: Long = 0,
    val transactionId: Long = 0,
    val productId: Long,
    val productName: String,
    val priceSnapshot: Long,
    val quantity: Int
) {
    val subtotal: Long get() = priceSnapshot * quantity
}

enum class PaymentMethod { CASH, TRANSFER, QRIS }

enum class TransactionStatus { COMPLETED, VOIDED }
