package com.syncsphere.app.data.repository

import android.content.Context
import com.syncsphere.app.data.local.database.SyncSphereDatabase
import com.syncsphere.app.data.local.preferences.UrlPreferencesManager
import com.syncsphere.app.data.model.InspectionRecord
import com.syncsphere.app.data.model.SyncLogItem
import com.syncsphere.app.data.model.SyncStatus
import com.syncsphere.app.network.NetworkConnectivityObserver
import com.syncsphere.app.worker.SyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

object SampleDataRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var inspectionRepository: InspectionRepository? = null
    private var networkObserver: NetworkConnectivityObserver? = null
    private var urlPreferencesManager: UrlPreferencesManager? = null
    private var appContext: Context? = null

    private val _records = MutableStateFlow<List<InspectionRecord>>(emptyList())
    val records: StateFlow<List<InspectionRecord>> = _records.asStateFlow()

    private val _syncLogs = MutableStateFlow<List<SyncLogItem>>(emptyList())
    val syncLogs: StateFlow<List<SyncLogItem>> = _syncLogs.asStateFlow()

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _serverBaseUrl = MutableStateFlow(UrlPreferencesManager.DEFAULT_URL)
    val serverBaseUrl: StateFlow<String> = _serverBaseUrl.asStateFlow()

    fun initialize(context: Context) {
        if (inspectionRepository != null) return

        val applicationContext = context.applicationContext
        appContext = applicationContext

        val prefs = UrlPreferencesManager(applicationContext)
        urlPreferencesManager = prefs
        _serverBaseUrl.value = prefs.getServerUrl()

        val database = SyncSphereDatabase.getDatabase(applicationContext)
        val repo = InspectionRepository(database.inspectionRecordDao(), database.syncLogDao())
        inspectionRepository = repo

        // Real network listener
        val observer = NetworkConnectivityObserver(applicationContext)
        networkObserver = observer
        observer.isConnected
            .onEach { connected ->
                _isOnline.value = connected
            }
            .launchIn(repositoryScope)

        repositoryScope.launch {
            repo.seedInitialDataIfEmpty()

            // Collect Room records reactively
            launch {
                repo.records.collect { roomRecords ->
                    _records.value = roomRecords
                }
            }

            // Collect Room sync logs reactively
            launch {
                repo.syncLogs.collect { roomLogs ->
                    _syncLogs.value = roomLogs
                }
            }
        }
    }

    fun updateServerBaseUrl(url: String) {
        urlPreferencesManager?.setServerUrl(url)
        _serverBaseUrl.value = url.trim().removeSuffix("/")
    }

    fun toggleConnectivity() {
        _isOnline.value = !_isOnline.value
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun addRecord(
        title: String,
        description: String,
        location: String,
        category: String,
        initialStatus: SyncStatus = SyncStatus.PENDING_SYNC
    ): InspectionRecord {
        val timestampId = System.currentTimeMillis().toString().takeLast(5)
        val candidateId = "REC-$timestampId"

        repositoryScope.launch {
            inspectionRepository?.addRecord(
                title = title,
                description = description,
                location = location,
                category = category,
                initialStatus = initialStatus,
                isOnline = _isOnline.value
            )
        }

        return InspectionRecord(
            id = candidateId,
            title = title,
            description = description,
            location = location,
            category = category,
            syncStatus = if (_isOnline.value && initialStatus == SyncStatus.PENDING_SYNC) SyncStatus.PENDING_SYNC else initialStatus,
            createdAt = "",
            updatedAt = ""
        )
    }

    fun updateRecord(
        id: String,
        title: String,
        description: String,
        location: String,
        category: String,
        syncStatus: SyncStatus
    ) {
        repositoryScope.launch {
            inspectionRepository?.updateRecord(
                id = id,
                title = title,
                description = description,
                location = location,
                category = category,
                syncStatus = syncStatus
            )
        }
    }

    fun deleteRecord(id: String) {
        repositoryScope.launch {
            inspectionRepository?.deleteRecord(id)
        }
    }

    /**
     * Enqueues real Android WorkManager task without local fake status mutations.
     */
    fun triggerSyncAllPending() {
        appContext?.let { ctx ->
            SyncManager.getInstance(ctx).triggerImmediateSync()
        }
    }

    fun resolveConflictKeepLocal(id: String) {
        repositoryScope.launch {
            inspectionRepository?.resolveConflictKeepLocal(id)
        }
    }

    fun resolveConflictAcceptServer(id: String) {
        repositoryScope.launch {
            inspectionRepository?.resolveConflictAcceptServer(id)
        }
    }

    fun resolveConflictMerge(id: String) {
        repositoryScope.launch {
            inspectionRepository?.resolveConflictMerge(id)
        }
    }

    fun resetToDefaults() {
        repositoryScope.launch {
            inspectionRepository?.resetDatabaseToInitial()
        }
    }
}
