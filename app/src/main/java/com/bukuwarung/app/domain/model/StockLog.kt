package com.bukuwarung.app.domain.model

data class StockLog(
    val id: Long = 0,
    val productId: Long,
    val productName: String,
    val delta: Int,
    val reason: StockChangeReason,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

enum class StockChangeReason { SALE, RETURN, ADJUSTMENT, INITIAL }
