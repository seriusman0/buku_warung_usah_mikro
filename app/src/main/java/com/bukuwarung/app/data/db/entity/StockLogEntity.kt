package com.bukuwarung.app.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bukuwarung.app.domain.model.StockChangeReason
import com.bukuwarung.app.domain.model.StockLog

@Entity(tableName = "stock_log", indices = [Index("productId"), Index("timestamp")])
data class StockLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val delta: Int,
    val reason: String,
    val note: String,
    val timestamp: Long
) {
    fun toDomain() = StockLog(id, productId, productName, delta, StockChangeReason.valueOf(reason), note, timestamp)

    companion object {
        fun fromDomain(log: StockLog) = StockLogEntity(
            id = log.id,
            productId = log.productId,
            productName = log.productName,
            delta = log.delta,
            reason = log.reason.name,
            note = log.note,
            timestamp = log.timestamp
        )
    }
}
