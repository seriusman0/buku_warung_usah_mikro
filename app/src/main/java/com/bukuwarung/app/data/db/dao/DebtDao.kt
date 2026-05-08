package com.bukuwarung.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bukuwarung.app.data.db.entity.DebtEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Query("SELECT * FROM debt ORDER BY date DESC")
    fun getAll(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debt WHERE type = :type ORDER BY date DESC")
    fun getByType(type: String): Flow<List<DebtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(debt: DebtEntity): Long

    @Query("UPDATE debt SET isPaid = :paid WHERE id = :id")
    suspend fun setPaid(id: Long, paid: Boolean)

    @Query("DELETE FROM debt WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COALESCE(SUM(amount),0) FROM debt WHERE type = 'PIUTANG' AND isPaid = 0")
    fun totalPiutangAktif(): Flow<Long>

    @Query("SELECT COALESCE(SUM(amount),0) FROM debt WHERE type = 'HUTANG' AND isPaid = 0")
    fun totalHutangAktif(): Flow<Long>
}
