package com.bukuwarung.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bukuwarung.app.data.db.entity.StockLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockLogDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(log: StockLogEntity)

    @Query("SELECT * FROM stock_log WHERE productId = :productId ORDER BY timestamp DESC")
    fun getLogsForProduct(productId: Long): Flow<List<StockLogEntity>>

    @Query("SELECT * FROM stock_log ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 100): Flow<List<StockLogEntity>>
}
