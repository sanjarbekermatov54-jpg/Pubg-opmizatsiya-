package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.PubgConfigPreset
import kotlinx.coroutines.flow.Flow

@Dao
interface PubgConfigDao {
    @Query("SELECT * FROM pubg_config_presets ORDER BY id ASC")
    fun getAllPresets(): Flow<List<PubgConfigPreset>>

    @Query("SELECT * FROM pubg_config_presets WHERE id = :id")
    suspend fun getPresetById(id: Long): PubgConfigPreset?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preset: PubgConfigPreset): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(presets: List<PubgConfigPreset>)

    @Update
    suspend fun update(preset: PubgConfigPreset)

    @Delete
    suspend fun delete(preset: PubgConfigPreset)

    @Query("SELECT COUNT(*) FROM pubg_config_presets")
    suspend fun getCount(): Int
}
