package com.bukuwarung.app.domain.model

data class Debt(
    val id: Long = 0,
    val personName: String,
    val amount: Long,
    val description: String = "",
    val type: DebtType,
    val date: Long = System.currentTimeMillis(),
    val isPaid: Boolean = false
)

enum class DebtType {
    HUTANG,   // Kita yang berhutang ke orang lain
    PIUTANG   // Orang lain yang berhutang ke kita
}
