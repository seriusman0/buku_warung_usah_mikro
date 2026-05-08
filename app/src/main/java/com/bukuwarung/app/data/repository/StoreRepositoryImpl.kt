package com.bukuwarung.app.data.repository

import com.bukuwarung.app.data.db.dao.StoreDao
import com.bukuwarung.app.data.db.entity.StoreEntity
import com.bukuwarung.app.domain.model.Store
import com.bukuwarung.app.domain.repository.StoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StoreRepositoryImpl(private val dao: StoreDao) : StoreRepository {

    override fun getStore(): Flow<Store?> = dao.getStore().map { it?.toDomain() }

    override suspend fun saveStore(store: Store) {
        dao.saveStore(StoreEntity.fromDomain(store))
    }

    override suspend fun isSetupComplete(): Boolean = dao.hasStore() > 0
}
