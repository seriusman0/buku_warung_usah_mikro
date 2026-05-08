package com.bukuwarung.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bukuwarung.app.data.db.entity.ProductBarcodeEntity

@Dao
interface ProductBarcodeDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(barcodes: List<ProductBarcodeEntity>)

    @Query("DELETE FROM product_barcode WHERE productId = :productId")
    suspend fun deleteForProduct(productId: Long)

    @Query("SELECT productId FROM product_barcode WHERE barcode = :barcode LIMIT 1")
    suspend fun findProductIdByBarcode(barcode: String): Long?

    @Query("SELECT barcode FROM product_barcode WHERE productId = :productId ORDER BY id ASC")
    suspend fun getBarcodesForProduct(productId: Long): List<String>
}
