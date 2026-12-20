package com.example.data.model

enum class CompatibilityStatus(val displayLabel: String, val shortLabel: String) {
    VERIFIED_COMPATIBLE("VERIFIED COMPATIBLE", "VERIFIED"),
    POTENTIALLY_COMPATIBLE("POTENTIALLY COMPATIBLE", "POTENTIAL"),
    NOT_COMPATIBLE("NOT COMPATIBLE", "INCOMPATIBLE"),
    INSUFFICIENT_DATA("INSUFFICIENT DATA", "INSUFFICIENT");

    companion object {
        fun fromRaw(raw: String?): CompatibilityStatus =
            entries.firstOrNull { it.name == raw } ?: INSUFFICIENT_DATA
    }
}

enum class IcCategory(val displayLabel: String) {
    EMMC("eMMC"),
    UFS("UFS"),
    RAM("LPDDR RAM"),
    CHIPSET("Chipset");

    companion object {
        fun fromRaw(raw: String?): IcCategory =
            entries.firstOrNull { it.name == raw } ?: EMMC
    }
}

enum class AnalyzedFileType(val displayLabel: String, val extensions: List<String>) {
    PRELOADER_BIN("preloader.bin", listOf("bin")),
    SCATTER_TXT("scatter.txt", listOf("txt")),
    FIRMWARE_ZIP("Firmware ZIP", listOf("zip"));

    companion object {
        fun fromRaw(raw: String?): AnalyzedFileType =
            entries.firstOrNull { it.name == raw } ?: PRELOADER_BIN
    }
}

enum class ParserStatus(val displayLabel: String) {
    METADATA_INSPECTED("Metadata Inspected"),
    AWAITING_PARSER_MODULE("Awaiting Phase 2 Parser");

    companion object {
        fun fromRaw(raw: String?): ParserStatus =
            entries.firstOrNull { it.name == raw } ?: METADATA_INSPECTED
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
