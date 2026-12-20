package com.example.analyzer

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.AnalyzedFileType
import com.example.data.model.CompatibilityStatus
import com.example.data.model.ParserStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream

class PreloaderBinaryParser : BinaryParser {
    override val parserId: String = "mtk_preloader_phase1_metadata"
    override val supportedType: AnalyzedFileType = AnalyzedFileType.PRELOADER_BIN

    override fun canParse(fileName: String, headerBytes: ByteArray): Boolean {
        val lower = fileName.lowercase()
        if (lower.endsWith(".bin") || lower.contains("preloader")) return true
        return headerBytes.size >= 3 &&
            headerBytes[0] == 0x4D.toByte() &&
            headerBytes[1] == 0x4D.toByte() &&
            headerBytes[2] == 0x4D.toByte()
    }

    override fun inspect(
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        sha256Checksum: String,
        headerBytes: ByteArray,
        sampleContent: ByteArray?
    ): FileInspectionResult {
        val hasMmmMagic = headerBytes.size >= 3 &&
            headerBytes[0] == 0x4D.toByte() &&
            headerBytes[1] == 0x4D.toByte() &&
            headerBytes[2] == 0x4D.toByte()

        val hasFileInfoAscii = sampleContent?.let { bytes ->
            val ascii = String(bytes, Charsets.ISO_8859_1)
            ascii.contains("FILE_INFO")
        } ?: false

        val signature = when {
            hasMmmMagic && hasFileInfoAscii -> "Literal MTK 'MMM' + 'FILE_INFO' header bytes found"
            hasMmmMagic -> "Literal MTK 'MMM' header bytes (0x4D 4D 4D) found"
            else -> "Raw binary file (no known header magic matched)"
        }

        val entries = mutableListOf(
            "File Name" to fileName,
            "File Size" to "$fileSizeBytes bytes",
            "MIME Type" to mimeType.ifBlank { "application/octet-stream" },
            "Header Magic" to if (hasMmmMagic) "MMM (0x4D 4D 4D)" else "Not detected",
            "FILE_INFO Marker" to if (hasFileInfoAscii) "Present in inspected sample" else "Not found in first 64 KB",
            "Parser Module" to "Phase 1 Metadata Inspector",
            "EMI / CID Extraction" to "Deferred to Phase 2 Binary Parser"
        )

        return FileInspectionResult(
            fileName = fileName,
            fileType = AnalyzedFileType.PRELOADER_BIN,
            fileSizeBytes = fileSizeBytes,
            mimeType = mimeType.ifBlank { "application/octet-stream" },
            sha256Checksum = sha256Checksum,
            headerHexPreview = headerBytes.toHexPreview(32),
            detectedSignature = signature,
            parserStatus = ParserStatus.AWAITING_PARSER_MODULE,
            compatibilityStatus = CompatibilityStatus.INSUFFICIENT_DATA,
            metadataEntries = entries,
            parserNotes = "Only real file metadata, SHA-256 digest, and header bytes were inspected. " +
                "No EMI DRAM timings, CID lists, or IC compatibility verdicts were fabricated."
        )
    }
}

class ScatterTextParser : BinaryParser {
    override val parserId: String = "mtk_scatter_phase1_metadata"
    override val supportedType: AnalyzedFileType = AnalyzedFileType.SCATTER_TXT

    override fun canParse(fileName: String, headerBytes: ByteArray): Boolean {
        val lower = fileName.lowercase()
        return lower.endsWith(".txt") || lower.contains("scatter")
    }

