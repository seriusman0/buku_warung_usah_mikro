package com.bukuwarung.app.domain.model

data class Store(
    val id: Long = 1,
    val name: String,
    val ownerName: String,
    val phone: String,
    val address: String = "",
    val adminPasswordHash: String = "",
    val receiptFooter: String = "",
    val logoPath: String? = null
)
