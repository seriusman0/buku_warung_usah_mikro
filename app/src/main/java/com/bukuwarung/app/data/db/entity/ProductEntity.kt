package com.bukuwarung.app.data.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.bukuwarung.app.domain.model.Product

@Entity(tableName = "product", indices = [Index("name")])
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sellPrice: Long,
    val stock: Int,
    val category: String,
    val isActive: Boolean
)

data class ProductWithBarcodes(
    @Embedded val product: ProductEntity,
    @Relation(parentColumn = "id", entityColumn = "productId")
    val barcodes: List<ProductBarcodeEntity>
) {
    fun toDomain() = Product(
        id = product.id,
        barcodes = barcodes.map { it.barcode },
        name = product.name,
        sellPrice = product.sellPrice,
        stock = product.stock,
        category = product.category,
        isActive = product.isActive
    )
}
