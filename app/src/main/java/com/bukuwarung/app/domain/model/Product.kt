package com.bukuwarung.app.domain.model

data class Product(
    val id: Long = 0,
    val barcodes: List<String> = emptyList(),
    val name: String,
    val sellPrice: Long,
    val stock: Int,
    val category: String = "",
    val isActive: Boolean = true
) {
    val isLowStock: Boolean get() = stock in 1..5
    val isOutOfStock: Boolean get() = stock <= 0
}
