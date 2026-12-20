package com.example.data.local

import kotlinx.coroutines.flow.first

/**
 * Seeds baseline offline hardware reference data into Room once on first launch.
 * Every compatibility verdict is explicitly evidence-based; no IC is marked compatible
 * solely due to capacity or manufacturer match.
 */
object DatabaseSeeder {

    suspend fun seedIfNeeded(db: AppDatabase) {
        if (db.chipsetDao().observeCount().first() > 0) return

        val now = 1766000000000L

        db.chipsetDao().insertAll(
            listOf(
                ChipsetEntity(
                    id = "mt6765",
                    name = "Helio P35 / G35 (MT6765)",
                    vendor = "MediaTek",
                    family = "Helio P/G Series",
                    processNode = "12nm FinFET",
                    supportedStorage = "eMMC 5.1",
                    supportedRam = "LPDDR3 / LPDDR4X",
                    maxClockMhz = 2300,
                    bootProtocol = "MTK Preloader (USB VCOM / BROM)",
                    notes = "Supports eMCP BGA221. Preloader EMI table must match DRAM density and rank timing."
                ),
                ChipsetEntity(
                    id = "mt6768",
                    name = "Helio G85 (MT6768)",
                    vendor = "MediaTek",
                    family = "Helio G Series",
                    processNode = "12nm FinFET",
                    supportedStorage = "eMMC 5.1",
                    supportedRam = "LPDDR4X",
                    maxClockMhz = 2000,
                    bootProtocol = "MTK Preloader (EMI v4)",
                    notes = "Requires matched LPDDR4X dual-channel EMI parameters inside preloader.bin."
                ),
                ChipsetEntity(
                    id = "mt6785",
                    name = "Helio G90T / G95 (MT6785)",
                    vendor = "MediaTek",
                    family = "Helio G Series",
                    processNode = "12nm FinFET",
                    supportedStorage = "UFS 2.1",
                    supportedRam = "LPDDR4X",
                    maxClockMhz = 2050,
                    bootProtocol = "MTK Preloader (UFS LU0-LU2)",
                    notes = "Uses discrete UFS 2.1 + PoP LPDDR4X or uMCP254 depending on board revision."
                ),
                ChipsetEntity(
                    id = "mt6877",
                    name = "Dimensity 900 / 1080 (MT6877)",
                    vendor = "MediaTek",
                    family = "Dimensity 5G",
                    processNode = "6nm TSMC",
                    supportedStorage = "UFS 2.2 / UFS 3.1",
                    supportedRam = "LPDDR4X / LPDDR5",
                    maxClockMhz = 2600,
                    bootProtocol = "MTK Preloader (v6 Auth)",
                    notes = "Check board strap and PMIC VDDQ rail before mixing LPDDR4X and LPDDR5 parts."
                ),
                ChipsetEntity(
                    id = "sm6225",
                    name = "Snapdragon 680 (SM6225)",
                    vendor = "Qualcomm",
                    family = "Snapdragon 600",
                    processNode = "6nm",
                    supportedStorage = "UFS 2.2",
                    supportedRam = "LPDDR4X",
                    maxClockMhz = 2400,
                    bootProtocol = "Qualcomm EDL 9008 / Firehose",
                    notes = "Uses uMCP (UFS 2.2 + LPDDR4X) BGA254 on most budget chassis."
                ),
                ChipsetEntity(
                    id = "sm7325",
                    name = "Snapdragon 778G (SM7325)",
                    vendor = "Qualcomm",
                    family = "Snapdragon 700",
                    processNode = "6nm",
                    supportedStorage = "UFS 2.2 / UFS 3.1",
                    supportedRam = "LPDDR5 / LPDDR4X",
                    maxClockMhz = 2400,
                    bootProtocol = "Qualcomm EDL 9008 / XBL",
                    notes = "Verify LUN provisioning descriptors and CDT table before UFS replacement."
                ),
                ChipsetEntity(
                    id = "sm8450",
                    name = "Snapdragon 8 Gen 1 (SM8450)",
                    vendor = "Qualcomm",
                    family = "Snapdragon 8",
                    processNode = "4nm",
                    supportedStorage = "UFS 3.1",
                    supportedRam = "LPDDR5",
                    maxClockMhz = 3000,
                    bootProtocol = "Qualcomm EDL 9008 / XBL",
                    notes = "Strict HS-Gear4 lane integrity and 2.5V/1.2V rail calibration required."
                ),
                ChipsetEntity(
                    id = "t606",
                    name = "Unisoc Tiger T606",
                    vendor = "Unisoc",
                    family = "T-Series",
                    processNode = "12nm",
                    supportedStorage = "eMMC 5.1 / UFS 2.2",
                    supportedRam = "LPDDR4X",
                    maxClockMhz = 1600,
                    bootProtocol = "SPD/Unisoc FDL1/FDL2",
                    notes = "Confirm package footprint (BGA153 vs BGA254 uMCP) per board schematic."
                )
            )
        )

        db.emmcIcDao().insertAll(
            listOf(
                EmmcIcEntity(
                    partNumber = "KMRX1000BM-B614",
                    manufacturer = "Samsung",
                    capacityGb = 32,
                    emmcVersion = "5.1",
                    packageBga = "BGA221 (eMCP)",
                    interfaceWidth = "8-bit DDR",
                    vccVoltage = "2.95V (2.7–3.6V)",
                    vccqVoltage = "1.8V",
                    hs400Support = true,
                    rpmbSizeKb = 4096,
                    cidPrefix = "150100525831424D42",
                    notes = "Paired with 3GB LPDDR3. Common in MT6762/MT6765 platforms."
                ),
                EmmcIcEntity(
                    partNumber = "KMDP6001DA-B425",
                    manufacturer = "Samsung",
                    capacityGb = 64,
                    emmcVersion = "5.1",
                    packageBga = "BGA221 (eMCP)",
                    interfaceWidth = "8-bit DDR",
                    vccVoltage = "2.95V (2.7–3.6V)",
                    vccqVoltage = "1.8V",
                    hs400Support = true,
                    rpmbSizeKb = 16384,
                    cidPrefix = "150100445036444142",
                    notes = "Paired with 4GB LPDDR4X. Verify VDD2=1.1V rail before substituting for LPDDR3 eMCP."
                ),
                EmmcIcEntity(
                    partNumber = "KMQE60013M-B318",
                    manufacturer = "Samsung",
                    capacityGb = 16,
                    emmcVersion = "5.1",
                    packageBga = "BGA221 (eMCP)",
                    interfaceWidth = "8-bit DDR",
                    vccVoltage = "2.95V",
                    vccqVoltage = "1.8V",
                    hs400Support = true,
                    rpmbSizeKb = 4096,
                    cidPrefix = "150100514536334D42",
                    notes = "Legacy 2GB LPDDR3 eMCP. Not drop-in interchangeable with LPDDR4X variants."
                ),
                EmmcIcEntity(
                    partNumber = "H9HP52ACPMMDAR",
                    manufacturer = "SK Hynix",
                    capacityGb = 64,
                    emmcVersion = "5.1",
                    packageBga = "BGA221 (eMCP)",
                    interfaceWidth = "8-bit DDR",
                    vccVoltage = "2.95V",
                    vccqVoltage = "1.8V",
                    hs400Support = true,
                    rpmbSizeKb = 16384,
                    cidPrefix = "90014A484347386134",
                    notes = "64GB + 4GB LPDDR4X eMCP. Requires preloader EMI entry for Hynix die."
                ),
                EmmcIcEntity(
                    partNumber = "KLMAG1JETD-B041",
                    manufacturer = "Samsung",
                    capacityGb = 16,
                    emmcVersion = "5.1",
                    packageBga = "BGA153 (Discrete)",
                    interfaceWidth = "8-bit DDR",
                    vccVoltage = "2.95V",
                    vccqVoltage = "1.8V",
                    hs400Support = true,
                    rpmbSizeKb = 4096,
                    cidPrefix = "150100414A54443452",
                    notes = "Storage-only discrete eMMC. No integrated RAM die."
                ),
                EmmcIcEntity(
                    partNumber = "MT29VZZZAD8DQKSL-046",
                    manufacturer = "Micron",
                    capacityGb = 128,
                    emmcVersion = "5.1",
                    packageBga = "BGA221 (eMCP)",
                    interfaceWidth = "8-bit DDR",
                    vccVoltage = "2.95V",
                    vccqVoltage = "1.8V",
                    hs400Support = true,
                    rpmbSizeKb = 16384,
                    cidPrefix = "13014E53304A394B39",
                    notes = "128GB + 4GB LPDDR4X. Confirm MTK preloader EMI table revision before upgrade."
                )
            )
        )

        db.ufsIcDao().insertAll(
            listOf(
                UfsIcEntity(
                    partNumber = "KLUDG4U1EA-B0C1",
                    manufacturer = "Samsung",
                    capacityGb = 128,
                    ufsVersion = "2.1",
                    packageBga = "BGA153",
                    laneConfig = "2-Lane HS-Gear3",
                    vccVoltage = "2.95V",
                    vccqVoltage = "1.8V",
                    vccq2Voltage = "1.8V",
                    maxSeqReadMbps = 860,
                    notes = "Discrete UFS 2.1. Confirm boot LUN A/B provisioning before solder."
                ),
                UfsIcEntity(
                    partNumber = "KLUEG8UHDB-C2D1",
                    manufacturer = "Samsung",
                    capacityGb = 256,
                    ufsVersion = "3.1",
                    packageBga = "BGA153",
                    laneConfig = "2-Lane HS-Gear4",
                    vccVoltage = "2.5V",
                    vccqVoltage = "1.2V",
                    vccq2Voltage = "1.8V",
                    maxSeqReadMbps = 2100,
                    notes = "Lower VCC (2.5V) and VCCQ (1.2V) than UFS 2.1 — check PMIC rails strictly."
                ),
                UfsIcEntity(
                    partNumber = "HN8T15DEHKX075",
                    manufacturer = "SK Hynix",
                    capacityGb = 256,
                    ufsVersion = "3.1",
                    packageBga = "BGA153",
                    laneConfig = "2-Lane HS-Gear4",
                    vccVoltage = "2.5V",
                    vccqVoltage = "1.2V",
                    vccq2Voltage = "1.8V",
                    maxSeqReadMbps = 2050,
                    notes = "Verify controller descriptor & RefClk (19.2/26/38.4 MHz) match SoC."
                ),
                UfsIcEntity(
                    partNumber = "KM8V9001JM-B813",
                    manufacturer = "Samsung",
                    capacityGb = 128,
                    ufsVersion = "2.2",
                    packageBga = "BGA254 (uMCP)",
                    laneConfig = "2-Lane HS-Gear3",
                    vccVoltage = "2.95V",
                    vccqVoltage = "1.2V",
                    vccq2Voltage = "1.8V",
                    maxSeqReadMbps = 1000,
                    notes = "uMCP with 8GB LPDDR4X. Used widely on SM6225 and MT6789 boards."
                ),
                UfsIcEntity(
                    partNumber = "KM5L9001DM-B424",
                    manufacturer = "Samsung",
                    capacityGb = 128,
                    ufsVersion = "2.2",
                    packageBga = "BGA254 (uMCP)",
                    laneConfig = "2-Lane HS-Gear3",
                    vccVoltage = "2.95V",
                    vccqVoltage = "1.2V",
                    vccq2Voltage = "1.8V",
                    maxSeqReadMbps = 980,
                    notes = "uMCP with 6GB LPDDR4X. Compare ball map & DRAM rank count before swapping."
                ),
                UfsIcEntity(
                    partNumber = "MT256GAXAU4U227Z",
                    manufacturer = "Micron",
                    capacityGb = 256,
                    ufsVersion = "4.0",
                    packageBga = "BGA153",
                    laneConfig = "2-Lane HS-Gear5",
                    vccVoltage = "2.5V",
                    vccqVoltage = "1.2V",
                    vccq2Voltage = "1.8V",
                    maxSeqReadMbps = 4200,
                    notes = "Requires UFS 4.0 host controller and Gear5 signal conditioning."
                )
            )
        )

        db.ramIcDao().insertAll(
            listOf(
                RamIcEntity(
                    partNumber = "K3UHAHA0BM-AGCL",
                    manufacturer = "Samsung",
                    capacityGb = 8,
                    ramType = "LPDDR4X",
                    packageBga = "BGA200 (PoP)",
                    dataRateMbps = 4266,
                    busWidthBits = 32,
                    vdd1Voltage = "1.8V",
                    vdd2Voltage = "1.1V",
                    vddqVoltage = "0.6V",
                    rankConfig = "Dual-Channel 2-Rank",
                    notes = "Low-power 0.6V VDDQ. Must verify PMIC rail before pairing with LPDDR4 (1.1V VDDQ)."
                ),
                RamIcEntity(
                    partNumber = "H9HCNNNBKMMLHR",
                    manufacturer = "SK Hynix",
                    capacityGb = 6,
                    ramType = "LPDDR4X",
                    packageBga = "BGA200 (PoP)",
                    dataRateMbps = 3733,
                    busWidthBits = 32,
                    vdd1Voltage = "1.8V",
                    vdd2Voltage = "1.1V",
                    vddqVoltage = "0.6V",
                    rankConfig = "Dual-Channel 1-Rank",
                    notes = "Verify rank mapping in preloader/CDT training table."
                ),
                RamIcEntity(
                    partNumber = "MT53E1G32D2NP-046",
                    manufacturer = "Micron",
                    capacityGb = 4,
                    ramType = "LPDDR4X",
                    packageBga = "BGA200",
                    dataRateMbps = 4266,
                    busWidthBits = 32,
                    vdd1Voltage = "1.8V",
                    vdd2Voltage = "1.1V",
                    vddqVoltage = "0.6V",
                    rankConfig = "Dual-Channel 1-Rank",
                    notes = "Discrete LPDDR4X. Check ball pitch and ZQ resistor value."
                ),
                RamIcEntity(
                    partNumber = "MT62F1G32D2DS-026",
                    manufacturer = "Micron",
                    capacityGb = 8,
                    ramType = "LPDDR5",
                    packageBga = "BGA315",
                    dataRateMbps = 6400,
                    busWidthBits = 32,
                    vdd1Voltage = "1.8V",
                    vdd2Voltage = "1.05V",
                    vddqVoltage = "0.5V",
                    rankConfig = "2-Rank WCK",
                    notes = "Not electrically compatible with LPDDR4X sockets (VDDQ 0.5V vs 0.6V, BGA315 vs BGA200)."
                ),
                RamIcEntity(
                    partNumber = "K3LK7K70BM-BGCP",
                    manufacturer = "Samsung",
                    capacityGb = 12,
                    ramType = "LPDDR5",
                    packageBga = "BGA315 (PoP)",
                    dataRateMbps = 6400,
                    busWidthBits = 32,
                    vdd1Voltage = "1.8V",
                    vdd2Voltage = "1.05V",
                    vddqVoltage = "0.5V",
                    rankConfig = "Dual-Rank",
                    notes = "High-density PoP DRAM. Requires SoC LPDDR5 controller and matched thermal profile."
                )
            )
        )

        db.deviceConfigDao().insertAll(
            listOf(
                DeviceConfigEntity(
                    id = "dev_redmi9",
                    brand = "Xiaomi",
                    modelName = "Redmi 9 (Lancelot)",
                    boardCode = "M2004J19G",
                    chipsetId = "mt6768",
                    originalStoragePart = "KMDP6001DA-B425",
                    originalRamPart = "Integrated (eMCP 4GB LPDDR4X)",
                    storageType = "eMMC 5.1",
                    ramType = "LPDDR4X",
                    preloaderSignature = "preloader_lancelot.bin",
                    notes = "BGA221 eMCP layout. Requires RPMB clean or ENG preloader during swap."
                ),
                DeviceConfigEntity(
                    id = "dev_a12",
                    brand = "Samsung",
                    modelName = "Galaxy A12 (A125F)",
                    boardCode = "SM-A125F/DS",
                    chipsetId = "mt6765",
                    originalStoragePart = "KMDP6001DA-B425",
                    originalRamPart = "Integrated (eMCP 4GB LPDDR4X)",
                    storageType = "eMMC 5.1",
                    ramType = "LPDDR4X",
                    preloaderSignature = "preloader_a12.bin",
                    notes = "Samsung Knox / RPMB pairing must be accounted for before programming."
                ),
                DeviceConfigEntity(
                    id = "dev_rn11",
                    brand = "Xiaomi",
                    modelName = "Redmi Note 11 (Spes)",
                    boardCode = "2201117TG",
                    chipsetId = "sm6225",
                    originalStoragePart = "KM5L9001DM-B424",
                    originalRamPart = "Integrated (uMCP 6GB LPDDR4X)",
                    storageType = "UFS 2.2",
                    ramType = "LPDDR4X",
                    preloaderSignature = "QFIL / XBL (SM6225)",
                    notes = "BGA254 uMCP layout with dual boot LUNs."
                ),
                DeviceConfigEntity(
                    id = "dev_poco_x5p",
                    brand = "Xiaomi",
                    modelName = "POCO X5 Pro (Redwood)",
                    boardCode = "22101320G",
                    chipsetId = "sm7325",
                    originalStoragePart = "KLUDG4U1EA-B0C1",
                    originalRamPart = "K3UHAHA0BM-AGCL",
                    storageType = "UFS 2.2",
                    ramType = "LPDDR4X",
                    preloaderSignature = "QFIL / XBL (SM7325)",
                    notes = "Discrete BGA153 UFS + separate PoP LPDDR4X."
                )
            )
        )

        db.compatibilityDao().insertAll(
            listOf(
                // eMMC
                CompatibilityRecordEntity(
                    id = "comp_emmc_1",
                    sourceIcPart = "KMDP6001DA-B425",
                    targetIcPart = "H9HP52ACPMMDAR",
                    chipsetId = "mt6768",
                    category = "EMMC",
                    status = "POTENTIALLY_COMPATIBLE",
                    evidenceSummary = "Same BGA221 footprint, VCC/VCCQ (2.95V/1.8V), and 4GB LPDDR4X rail spec. Confirm preloader.bin EMI table lists Hynix CID/DRAM timings before final reflow.",
                    verificationBasis = "Package + Voltage + Interface Version + Pending EMI Table Check",
                    sourceReference = "MT6768 Platform Reference BOM",
                    testedDeviceModel = "Redmi 9 (Lancelot)",
                    updatedAtMillis = now - 86400_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_emmc_2",
                    sourceIcPart = "KMRX1000BM-B614",
                    targetIcPart = "KMDP6001DA-B425",
                    chipsetId = "mt6765",
                    category = "EMMC",
                    status = "NOT_COMPATIBLE",
                    evidenceSummary = "DRAM architecture mismatch: source is LPDDR3 eMCP while target is LPDDR4X eMCP with different VDD2/VDDQ rails and ball assignments.",
                    verificationBasis = "DRAM Generation & Pinout Mismatch",
                    sourceReference = "JEDEC JESD209-3 vs JESD209-4B",
                    testedDeviceModel = "Entry MT6765 LPDDR3 Board",
                    updatedAtMillis = now - 172800_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_emmc_3",
                    sourceIcPart = "KMDP6001DA-B425",
                    targetIcPart = "MT29VZZZAD8DQKSL-046",
                    chipsetId = "mt6768",
                    category = "EMMC",
                    status = "VERIFIED_COMPATIBLE",
                    evidenceSummary = "Matched BGA221 pinout, 2.95V/1.8V eMMC rails, 4GB LPDDR4X rail timings, and verified boot on Redmi 9 after RPMB clean and full ext_csd configuration.",
                    verificationBasis = "Schematic + Voltage + Boot Log + Preloader EMI Match",
                    sourceReference = "Bench Verification Log #408",
                    testedDeviceModel = "Redmi 9 (Lancelot)",
                    updatedAtMillis = now - 43200_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_emmc_4",
                    sourceIcPart = "KLMAG1JETD-B041",
                    targetIcPart = "KMRX1000BM-B614",
                    chipsetId = "mt6765",
                    category = "EMMC",
                    status = "INSUFFICIENT_DATA",
                    evidenceSummary = "BGA153 discrete eMMC cannot replace BGA221 eMCP without board schematic verification for external DRAM routing.",
                    verificationBasis = "Missing Board Schematic & External DRAM Evidence",
                    sourceReference = "Pending Inspection",
                    testedDeviceModel = "Unknown Board Revision",
                    updatedAtMillis = now - 259200_000L
                ),
                // UFS
                CompatibilityRecordEntity(
                    id = "comp_ufs_1",
                    sourceIcPart = "KM5L9001DM-B424",
                    targetIcPart = "KM8V9001JM-B813",
                    chipsetId = "sm6225",
                    category = "UFS",
                    status = "VERIFIED_COMPATIBLE",
                    evidenceSummary = "Identical BGA254 uMCP footprint, UFS 2.2 HS-Gear3, VCC/VCCQ/VCCQ2 (2.95V/1.2V/1.8V), and verified EDL LUN provisioning + boot on SM6225.",
                    verificationBasis = "Ball Map + Rail Spec + LUN Descriptor + Boot Test",
                    sourceReference = "SM6225 Repair Case #219",
                    testedDeviceModel = "Redmi Note 11 (Spes)",
                    updatedAtMillis = now - 60000_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_ufs_2",
                    sourceIcPart = "KLUDG4U1EA-B0C1",
                    targetIcPart = "KLUEG8UHDB-C2D1",
                    chipsetId = "mt6785",
                    category = "UFS",
                    status = "NOT_COMPATIBLE",
                    evidenceSummary = "VCC/VCCQ voltage mismatch (2.95V/1.8V UFS 2.1 host vs 2.5V/1.2V UFS 3.1 chip) and host lacks HS-Gear4 capability.",
                    verificationBasis = "PMIC Voltage Rail & Controller Version Mismatch",
                    sourceReference = "JEDEC JESD220C vs JESD220E",
                    testedDeviceModel = "MT6785 Reference Board",
                    updatedAtMillis = now - 90000_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_ufs_3",
                    sourceIcPart = "KLUEG8UHDB-C2D1",
                    targetIcPart = "HN8T15DEHKX075",
                    chipsetId = "sm8450",
                    category = "UFS",
                    status = "POTENTIALLY_COMPATIBLE",
                    evidenceSummary = "Matching BGA153, UFS 3.1 HS-Gear4, and 2.5V/1.2V/1.8V rails. Verify RefClk frequency strap (19.2MHz vs 26MHz) and controller descriptor parameters.",
                    verificationBasis = "Rail + Version + Pending RefClk Strap Check",
                    sourceReference = "SM8450 Service Manual",
                    testedDeviceModel = "Flagship SM8450 Board",
                    updatedAtMillis = now - 120000_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_ufs_4",
                    sourceIcPart = "KLUEG8UHDB-C2D1",
                    targetIcPart = "MT256GAXAU4U227Z",
                    chipsetId = "sm7325",
                    category = "UFS",
                    status = "INSUFFICIENT_DATA",
                    evidenceSummary = "No verified RefClk / Gear5 backward-negotiation test logs exist for SM7325 host paired with UFS 4.0 silicon.",
                    verificationBasis = "Unverified Host-Device Link Negotiation",
                    sourceReference = "No Bench Log Yet",
                    testedDeviceModel = "SM7325 Platform",
                    updatedAtMillis = now - 150000_000L
                ),
                // RAM
                CompatibilityRecordEntity(
                    id = "comp_ram_1",
                    sourceIcPart = "MT53E1G32D2NP-046",
                    targetIcPart = "H9HCNNNBKMMLHR",
                    chipsetId = "mt6785",
                    category = "RAM",
                    status = "POTENTIALLY_COMPATIBLE",
                    evidenceSummary = "Both are LPDDR4X BGA200 (1.8V/1.1V/0.6V) 32-bit. Requires verifying preloader/CDT timing table supports 3733Mbps 1-Rank 6GB density.",
                    verificationBasis = "Package + Voltage Rails + Pending EMI Timing Match",
                    sourceReference = "LPDDR4X Swap Matrix",
                    testedDeviceModel = "MT6785 PoP Board",
                    updatedAtMillis = now - 72000_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_ram_2",
                    sourceIcPart = "K3UHAHA0BM-AGCL",
                    targetIcPart = "MT62F1G32D2DS-026",
                    chipsetId = "sm7325",
                    category = "RAM",
                    status = "NOT_COMPATIBLE",
                    evidenceSummary = "LPDDR4X (BGA200, VDDQ 0.6V) cannot be swapped with LPDDR5 (BGA315, VDDQ 0.5V, WCK clock architecture).",
                    verificationBasis = "Incompatible Package, Clocking & VDDQ Voltage",
                    sourceReference = "JEDEC JESD209-4B vs JESD209-5",
                    testedDeviceModel = "POCO X5 Pro (Redwood)",
                    updatedAtMillis = now - 110000_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_ram_3",
                    sourceIcPart = "MT62F1G32D2DS-026",
                    targetIcPart = "K3LK7K70BM-BGCP",
                    chipsetId = "sm8450",
                    category = "RAM",
                    status = "VERIFIED_COMPATIBLE",
                    evidenceSummary = "Matching BGA315 PoP footprint, LPDDR5 6400Mbps, 1.8V/1.05V/0.5V rails, and dual-rank support confirmed on SM8450 XBL DRAM training.",
                    verificationBasis = "Schematic + Voltage + XBL Training Pass",
                    sourceReference = "Bench Verification Log #512",
                    testedDeviceModel = "SM8450 12GB Upgrade Board",
                    updatedAtMillis = now - 36000_000L
                ),
                CompatibilityRecordEntity(
                    id = "comp_ram_4",
                    sourceIcPart = "H9HCNNNBKMMLHR",
                    targetIcPart = "K3UHAHA0BM-AGCL",
                    chipsetId = "t606",
                    category = "RAM",
                    status = "INSUFFICIENT_DATA",
                    evidenceSummary = "Matching LPDDR4X BGA200 specs, but Unisoc T606 FDL1/DRAM firmware support for 2-rank 8GB density is unconfirmed.",
                    verificationBasis = "Missing FDL1 / DRAM Density Verification",
                    sourceReference = "Pending Bench Test",
                    testedDeviceModel = "T606 Platform",
                    updatedAtMillis = now - 190000_000L
                )
            )
        )

        db.upgradeRecommendationDao().insertAll(
            listOf(
                UpgradeRecommendationEntity(
                    id = "upg_1",
                    deviceConfigId = "dev_redmi9",
                    deviceLabel = "Redmi 9 (Lancelot · MT6768)",
                    originalPart = "KMDP6001DA-B425 (64GB/4GB)",
                    recommendedPart = "MT29VZZZAD8DQKSL-046 (128GB/4GB)",
                    targetCapacityGb = 128,
                    category = "EMMC",
                    status = "VERIFIED_COMPATIBLE",
                    prerequisites = "Clean RPMB partition, write factory dump + NV backup, verify preloader EMI table contains Micron entry.",
                    riskLevel = "Moderate",
                    evidenceNotes = "Confirmed BGA221 pinout, 2.95V/1.8V rail parity, and boot stability across bench units."
                ),
                UpgradeRecommendationEntity(
                    id = "upg_2",
                    deviceConfigId = "dev_rn11",
                    deviceLabel = "Redmi Note 11 (Spes · SM6225)",
                    originalPart = "KM5L9001DM-B424 (128GB/6GB)",
                    recommendedPart = "KM8V9001JM-B813 (128GB/8GB)",
                    targetCapacityGb = 128,
                    category = "RAM",
                    status = "VERIFIED_COMPATIBLE",
                    prerequisites = "Backup QCN & persist partitions, rewrite LUN descriptors via EDL 9008, reflash matching firmware.",
                    riskLevel = "Low–Moderate",
                    evidenceNotes = "Verified BGA254 uMCP swap upgrading RAM from 6GB to 8GB LPDDR4X with identical UFS 2.2 rails."
                ),
                UpgradeRecommendationEntity(
                    id = "upg_3",
                    deviceConfigId = "dev_a12",
                    deviceLabel = "Galaxy A12 (A125F · MT6765)",
                    originalPart = "KMDP6001DA-B425 (64GB/4GB)",
                    recommendedPart = "H9HP52ACPMMDAR (64GB/4GB)",
                    targetCapacityGb = 64,
                    category = "EMMC",
                    status = "POTENTIALLY_COMPATIBLE",
                    prerequisites = "Inspect preloader.bin for SK Hynix EMI ID before soldering; verify security/RPMB handling.",
                    riskLevel = "High",
                    evidenceNotes = "Electrical match confirmed, but Samsung bootloader revision sensitivity requires direct bench validation."
                ),
                UpgradeRecommendationEntity(
                    id = "upg_4",
                    deviceConfigId = "dev_poco_x5p",
                    deviceLabel = "POCO X5 Pro (Redwood · SM7325)",
                    originalPart = "KLUDG4U1EA-B0C1 (UFS 2.1)",
                    recommendedPart = "KLUEG8UHDB-C2D1 (UFS 3.1)",
                    targetCapacityGb = 256,
                    category = "UFS",
                    status = "NOT_COMPATIBLE",
                    prerequisites = "Do not perform direct swap without confirming 2.5V/1.2V PMIC rail configuration on board schematic.",
                    riskLevel = "Critical",
                    evidenceNotes = "Blocked due to VCC/VCCQ voltage discrepancy between UFS 2.1 (2.95V/1.8V) and UFS 3.1 (2.5V/1.2V)."
                ),
                UpgradeRecommendationEntity(
                    id = "upg_5",
                    deviceConfigId = "dev_poco_x5p",
                    deviceLabel = "POCO X5 Pro (Redwood · SM7325)",
                    originalPart = "K3UHAHA0BM-AGCL (8GB LPDDR4X)",
                    recommendedPart = "MT62F1G32D2DS-026 (8GB LPDDR5)",
                    targetCapacityGb = 8,
                    category = "RAM",
                    status = "NOT_COMPATIBLE",
                    prerequisites = "Not feasible on LPDDR4X PCB footprint.",
                    riskLevel = "Critical",
                    evidenceNotes = "Incompatible BGA ballout and VDDQ voltage rail (0.6V vs 0.5V)."
                )
            )
        )

        db.datasheetDao().insertAll(
            listOf(
                DatasheetEntity(
                    id = "ds_kmdp6001da",
                    partNumber = "KMDP6001DA-B425",
                    title = "Samsung 64GB eMMC 5.1 + 4GB LPDDR4X eMCP",
                    manufacturer = "Samsung",
                    category = "EMMC",
                    packageBga = "FBGA-221 (11.5×13mm)",
                    storageBucketPath = "datasheets/samsung/KMDP6001DA-B425_rev1.3.pdf",
                    revision = "Rev 1.3",
                    fileSizeLabel = "2.8 MB PDF",
                    summary = "Full ball-map pinout, HS400 timing diagrams, VCC/VCCQ/VDD2/VDDQ power rail tolerances, and RPMB partition sizing."
                ),
                DatasheetEntity(
                    id = "ds_kmrx1000bm",
                    partNumber = "KMRX1000BM-B614",
                    title = "Samsung 32GB eMMC 5.1 + 3GB LPDDR3 eMCP",
                    manufacturer = "Samsung",
                    category = "EMMC",
                    packageBga = "FBGA-221 (11.5×13mm)",
                    storageBucketPath = "datasheets/samsung/KMRX1000BM-B614_rev1.1.pdf",
                    revision = "Rev 1.1",
                    fileSizeLabel = "2.1 MB PDF",
                    summary = "Legacy LPDDR3 eMCP schematic pinout, thermal reflow profile, and CID/CSD register definitions."
                ),
                DatasheetEntity(
                    id = "ds_klueg8uhdb",
                    partNumber = "KLUEG8UHDB-C2D1",
                    title = "Samsung 256GB UFS 3.1 Discrete Storage IC",
                    manufacturer = "Samsung",
                    category = "UFS",
                    packageBga = "FBGA-153 (11.5×13mm)",
                    storageBucketPath = "datasheets/samsung/KLUEG8UHDB-C2D1_rev1.0.pdf",
                    revision = "Rev 1.0",
                    fileSizeLabel = "3.4 MB PDF",
                    summary = "HS-Gear4 2-lane differential signal routing, 2.5V/1.2V/1.8V sequencing requirements, and boot LUN descriptors."
                ),
                DatasheetEntity(
                    id = "ds_km8v9001jm",
                    partNumber = "KM8V9001JM-B813",
                    title = "Samsung 128GB UFS 2.2 + 8GB LPDDR4X uMCP",
                    manufacturer = "Samsung",
                    category = "UFS",
                    packageBga = "FBGA-254 (11.5×13mm)",
                    storageBucketPath = "datasheets/samsung/KM8V9001JM-B813_rev1.2.pdf",
                    revision = "Rev 1.2",
                    fileSizeLabel = "4.0 MB PDF",
                    summary = "Unified BGA254 uMCP ball map combining UFS 2.2 storage and dual-channel LPDDR4X DRAM power rails."
                ),
                DatasheetEntity(
                    id = "ds_mt62f1g32",
                    partNumber = "MT62F1G32D2DS-026",
                    title = "Micron 8GB LPDDR5 6400Mbps SDRAM",
                    manufacturer = "Micron",
                    category = "RAM",
                    packageBga = "WFBGA-315",
                    storageBucketPath = "datasheets/micron/MT62F1G32D2DS-026_revB.pdf",
                    revision = "Rev B",
                    fileSizeLabel = "2.5 MB PDF",
                    summary = "WCK clocking specification, 1.05V VDD2H/VDD2L power rails, 0.5V VDDQ specs, and ZQ calibration guide."
                ),
                DatasheetEntity(
                    id = "ds_mt6768",
                    partNumber = "MT6768",
                    title = "MediaTek Helio G85 Boot & Storage Design Note",
                    manufacturer = "MediaTek",
                    category = "CHIPSET",
                    packageBga = "FCCSP SoC",
                    storageBucketPath = "datasheets/mediatek/MT6768_storage_design_note.pdf",
                    revision = "Rev 2.0",
                    fileSizeLabel = "5.2 MB PDF",
                    summary = "Preloader EMI table structure, supported eMMC 5.1 / LPDDR4X timing constraints, and power-on sequencing."
                )
            )
        )
    }
}
