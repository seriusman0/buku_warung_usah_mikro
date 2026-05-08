package com.bukuwarung.app.domain.repository

import com.bukuwarung.app.domain.model.Store
import kotlinx.coroutines.flow.Flow

interface StoreRepository {
    fun getStore(): Flow<Store?>
    suspend fun saveStore(store: Store)
    suspend fun isSetupComplete(): Boolean
}
