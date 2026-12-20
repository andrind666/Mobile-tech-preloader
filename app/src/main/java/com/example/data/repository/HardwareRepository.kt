package com.example.data.repository

import com.example.data.local.AnalysisHistoryEntity
import com.example.data.local.AppDatabase
import com.example.data.local.ChipsetEntity
import com.example.data.local.CompatibilityRecordEntity
import com.example.data.local.DatabaseSeeder
import com.example.data.local.DatasheetEntity
import com.example.data.local.DeviceConfigEntity
import com.example.data.local.EmmcIcEntity
import com.example.data.local.RamIcEntity
import com.example.data.local.UfsIcEntity
import com.example.data.local.UpgradeRecommendationEntity
import com.example.data.remote.DatasheetStorageSource
import com.example.data.remote.PendingFirebaseStorageSource
import kotlinx.coroutines.flow.Flow

class HardwareRepository(
    private val db: AppDatabase,
    val storageSource: DatasheetStorageSource = PendingFirebaseStorageSource()
) {
    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfNeeded(db)
    }

    val chipsets: Flow<List<ChipsetEntity>> = db.chipsetDao().observeAll()
    val emmcIcs: Flow<List<EmmcIcEntity>> = db.emmcIcDao().observeAll()
    val ufsIcs: Flow<List<UfsIcEntity>> = db.ufsIcDao().observeAll()
    val ramIcs: Flow<List<RamIcEntity>> = db.ramIcDao().observeAll()
    val allCompatibilityRecords: Flow<List<CompatibilityRecordEntity>> = db.compatibilityDao().observeAll()
    val deviceConfigs: Flow<List<DeviceConfigEntity>> = db.deviceConfigDao().observeAll()
    val upgradeRecommendations: Flow<List<UpgradeRecommendationEntity>> = db.upgradeRecommendationDao().observeAll()
    val datasheets: Flow<List<DatasheetEntity>> = db.datasheetDao().observeAll()
    val analysisHistory: Flow<List<AnalysisHistoryEntity>> = db.analysisHistoryDao().observeAll()

    fun observeCompatibilityByCategory(category: String): Flow<List<CompatibilityRecordEntity>> =
        db.compatibilityDao().observeByCategory(category)

    suspend fun saveAnalysis(entity: AnalysisHistoryEntity) {
        db.analysisHistoryDao().insert(entity)
    }

    suspend fun markAnalysisSynced(id: String, synced: Boolean) {
        db.analysisHistoryDao().markSynced(id, synced)
    }

    suspend fun updateAnalysisNotes(id: String, notes: String) {
        db.analysisHistoryDao().updateNotes(id, notes)
    }

    suspend fun deleteAnalysis(id: String) {
        db.analysisHistoryDao().deleteById(id)
    }

    suspend fun setDatasheetBookmarked(id: String, bookmarked: Boolean) {
        db.datasheetDao().setBookmarked(id, bookmarked)
    }
}
