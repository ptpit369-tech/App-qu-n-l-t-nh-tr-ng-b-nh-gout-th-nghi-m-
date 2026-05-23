package com.example.data.repository

import com.example.data.local.GoutDao
import com.example.data.model.GoutFlareEntry
import com.example.data.model.UricAcidEntry
import com.example.data.model.WaterLog
import kotlinx.coroutines.flow.Flow

class GoutRepository(private val goutDao: GoutDao) {
    val uricAcidEntries: Flow<List<UricAcidEntry>> = goutDao.getAllUricAcidEntriesFlow()
    val goutFlareEntries: Flow<List<GoutFlareEntry>> = goutDao.getAllGoutFlareEntriesFlow()
    val waterLogs: Flow<List<WaterLog>> = goutDao.getAllWaterLogsFlow()

    suspend fun insertUricAcid(entry: UricAcidEntry) {
        goutDao.insertUricAcidEntry(entry)
    }

    suspend fun deleteUricAcid(entry: UricAcidEntry) {
        goutDao.deleteUricAcidEntry(entry)
    }

    suspend fun insertGoutFlare(entry: GoutFlareEntry) {
        goutDao.insertGoutFlareEntry(entry)
    }

    suspend fun deleteGoutFlare(entry: GoutFlareEntry) {
        goutDao.deleteGoutFlareEntry(entry)
    }

    suspend fun insertWaterLog(log: WaterLog) {
        goutDao.insertWaterLog(log)
    }

    suspend fun deleteWaterLog(log: WaterLog) {
        goutDao.deleteWaterLog(log)
    }

    suspend fun deleteWaterLogById(id: Int) {
        goutDao.deleteWaterLogById(id)
    }
}
