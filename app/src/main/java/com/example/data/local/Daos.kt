package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChipsetDao {
    @Query("SELECT * FROM chipsets ORDER BY vendor, name")
    fun observeAll(): Flow<List<ChipsetEntity>>

    @Query("SELECT COUNT(*) FROM chipsets")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ChipsetEntity>)
}

@Dao
interface EmmcIcDao {
    @Query("SELECT * FROM emmc_ics ORDER BY manufacturer, capacityGb")
    fun observeAll(): Flow<List<EmmcIcEntity>>

    @Query("SELECT * FROM emmc_ics WHERE partNumber LIKE '%' || :query || '%' OR manufacturer LIKE '%' || :query || '%' OR packageBga LIKE '%' || :query || '%' ORDER BY manufacturer, capacityGb")
    fun search(query: String): Flow<List<EmmcIcEntity>>

    @Query("SELECT COUNT(*) FROM emmc_ics")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EmmcIcEntity>)
}

@Dao
interface UfsIcDao {
    @Query("SELECT * FROM ufs_ics ORDER BY manufacturer, capacityGb")
    fun observeAll(): Flow<List<UfsIcEntity>>

    @Query("SELECT * FROM ufs_ics WHERE partNumber LIKE '%' || :query || '%' OR manufacturer LIKE '%' || :query || '%' OR ufsVersion LIKE '%' || :query || '%' ORDER BY manufacturer, capacityGb")
    fun search(query: String): Flow<List<UfsIcEntity>>

    @Query("SELECT COUNT(*) FROM ufs_ics")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<UfsIcEntity>)
}

@Dao
interface RamIcDao {
    @Query("SELECT * FROM ram_ics ORDER BY manufacturer, capacityGb")
    fun observeAll(): Flow<List<RamIcEntity>>

    @Query("SELECT * FROM ram_ics WHERE partNumber LIKE '%' || :query || '%' OR manufacturer LIKE '%' || :query || '%' OR ramType LIKE '%' || :query || '%' ORDER BY manufacturer, capacityGb")
    fun search(query: String): Flow<List<RamIcEntity>>

    @Query("SELECT COUNT(*) FROM ram_ics")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RamIcEntity>)
}

@Dao
interface CompatibilityDao {
    @Query("SELECT * FROM compatibility_records WHERE category = :category ORDER BY CASE status WHEN 'VERIFIED_COMPATIBLE' THEN 0 WHEN 'POTENTIALLY_COMPATIBLE' THEN 1 WHEN 'INSUFFICIENT_DATA' THEN 2 ELSE 3 END, targetIcPart")
    fun observeByCategory(category: String): Flow<List<CompatibilityRecordEntity>>

    @Query("SELECT * FROM compatibility_records ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<CompatibilityRecordEntity>>

    @Query("SELECT COUNT(*) FROM compatibility_records")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CompatibilityRecordEntity>)
}

@Dao
interface DeviceConfigDao {
    @Query("SELECT * FROM device_configs ORDER BY brand, modelName")
    fun observeAll(): Flow<List<DeviceConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DeviceConfigEntity>)
}

@Dao
interface UpgradeRecommendationDao {
    @Query("SELECT * FROM upgrade_recommendations ORDER BY CASE status WHEN 'VERIFIED_COMPATIBLE' THEN 0 WHEN 'POTENTIALLY_COMPATIBLE' THEN 1 WHEN 'INSUFFICIENT_DATA' THEN 2 ELSE 3 END, targetCapacityGb DESC")
    fun observeAll(): Flow<List<UpgradeRecommendationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<UpgradeRecommendationEntity>)
}

@Dao
interface DatasheetDao {
    @Query("SELECT * FROM datasheets ORDER BY category, partNumber")
    fun observeAll(): Flow<List<DatasheetEntity>>

    @Query("UPDATE datasheets SET bookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DatasheetEntity>)
}

@Dao
interface AnalysisHistoryDao {
    @Query("SELECT * FROM analysis_history ORDER BY analyzedAtMillis DESC")
    fun observeAll(): Flow<List<AnalysisHistoryEntity>>

    @Query("SELECT COUNT(*) FROM analysis_history")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AnalysisHistoryEntity)

    @Query("UPDATE analysis_history SET syncedToCloud = :synced WHERE id = :id")
    suspend fun markSynced(id: String, synced: Boolean)

    @Query("UPDATE analysis_history SET notes = :notes WHERE id = :id")
    suspend fun updateNotes(id: String, notes: String)

    @Query("DELETE FROM analysis_history WHERE id = :id")
    suspend fun deleteById(id: String)
}
