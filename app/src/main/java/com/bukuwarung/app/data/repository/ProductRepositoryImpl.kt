package com.bukuwarung.app.data.repository

import com.bukuwarung.app.data.db.dao.ProductBarcodeDao
import com.bukuwarung.app.data.db.dao.ProductDao
import com.bukuwarung.app.data.db.entity.ProductBarcodeEntity
import com.bukuwarung.app.data.db.entity.ProductEntity
import com.bukuwarung.app.domain.model.Product
import com.bukuwarung.app.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepositoryImpl(
    private val dao: ProductDao,
    private val barcodeDao: ProductBarcodeDao
) : ProductRepository {

    override fun getAllProducts(): Flow<List<Product>> =
        dao.getAllProducts().map { list -> list.map { it.toDomain() } }

    override fun searchProducts(query: String): Flow<List<Product>> =
        dao.searchProducts(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getProductByBarcode(barcode: String): Product? =
        dao.getByBarcode(barcode)?.toDomain()

    override suspend fun getProductById(id: Long): Product? {
        val entity = dao.getByIdSimple(id) ?: return null
        val barcodes = barcodeDao.getBarcodesForProduct(id)
        return Product(
            id = entity.id,
            barcodes = barcodes,
            name = entity.name,
            sellPrice = entity.sellPrice,
            stock = entity.stock,
            category = entity.category,
            isActive = entity.isActive
        )
    }

    override suspend fun saveProduct(product: Product): Long {
        val entity = ProductEntity(
            id = product.id,
            name = product.name,
            sellPrice = product.sellPrice,
            stock = product.stock,
            category = product.category,
            isActive = product.isActive
        )
        val productId = dao.save(entity)
        // Replace barcodes
        barcodeDao.deleteForProduct(productId)
        if (product.barcodes.isNotEmpty()) {
            barcodeDao.insertAll(product.barcodes.map { barcode ->
                ProductBarcodeEntity(productId = productId, barcode = barcode)
            })
        }
        return productId
    }

    override suspend fun deleteProduct(id: Long) = dao.softDelete(id)

    override suspend fun updateStock(productId: Long, delta: Int) =
        dao.updateStock(productId, delta)

    override fun getLowStockProducts(threshold: Int): Flow<List<Product>> =
        dao.getLowStock(threshold).map { list -> list.map { it.toDomain() } }
}
