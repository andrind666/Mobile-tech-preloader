package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreAnalysisRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fileName: String = "",
    val fileType: String = AnalyzedFileType.PRELOADER_BIN.name,
    val fileSizeBytes: Long = 0L,
    val sha256Checksum: String = "",
    val mimeType: String = "",
    val headerHexPreview: String = "",
    val detectedSignature: String = "",
    val parserStatus: String = ParserStatus.METADATA_INSPECTED.name,
    val compatibilityStatus: String = CompatibilityStatus.INSUFFICIENT_DATA.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreDatasheetBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val datasheetId: String = "",
    val partNumber: String = "",
    val category: String = IcCategory.EMMC.name,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCompatibilityNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recordId: String = "",
    val targetIcPart: String = "",
    val deviceModel: String = "",
    val status: String = CompatibilityStatus.INSUFFICIENT_DATA.name,
    val evidenceSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
