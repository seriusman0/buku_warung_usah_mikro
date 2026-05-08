package com.bukuwarung.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bukuwarung.app.data.db.entity.StoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM store WHERE id = 1 LIMIT 1")
    fun getStore(): Flow<StoreEntity?>

    @Query("SELECT COUNT(*) FROM store WHERE id = 1")
    suspend fun hasStore(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStore(store: StoreEntity)
}
