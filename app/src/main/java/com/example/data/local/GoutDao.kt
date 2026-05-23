package com.example.data.local

import androidx.room.*
import com.example.data.model.GoutFlareEntry
import com.example.data.model.UricAcidEntry
import com.example.data.model.WaterLog
import kotlinx.coroutines.flow.Flow

@Dao
interface GoutDao {
    // --- Uric Acid Queries ---
    @Query("SELECT * FROM uric_acid_entries ORDER BY timestamp DESC")
    fun getAllUricAcidEntriesFlow(): Flow<List<UricAcidEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUricAcidEntry(entry: UricAcidEntry)

    @Delete
    suspend fun deleteUricAcidEntry(entry: UricAcidEntry)


    // --- Gout Flare Queries ---
    @Query("SELECT * FROM gout_flare_entries ORDER BY timestamp DESC")
    fun getAllGoutFlareEntriesFlow(): Flow<List<GoutFlareEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoutFlareEntry(entry: GoutFlareEntry)

    @Delete
    suspend fun deleteGoutFlareEntry(entry: GoutFlareEntry)


    // --- Water Log Queries ---
    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun getAllWaterLogsFlow(): Flow<List<WaterLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLog)

    @Delete
    suspend fun deleteWaterLog(log: WaterLog)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWaterLogById(id: Int)
}
