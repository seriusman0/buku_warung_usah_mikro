package com.bukuwarung.app.data.repository

import com.bukuwarung.app.data.db.dao.DebtDao
import com.bukuwarung.app.data.db.entity.DebtEntity
import com.bukuwarung.app.domain.model.Debt
import com.bukuwarung.app.domain.model.DebtType
import com.bukuwarung.app.domain.repository.DebtRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DebtRepositoryImpl(private val dao: DebtDao) : DebtRepository {
    override fun getAll() = dao.getAll().map { it.map { e -> e.toDomain() } }
    override fun getByType(type: DebtType) = dao.getByType(type.name).map { it.map { e -> e.toDomain() } }
    override suspend fun save(debt: Debt) = dao.save(DebtEntity.fromDomain(debt))
    override suspend fun setPaid(id: Long, paid: Boolean) = dao.setPaid(id, paid)
    override suspend fun delete(id: Long) = dao.delete(id)
    override fun totalPiutangAktif() = dao.totalPiutangAktif()
    override fun totalHutangAktif() = dao.totalHutangAktif()
}
