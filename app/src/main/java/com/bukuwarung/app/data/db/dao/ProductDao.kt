package com.bukuwarung.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.bukuwarung.app.data.db.entity.ProductEntity
import com.bukuwarung.app.data.db.entity.ProductWithBarcodes
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Transaction
    @Query("SELECT * FROM product WHERE isActive = 1 ORDER BY id DESC")
    fun getAllProducts(): Flow<List<ProductWithBarcodes>>

    @Transaction
    @Query("""
        SELECT DISTINCT p.* FROM product p
        LEFT JOIN product_barcode pb ON p.id = pb.productId
        WHERE p.isActive = 1 AND (p.name LIKE '%' || :query || '%' OR pb.barcode LIKE '%' || :query || '%')
        ORDER BY p.name ASC
    """)
    fun searchProducts(query: String): Flow<List<ProductWithBarcodes>>

    @Transaction
    @Query("SELECT p.* FROM product p INNER JOIN product_barcode pb ON p.id = pb.productId WHERE pb.barcode = :barcode AND p.isActive = 1 LIMIT 1")
    suspend fun getByBarcode(barcode: String): ProductWithBarcodes?

    @Transaction
    @Query("SELECT * FROM product WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProductWithBarcodes?

    @Query("SELECT * FROM product WHERE id = :id LIMIT 1")
    suspend fun getByIdSimple(id: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(product: ProductEntity): Long

    @Query("UPDATE product SET isActive = 0 WHERE id = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE product SET stock = stock + :delta WHERE id = :productId")
    suspend fun updateStock(productId: Long, delta: Int)

    @Transaction
    @Query("SELECT * FROM product WHERE isActive = 1 AND stock <= :threshold AND stock >= 0 ORDER BY stock ASC")
    fun getLowStock(threshold: Int): Flow<List<ProductWithBarcodes>>
}
