package com.bukuwarung.app.domain.repository

import com.bukuwarung.app.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllProducts(): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    suspend fun getProductByBarcode(barcode: String): Product?
    suspend fun getProductById(id: Long): Product?
    suspend fun saveProduct(product: Product): Long
    suspend fun deleteProduct(id: Long)
    suspend fun updateStock(productId: Long, delta: Int)
    fun getLowStockProducts(threshold: Int = 5): Flow<List<Product>>
}
