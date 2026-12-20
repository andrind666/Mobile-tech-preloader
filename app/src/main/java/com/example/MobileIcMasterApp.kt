package com.example

import android.app.Application
import com.example.analyzer.FileMetadataInspector
import com.example.data.local.AppDatabase
import com.example.data.remote.CloudSyncRepository
import com.example.data.repository.HardwareRepository
import com.example.network.NetworkMonitor
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MobileIcMasterApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AppDatabase
        private set
    lateinit var hardwareRepository: HardwareRepository
        private set
    lateinit var cloudSyncRepository: CloudSyncRepository
        private set
    lateinit var networkMonitor: NetworkMonitor
        private set
    lateinit var metadataInspector: FileMetadataInspector
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        hardwareRepository = HardwareRepository(database)
        val databaseId = getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(databaseId)
        cloudSyncRepository = CloudSyncRepository(firestore)
        networkMonitor = NetworkMonitor(this)
        metadataInspector = FileMetadataInspector(this)

        appScope.launch {
            hardwareRepository.ensureSeeded()
        }
    }
}
