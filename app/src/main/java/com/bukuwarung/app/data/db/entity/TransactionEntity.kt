package com.bukuwarung.app.data.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.bukuwarung.app.domain.model.PaymentMethod
import com.bukuwarung.app.domain.model.Transaction
import com.bukuwarung.app.domain.model.TransactionItem
import com.bukuwarung.app.domain.model.TransactionStatus

@Entity(tableName = "transaction_header")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val discountAmount: Long,
    val paymentMethod: String,
    val amountPaid: Long,
    val status: String,
    val cashierName: String
)

@Entity(
    tableName = "transaction_item",
    foreignKeys = [ForeignKey(
        entity = TransactionEntity::class,
        parentColumns = ["id"],
        childColumns = ["transactionId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("transactionId")]
)
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val productId: Long,
    val productName: String,
    val priceSnapshot: Long,
    val quantity: Int
) {
    fun toDomain() = TransactionItem(id, transactionId, productId, productName, priceSnapshot, quantity)
}

data class TransactionWithItems(
    @Embedded val transaction: TransactionEntity,
    @Relation(parentColumn = "id", entityColumn = "transactionId")
    val items: List<TransactionItemEntity>
) {
    fun toDomain() = Transaction(
        id = transaction.id,
        timestamp = transaction.timestamp,
        items = items.map { it.toDomain() },
        discountAmount = transaction.discountAmount,
        paymentMethod = PaymentMethod.valueOf(transaction.paymentMethod),
        amountPaid = transaction.amountPaid,
        status = TransactionStatus.valueOf(transaction.status),
        cashierName = transaction.cashierName
    )
}