    override fun inspect(
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        sha256Checksum: String,
        headerBytes: ByteArray,
        sampleContent: ByteArray?
    ): FileInspectionResult {
        val text = sampleContent?.toString(Charsets.UTF_8).orEmpty()
        val lines = text.lineSequence().toList()
        val platformLine = lines.firstOrNull { it.trim().startsWith("platform:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()
        val projectLine = lines.firstOrNull { it.trim().startsWith("project:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()
        val storageLine = lines.firstOrNull { it.trim().startsWith("storage:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()
        val partitionCount = lines.count { it.trim().startsWith("partition_name:", ignoreCase = true) }

        val signature = buildString {
            append("Text file (${lines.size} lines sampled")
            if (partitionCount > 0) append(", $partitionCount partition entries")
            if (!platformLine.isNullOrBlank()) append(", platform=$platformLine")
            append(")")
        }

        val entries = mutableListOf(
            "File Name" to fileName,
            "File Size" to "$fileSizeBytes bytes",
            "Lines Sampled" to "${lines.size}",
            "Detected platform:" to (platformLine ?: "Not present"),
            "Detected project:" to (projectLine ?: "Not present"),
            "Detected storage:" to (storageLine ?: "Not present"),
            "partition_name Count" to "$partitionCount",
            "Parser Module" to "Phase 1 Text Metadata Inspector"
        )

        return FileInspectionResult(
            fileName = fileName,
            fileType = AnalyzedFileType.SCATTER_TXT,
            fileSizeBytes = fileSizeBytes,
            mimeType = mimeType.ifBlank { "text/plain" },
            sha256Checksum = sha256Checksum,
            headerHexPreview = headerBytes.toHexPreview(32),
            detectedSignature = signature,
            parserStatus = ParserStatus.METADATA_INSPECTED,
            compatibilityStatus = CompatibilityStatus.INSUFFICIENT_DATA,
            metadataEntries = entries,
            parserNotes = "Scatter metadata values shown above were read literally from the selected text file. " +
                "Full partition map & storage IC cross-matching require Phase 2 parser + schematic evidence."
        )
    }
}

class FirmwareZipParser(
    private val context: Context? = null,
    private val sourceUri: Uri? = null
) : BinaryParser {
    override val parserId: String = "firmware_zip_phase1_metadata"
    override val supportedType: AnalyzedFileType = AnalyzedFileType.FIRMWARE_ZIP

    override fun canParse(fileName: String, headerBytes: ByteArray): Boolean {
        if (fileName.lowercase().endsWith(".zip")) return true
        return headerBytes.size >= 4 &&
            headerBytes[0] == 0x50.toByte() &&
            headerBytes[1] == 0x4B.toByte() &&
            headerBytes[2] == 0x03.toByte() &&
            headerBytes[3] == 0x04.toByte()
    }

    override fun inspect(
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        sha256Checksum: String,
        headerBytes: ByteArray,
        sampleContent: ByteArray?
    ): FileInspectionResult {
        val isPkZip = headerBytes.size >= 4 &&
            headerBytes[0] == 0x50.toByte() &&
            headerBytes[1] == 0x4B.toByte()

        var entryCount = 0
        var preloaderEntry: String? = null
        var scatterEntry: String? = null
        val sampleEntries = mutableListOf<String>()

        if (isPkZip && context != null && sourceUri != null) {
            try {
                context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    ZipInputStream(stream).use { zis ->
                        var entry = zis.nextEntry
                        val maxInspect = 120
                        while (entry != null && entryCount < maxInspect) {
                            val name = entry.name
                            entryCount++
                            if (sampleEntries.size < 6) sampleEntries.add(name)
                            val lower = name.lowercase()
                            if (preloaderEntry == null && lower.contains("preloader") && lower.endsWith(".bin")) {
                                preloaderEntry = name
                            }
                            if (scatterEntry == null && lower.contains("scatter") && lower.endsWith(".txt")) {
                                scatterEntry = name
                            }
                            zis.closeEntry()
                            entry = zis.nextEntry
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep metadata strictly truthful if archive cannot be enumerated
            }
        }

        val signature = if (isPkZip) {
            "ZIP PK header verified ($entryCount entries scanned)"
        } else {
            "Selected as ZIP, PK magic header not found"
        }

        val entries = mutableListOf(
            "File Name" to fileName,
            "File Size" to "$fileSizeBytes bytes",
            "PK Zip Magic" to if (isPkZip) "Present (0x50 4B)" else "Missing",
            "Entries Scanned" to "$entryCount (capped at 120)",
            "Preloader Entry" to (preloaderEntry ?: "Not found in scanned entries"),
            "Scatter Entry" to (scatterEntry ?: "Not found in scanned entries"),
            "Parser Module" to "Phase 1 Archive Directory Inspector"
        )
        if (sampleEntries.isNotEmpty()) {
            entries.add("First Entries" to sampleEntries.joinToString(", "))
        }

        return FileInspectionResult(
            fileName = fileName,
            fileType = AnalyzedFileType.FIRMWARE_ZIP,
            fileSizeBytes = fileSizeBytes,
            mimeType = mimeType.ifBlank { "application/zip" },
            sha256Checksum = sha256Checksum,
            headerHexPreview = headerBytes.toHexPreview(32),
            detectedSignature = signature,
            parserStatus = ParserStatus.METADATA_INSPECTED,
            compatibilityStatus = CompatibilityStatus.INSUFFICIENT_DATA,
            metadataEntries = entries,
            parserNotes = "ZIP entry headers were listed without extracting payloads. " +
                "No hardware compatibility conclusion is drawn until Phase 2 parses embedded bootloader/firmware images."
        )
    }
}

class FileMetadataInspector(private val context: Context) {

    suspend fun inspectUri(uri: Uri, hintType: AnalyzedFileType? = null): Result<FileInspectionResult> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                var displayName = "imported_file"
                var reportedSize = -1L

                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                                displayName = cursor.getString(nameIdx)
                            }
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                                reportedSize = cursor.getLong(sizeIdx)
                            }
                        }
                    }

                val mimeType = resolver.getType(uri).orEmpty()
                val digest = MessageDigest.getInstance("SHA-256")
                val headerOut = ByteArrayOutputStream()
                val sampleOut = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var totalBytes = 0L
                val maxSampleBytes = 64 * 1024

                resolver.openInputStream(uri)?.use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        digest.update(buffer, 0, read)
                        if (headerOut.size() < 64) {
                            val take = minOf(read, 64 - headerOut.size())
                            headerOut.write(buffer, 0, take)
                        }
                        if (sampleOut.size() < maxSampleBytes) {
                            val take = minOf(read, maxSampleBytes - sampleOut.size())
                            sampleOut.write(buffer, 0, take)
                        }
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Unable to open selected file stream."))

                val finalSize = if (totalBytes > 0L || reportedSize < 0L) totalBytes else reportedSize
                val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
                val headerBytes = headerOut.toByteArray()
                val sampleBytes = sampleOut.toByteArray()

                val parsers = listOf(
                    FirmwareZipParser(context = context, sourceUri = uri),
                    ScatterTextParser(),
                    PreloaderBinaryParser()
                )

                val selectedParser = when (hintType) {
                    AnalyzedFileType.FIRMWARE_ZIP -> parsers[0]
                    AnalyzedFileType.SCATTER_TXT -> parsers[1]
                    AnalyzedFileType.PRELOADER_BIN -> parsers[2]
                    null -> parsers.firstOrNull { it.canParse(displayName, headerBytes) } ?: parsers[2]
                }

                Result.success(
                    selectedParser.inspect(
                        fileName = displayName,
                        mimeType = mimeType,
                        fileSizeBytes = finalSize,
                        sha256Checksum = sha256,
                        headerBytes = headerBytes,
                        sampleContent = sampleBytes
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
