package com.bukuwarung.app

import android.app.Application
import com.bukuwarung.app.data.db.AppDatabase
import com.bukuwarung.app.data.repository.DebtRepositoryImpl
import com.bukuwarung.app.data.repository.ProductRepositoryImpl
import com.bukuwarung.app.data.repository.StoreRepositoryImpl
import com.bukuwarung.app.data.repository.TransactionRepositoryImpl
import com.bukuwarung.app.domain.usecase.CreateTransactionUseCase
import com.bukuwarung.app.domain.usecase.GetDailySummaryUseCase
import com.bukuwarung.app.util.BackupManager

class BukuWarungApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }

    val storeRepository      by lazy { StoreRepositoryImpl(database.storeDao()) }
    val productRepository    by lazy { ProductRepositoryImpl(database.productDao(), database.productBarcodeDao()) }
    val transactionRepository by lazy { TransactionRepositoryImpl(database.transactionDao()) }
    val debtRepository       by lazy { DebtRepositoryImpl(database.debtDao()) }

    val createTransactionUseCase by lazy {
        CreateTransactionUseCase(transactionRepository, productRepository, database.stockLogDao())
    }
    val getDailySummaryUseCase by lazy {
        GetDailySummaryUseCase(transactionRepository, productRepository)
    }

    val backupManager by lazy { BackupManager(this, database) }
}
