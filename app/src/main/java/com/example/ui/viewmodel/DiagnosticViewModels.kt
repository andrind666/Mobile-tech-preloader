package com.example.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.analyzer.FileInspectionResult
import com.example.analyzer.FileMetadataInspector
import com.example.data.local.AnalysisHistoryEntity
import com.example.data.local.ChipsetEntity
import com.example.data.local.CompatibilityRecordEntity
import com.example.data.local.DatasheetEntity
import com.example.data.local.DeviceConfigEntity
import com.example.data.local.EmmcIcEntity
import com.example.data.local.RamIcEntity
import com.example.data.local.UfsIcEntity
import com.example.data.local.UpgradeRecommendationEntity
import com.example.data.model.AnalyzedFileType
import com.example.data.model.CompatibilityStatus
import com.example.data.model.FirestoreAnalysisRecord
import com.example.data.model.FirestoreCompatibilityNote
import com.example.data.model.FirestoreDatasheetBookmark
import com.example.data.model.UiState
import com.example.data.remote.CloudSyncRepository
import com.example.data.repository.HardwareRepository
import com.example.network.NetworkMonitor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class DashboardSummary(
    val chipsetCount: Int = 0,
    val emmcCount: Int = 0,
    val ufsCount: Int = 0,
    val ramCount: Int = 0,
    val compatibilityCount: Int = 0,
    val historyCount: Int = 0,
    val datasheetCount: Int = 0,
    val deviceCount: Int = 0,
    val verifiedCount: Int = 0
)

data class GlobalSearchMatch(
    val title: String,
    val subtitle: String,
    val categoryLabel: String,
    val targetRoute: String
)

