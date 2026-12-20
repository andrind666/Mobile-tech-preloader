package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChipsetEntity::class,
        EmmcIcEntity::class,
        UfsIcEntity::class,
        RamIcEntity::class,
        CompatibilityRecordEntity::class,
        DeviceConfigEntity::class,
        UpgradeRecommendationEntity::class,
        DatasheetEntity::class,
        AnalysisHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chipsetDao(): ChipsetDao
    abstract fun emmcIcDao(): EmmcIcDao
    abstract fun ufsIcDao(): UfsIcDao
    abstract fun ramIcDao(): RamIcDao
    abstract fun compatibilityDao(): CompatibilityDao
    abstract fun deviceConfigDao(): DeviceConfigDao
    abstract fun upgradeRecommendationDao(): UpgradeRecommendationDao
    abstract fun datasheetDao(): DatasheetDao
    abstract fun analysisHistoryDao(): AnalysisHistoryDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mobile_ic_master.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
