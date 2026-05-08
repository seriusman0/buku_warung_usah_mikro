package com.bukuwarung.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bukuwarung.app.data.db.dao.DebtDao
import com.bukuwarung.app.data.db.dao.ProductBarcodeDao
import com.bukuwarung.app.data.db.dao.ProductDao
import com.bukuwarung.app.data.db.dao.StockLogDao
import com.bukuwarung.app.data.db.dao.StoreDao
import com.bukuwarung.app.data.db.dao.TransactionDao
import com.bukuwarung.app.data.db.entity.DebtEntity
import com.bukuwarung.app.data.db.entity.ProductBarcodeEntity
import com.bukuwarung.app.data.db.entity.ProductEntity
import com.bukuwarung.app.data.db.entity.StockLogEntity
import com.bukuwarung.app.data.db.entity.StoreEntity
import com.bukuwarung.app.data.db.entity.TransactionEntity
import com.bukuwarung.app.data.db.entity.TransactionItemEntity

@Database(
    entities = [
        StoreEntity::class,
        ProductEntity::class,
        ProductBarcodeEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class,
        StockLogEntity::class,
        DebtEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun storeDao(): StoreDao
    abstract fun productDao(): ProductDao
    abstract fun productBarcodeDao(): ProductBarcodeDao
    abstract fun transactionDao(): TransactionDao
    abstract fun stockLogDao(): StockLogDao
    abstract fun debtDao(): DebtDao

    companion object {
        const val DB_NAME = "buku_warung.db"

        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, DB_NAME
                )
                .fallbackToDestructiveMigration()
                .build().also { instance = it }
            }
    }
}