class MobileIcMasterViewModel(
    private val hardwareRepository: HardwareRepository,
    private val cloudSyncRepository: CloudSyncRepository,
    private val networkMonitor: NetworkMonitor,
    private val metadataInspector: FileMetadataInspector,
    val currentUserId: String
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val storageBucketName: String = hardwareRepository.storageSource.bucketName
    val storageConfigured: Boolean = hardwareRepository.storageSource.storageConfigured

    val chipsets: StateFlow<List<ChipsetEntity>> = hardwareRepository.chipsets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val emmcIcs: StateFlow<List<EmmcIcEntity>> = hardwareRepository.emmcIcs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val ufsIcs: StateFlow<List<UfsIcEntity>> = hardwareRepository.ufsIcs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val ramIcs: StateFlow<List<RamIcEntity>> = hardwareRepository.ramIcs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val deviceConfigs: StateFlow<List<DeviceConfigEntity>> = hardwareRepository.deviceConfigs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val compatibilityRecords: StateFlow<UiState<List<CompatibilityRecordEntity>>> =
        hardwareRepository.allCompatibilityRecords
            .map<List<CompatibilityRecordEntity>, UiState<List<CompatibilityRecordEntity>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.message ?: "Failed to load compatibility records"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val upgradeRecommendations: StateFlow<UiState<List<UpgradeRecommendationEntity>>> =
        hardwareRepository.upgradeRecommendations
            .map<List<UpgradeRecommendationEntity>, UiState<List<UpgradeRecommendationEntity>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.message ?: "Failed to load upgrade recommendations"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val datasheets: StateFlow<UiState<List<DatasheetEntity>>> =
        hardwareRepository.datasheets
            .map<List<DatasheetEntity>, UiState<List<DatasheetEntity>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.message ?: "Failed to load datasheet catalog"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val localHistory: StateFlow<UiState<List<AnalysisHistoryEntity>>> =
        hardwareRepository.analysisHistory
            .map<List<AnalysisHistoryEntity>, UiState<List<AnalysisHistoryEntity>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.message ?: "Failed to load analysis history"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    // Two-tier Firestore stream error unwrapping per architecture invariants.
    val cloudAnalyses: StateFlow<UiState<List<FirestoreAnalysisRecord>>> =
        cloudSyncRepository.observeAnalyses(currentUserId)
            .map<List<FirestoreAnalysisRecord>, UiState<List<FirestoreAnalysisRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing cloud analyses", rootError)
                emit(UiState.Error(rootError.message ?: "Cloud analyses unavailable"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val cloudBookmarks: StateFlow<UiState<List<FirestoreDatasheetBookmark>>> =
        cloudSyncRepository.observeBookmarks(currentUserId)
            .map<List<FirestoreDatasheetBookmark>, UiState<List<FirestoreDatasheetBookmark>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing bookmarks", rootError)
                emit(UiState.Error(rootError.message ?: "Cloud bookmarks unavailable"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val cloudNotes: StateFlow<UiState<List<FirestoreCompatibilityNote>>> =
        cloudSyncRepository.observeCompatibilityNotes(currentUserId)
            .map<List<FirestoreCompatibilityNote>, UiState<List<FirestoreCompatibilityNote>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing compatibility notes", rootError)
                emit(UiState.Error(rootError.message ?: "Cloud notes unavailable"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        chipsets,
        emmcIcs,
        ufsIcs,
        ramIcs,
        hardwareRepository.allCompatibilityRecords,
        hardwareRepository.analysisHistory,
        hardwareRepository.datasheets,
        deviceConfigs
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val cs = arr[0] as List<ChipsetEntity>
        @Suppress("UNCHECKED_CAST")
        val emmc = arr[1] as List<EmmcIcEntity>
        @Suppress("UNCHECKED_CAST")
        val ufs = arr[2] as List<UfsIcEntity>
        @Suppress("UNCHECKED_CAST")
        val ram = arr[3] as List<RamIcEntity>
        @Suppress("UNCHECKED_CAST")
        val comp = arr[4] as List<CompatibilityRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val hist = arr[5] as List<AnalysisHistoryEntity>
        @Suppress("UNCHECKED_CAST")
        val ds = arr[6] as List<DatasheetEntity>
        @Suppress("UNCHECKED_CAST")
        val devs = arr[7] as List<DeviceConfigEntity>
        DashboardSummary(
            chipsetCount = cs.size,
            emmcCount = emmc.size,
            ufsCount = ufs.size,
            ramCount = ram.size,
            compatibilityCount = comp.size,
            historyCount = hist.size,
            datasheetCount = ds.size,
            deviceCount = devs.size,
            verifiedCount = comp.count { it.status == CompatibilityStatus.VERIFIED_COMPATIBLE.name }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), DashboardSummary())

    private val _analyzerState = MutableStateFlow<UiState<FileInspectionResult?>>(UiState.Success(null))
    val analyzerState: StateFlow<UiState<FileInspectionResult?>> = _analyzerState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun inspectSelectedFile(uri: Uri, hintType: AnalyzedFileType?) {
        viewModelScope.launch {
            _analyzerState.value = UiState.Loading
            val result = metadataInspector.inspectUri(uri, hintType)
            result.fold(
                onSuccess = { inspection ->
                    _analyzerState.value = UiState.Success(inspection)
                },
                onFailure = { error ->
                    _analyzerState.value = UiState.Error(
                        error.localizedMessage ?: "Failed to read file metadata."
                    )
                }
            )
        }
    }

    fun clearAnalyzerResult() {
        _analyzerState.value = UiState.Success(null)
    }

    fun saveInspectionToHistory(result: FileInspectionResult, technicianNotes: String) {
        viewModelScope.launch {
            val entity = AnalysisHistoryEntity(
                id = "anl_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                fileName = result.fileName,
                fileType = result.fileType.name,
                fileSizeBytes = result.fileSizeBytes,
                sha256Checksum = result.sha256Checksum,
                mimeType = result.mimeType,
                headerHexPreview = result.headerHexPreview,
                detectedSignature = result.detectedSignature,
                parserStatus = result.parserStatus.name,
                compatibilityStatus = result.compatibilityStatus.name,
                notes = technicianNotes.trim(),
                analyzedAtMillis = System.currentTimeMillis(),
                syncedToCloud = false
            )
            hardwareRepository.saveAnalysis(entity)
            if (isOnline.value) {
                val uploadRes = cloudSyncRepository.uploadAnalysis(entity)
                if (uploadRes.isSuccess) {
                    hardwareRepository.markAnalysisSynced(entity.id, true)
                    _statusBanner.value = "Saved offline & synced to cloud."
                } else {
                    _statusBanner.value = "Saved locally. Cloud sync pending (${uploadRes.exceptionOrNull()?.localizedMessage ?: "retry later"})."
                }
            } else {
                _statusBanner.value = "Saved offline to Room database."
            }
        }
    }

    fun syncPendingHistory() {
        viewModelScope.launch {
            if (!isOnline.value) {
                _statusBanner.value = "Device is offline. Connect to sync with Firestore."
                return@launch
            }
            val current = (localHistory.value as? UiState.Success)?.data ?: return@launch
            val unsynced = current.filter { !it.syncedToCloud }
            if (unsynced.isEmpty()) {
                _statusBanner.value = "All local analyses are already synced."
                return@launch
            }
            _isSyncing.value = true
            var ok = 0
            unsynced.forEach { entity ->
                if (cloudSyncRepository.uploadAnalysis(entity).isSuccess) {
                    hardwareRepository.markAnalysisSynced(entity.id, true)
                    ok++
                }
            }
            _isSyncing.value = false
            _statusBanner.value = "Synced $ok of ${unsynced.size} analysis record(s)."
        }
    }

    fun deleteAnalysis(entity: AnalysisHistoryEntity) {
        viewModelScope.launch {
            hardwareRepository.deleteAnalysis(entity.id)
            if (entity.syncedToCloud && isOnline.value) {
                cloudSyncRepository.deleteAnalysis(entity.id)
            }
            _statusBanner.value = "Removed ${entity.fileName} from history."
        }
    }

    fun updateAnalysisNotes(entity: AnalysisHistoryEntity, newNotes: String) {
        viewModelScope.launch {
            hardwareRepository.updateAnalysisNotes(entity.id, newNotes.trim())
            if (entity.syncedToCloud && isOnline.value) {
                cloudSyncRepository.updateAnalysisNotes(entity.id, newNotes.trim())
            }
            _statusBanner.value = "Analysis notes updated."
        }
    }

    fun toggleDatasheetBookmark(datasheet: DatasheetEntity) {
        viewModelScope.launch {
            val target = !datasheet.bookmarked
            hardwareRepository.setDatasheetBookmarked(datasheet.id, target)
            if (isOnline.value) {
                val res = cloudSyncRepository.setBookmark(
                    datasheetId = datasheet.id,
                    partNumber = datasheet.partNumber,
                    category = datasheet.category,
                    bookmarked = target
                )
                _statusBanner.value = when {
                    res.isSuccess && target -> "Bookmarked ${datasheet.partNumber} & synced."
                    res.isSuccess && !target -> "Removed bookmark for ${datasheet.partNumber}."
                    else -> "Bookmark updated locally (cloud sync failed)."
                }
            } else {
                _statusBanner.value = if (target) {
                    "Bookmarked ${datasheet.partNumber} offline."
                } else {
                    "Removed bookmark offline."
                }
            }
        }
    }

    fun saveCompatibilityNote(
        record: CompatibilityRecordEntity,
        deviceModel: String,
        status: CompatibilityStatus,
        evidenceSummary: String
    ) {
        viewModelScope.launch {
            if (evidenceSummary.isBlank()) {
                _statusBanner.value = "Please enter concrete evidence before saving a note."
                return@launch
            }
            if (!isOnline.value) {
                _statusBanner.value = "Connect online to save a cloud-backed field note."
                return@launch
            }
            val res = cloudSyncRepository.addCompatibilityNote(
                recordId = record.id,
                targetIcPart = record.targetIcPart,
                deviceModel = deviceModel.ifBlank { record.testedDeviceModel },
                status = status,
                evidenceSummary = evidenceSummary.trim()
            )
            _statusBanner.value = if (res.isSuccess) {
                "Field evidence note saved to cloud."
            } else {
                "Could not save note: ${res.exceptionOrNull()?.localizedMessage ?: "unknown error"}"
            }
        }
    }

    fun buildStorageUri(path: String): String =
        hardwareRepository.storageSource.buildStorageUri(path)

    fun searchGlobal(query: String): List<GlobalSearchMatch> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val matches = mutableListOf<GlobalSearchMatch>()

        emmcIcs.value.filter {
            it.partNumber.lowercase().contains(q) || it.manufacturer.lowercase().contains(q) || it.packageBga.lowercase().contains(q)
        }.take(4).forEach {
            matches.add(GlobalSearchMatch(it.partNumber, "${it.manufacturer} · ${it.capacityGb}GB · ${it.packageBga}", "eMMC", "emmc_compatibility"))
        }

        ufsIcs.value.filter {
            it.partNumber.lowercase().contains(q) || it.manufacturer.lowercase().contains(q) || it.ufsVersion.lowercase().contains(q)
        }.take(4).forEach {
            matches.add(GlobalSearchMatch(it.partNumber, "${it.manufacturer} · ${it.capacityGb}GB UFS ${it.ufsVersion}", "UFS", "ufs_compatibility"))
        }

        ramIcs.value.filter {
            it.partNumber.lowercase().contains(q) || it.manufacturer.lowercase().contains(q) || it.ramType.lowercase().contains(q)
        }.take(4).forEach {
            matches.add(GlobalSearchMatch(it.partNumber, "${it.manufacturer} · ${it.capacityGb}GB ${it.ramType}", "RAM", "ram_compatibility"))
        }

        chipsets.value.filter {
            it.name.lowercase().contains(q) || it.id.lowercase().contains(q) || it.vendor.lowercase().contains(q)
        }.take(4).forEach {
            matches.add(GlobalSearchMatch(it.name, "${it.vendor} · ${it.supportedStorage}", "Chipset", "ic_database"))
        }

        deviceConfigs.value.filter {
            it.modelName.lowercase().contains(q) || it.brand.lowercase().contains(q) || it.boardCode.lowercase().contains(q)
        }.take(4).forEach {
            matches.add(GlobalSearchMatch(it.modelName, "${it.boardCode} · ${it.originalStoragePart}", "Device", "ic_upgrade_finder"))
        }

        return matches.take(10)
    }

    private companion object {
        const val TAG = "MobileIcMasterVM"
        const val STOP_TIMEOUT = 5000L
    }
}
