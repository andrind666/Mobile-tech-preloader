package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "chipsets")
data class ChipsetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val vendor: String,
    val family: String,
    val processNode: String,
    val supportedStorage: String,
    val supportedRam: String,
    val maxClockMhz: Int,
    val bootProtocol: String,
    val notes: String
)

@Entity(tableName = "emmc_ics")
data class EmmcIcEntity(
    @PrimaryKey val partNumber: String,
    val manufacturer: String,
    val capacityGb: Int,
    val emmcVersion: String,
    val packageBga: String,
    val interfaceWidth: String,
    val vccVoltage: String,
    val vccqVoltage: String,
    val hs400Support: Boolean,
    val rpmbSizeKb: Int,
    val cidPrefix: String,
    val notes: String
)

@Entity(tableName = "ufs_ics")
data class UfsIcEntity(
    @PrimaryKey val partNumber: String,
    val manufacturer: String,
    val capacityGb: Int,
    val ufsVersion: String,
    val packageBga: String,
    val laneConfig: String,
    val vccVoltage: String,
    val vccqVoltage: String,
    val vccq2Voltage: String,
    val maxSeqReadMbps: Int,
    val notes: String
)

@Entity(tableName = "ram_ics")
data class RamIcEntity(
    @PrimaryKey val partNumber: String,
    val manufacturer: String,
    val capacityGb: Int,
    val ramType: String,
    val packageBga: String,
    val dataRateMbps: Int,
    val busWidthBits: Int,
    val vdd1Voltage: String,
    val vdd2Voltage: String,
    val vddqVoltage: String,
    val rankConfig: String,
    val notes: String
)

@Entity(
    tableName = "compatibility_records",
    indices = [Index("category"), Index("sourceIcPart"), Index("targetIcPart"), Index("chipsetId")]
)
data class CompatibilityRecordEntity(
    @PrimaryKey val id: String,
    val sourceIcPart: String,
    val targetIcPart: String,
    val chipsetId: String,
    val category: String,
    val status: String,
    val evidenceSummary: String,
    val verificationBasis: String,
    val sourceReference: String,
    val testedDeviceModel: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "device_configs")
data class DeviceConfigEntity(
    @PrimaryKey val id: String,
    val brand: String,
    val modelName: String,
    val boardCode: String,
    val chipsetId: String,
    val originalStoragePart: String,
    val originalRamPart: String,
    val storageType: String,
    val ramType: String,
    val preloaderSignature: String,
    val notes: String
)

@Entity(
    tableName = "upgrade_recommendations",
    indices = [Index("deviceConfigId"), Index("category")]
)
data class UpgradeRecommendationEntity(
    @PrimaryKey val id: String,
    val deviceConfigId: String,
    val deviceLabel: String,
    val originalPart: String,
    val recommendedPart: String,
    val targetCapacityGb: Int,
    val category: String,
    val status: String,
    val prerequisites: String,
    val riskLevel: String,
    val evidenceNotes: String
)

@Entity(tableName = "datasheets")
data class DatasheetEntity(
    @PrimaryKey val id: String,
    val partNumber: String,
    val title: String,
    val manufacturer: String,
    val category: String,
    val packageBga: String,
    val storageBucketPath: String,
    val revision: String,
    val fileSizeLabel: String,
    val summary: String,
    val bookmarked: Boolean = false
)

@Entity(tableName = "analysis_history")
data class AnalysisHistoryEntity(
    @PrimaryKey val id: String,
    val fileName: String,
    val fileType: String,
    val fileSizeBytes: Long,
    val sha256Checksum: String,
    val mimeType: String,
    val headerHexPreview: String,
    val detectedSignature: String,
    val parserStatus: String,
    val compatibilityStatus: String,
    val notes: String,
    val analyzedAtMillis: Long,
    val syncedToCloud: Boolean = false
)
