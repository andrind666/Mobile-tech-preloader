package com.example.analyzer

import com.example.data.model.AnalyzedFileType
import com.example.data.model.CompatibilityStatus
import com.example.data.model.ParserStatus

/**
 * Result of real metadata inspection for an imported firmware/preloader/scatter file.
 * Hardware compatibility results are never fabricated in Phase 1.
 */
data class FileInspectionResult(
    val fileName: String,
    val fileType: AnalyzedFileType,
    val fileSizeBytes: Long,
    val mimeType: String,
    val sha256Checksum: String,
    val headerHexPreview: String,
    val detectedSignature: String,
    val parserStatus: ParserStatus,
    val compatibilityStatus: CompatibilityStatus,
    val metadataEntries: List<Pair<String, String>>,
    val parserNotes: String
)

/**
 * Modular parser contract for Phase 2 deep binary analysis modules.
 */
interface BinaryParser {
    val parserId: String
    val supportedType: AnalyzedFileType

    fun canParse(fileName: String, headerBytes: ByteArray): Boolean

    fun inspect(
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        sha256Checksum: String,
        headerBytes: ByteArray,
        sampleContent: ByteArray?
    ): FileInspectionResult
}

internal fun ByteArray.toHexPreview(maxBytes: Int = 32): String {
    if (isEmpty()) return "(empty)"
    val count = minOf(size, maxBytes)
    return (0 until count).joinToString(" ") { "%02X".format(this[it]) }
}
