package com.bukuwarung.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bukuwarung.app.domain.model.Store

@Entity(tableName = "store")
data class StoreEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val ownerName: String,
    val phone: String,
    val address: String,
    val adminPasswordHash: String,
    val receiptFooter: String,
    val logoPath: String?
) {
    fun toDomain() = Store(id, name, ownerName, phone, address, adminPasswordHash, receiptFooter, logoPath)

    companion object {
        fun fromDomain(store: Store) = StoreEntity(
            id = store.id,
            name = store.name,
            ownerName = store.ownerName,
            phone = store.phone,
            address = store.address,
            adminPasswordHash = store.adminPasswordHash,
            receiptFooter = store.receiptFooter,
            logoPath = store.logoPath
        )
    }
}
