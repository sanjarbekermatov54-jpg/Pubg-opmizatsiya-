package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.BoostRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface BoostDao {
    @Query("SELECT * FROM boost_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<BoostRecord>>

    @Query("SELECT * FROM boost_records ORDER BY timestamp DESC LIMIT 20")
    fun getRecentRecords(): Flow<List<BoostRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BoostRecord): Long

    @Query("DELETE FROM boost_records")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM boost_records")
    suspend fun getCount(): Int

    @Query("SELECT SUM(freedRamMb) FROM boost_records")
    fun getTotalFreedRam(): Flow<Int?>
}
