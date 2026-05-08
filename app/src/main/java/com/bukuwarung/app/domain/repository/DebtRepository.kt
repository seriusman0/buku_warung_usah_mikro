package com.bukuwarung.app.domain.repository

import com.bukuwarung.app.domain.model.Debt
import com.bukuwarung.app.domain.model.DebtType
import kotlinx.coroutines.flow.Flow

interface DebtRepository {
    fun getAll(): Flow<List<Debt>>
    fun getByType(type: DebtType): Flow<List<Debt>>
    suspend fun save(debt: Debt): Long
    suspend fun setPaid(id: Long, paid: Boolean)
    suspend fun delete(id: Long)
    fun totalPiutangAktif(): Flow<Long>
    fun totalHutangAktif(): Flow<Long>
}
