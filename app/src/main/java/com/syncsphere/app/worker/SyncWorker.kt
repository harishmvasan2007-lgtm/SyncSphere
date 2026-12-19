package com.syncsphere.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.syncsphere.app.data.local.database.SyncSphereDatabase
import com.syncsphere.app.data.local.entity.SyncLogEntity
import com.syncsphere.app.data.local.preferences.UrlPreferencesManager
import com.syncsphere.app.data.model.SyncStatus
import com.syncsphere.app.network.SyncApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
    private fun getCurrentTimestamp(): String = dateFormat.format(Date())

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val database = SyncSphereDatabase.getDatabase(applicationContext)
        val dao = database.inspectionRecordDao()
        val logDao = database.syncLogDao()

        val pendingRecords = dao.getPendingRecordsList()
        if (pendingRecords.isEmpty()) {
            return@withContext Result.success()
        }

        // Map pending records by ID to track versions sent to API
        val pendingMap = pendingRecords.associateBy { it.id }

        // Dynamically load saved backend URL from SharedPreferences
        val prefs = UrlPreferencesManager(applicationContext)
        val baseUrl = prefs.getServerUrl()
        val apiService = SyncApiService(baseUrl = baseUrl)

        // Sync with REST API
        val result = apiService.syncRecords(pendingRecords)

        if (!result.isSuccess) {
            val logEntity = SyncLogEntity(
                id = "LOG-${UUID.randomUUID().toString().take(6)}",
                recordTitle = "Sync Network Error",
                action = "Sync Failed",
                status = SyncStatus.FAILED,
                timestamp = getCurrentTimestamp(),
                details = result.errorMessage ?: "Backend server unreachable. Retrying automatically when online."
            )
            logDao.insertLog(logEntity)
            return@withContext Result.retry()
        }

        // Process records explicitly acknowledged as SYNCED by server
        result.syncedRecords.forEach { syncedItem ->
            val sentEntity = pendingMap[syncedItem.id]
            val currentEntity = dao.getRecordById(syncedItem.id)

            if (currentEntity != null && sentEntity != null) {
                // Concurrency Protection: Only mark SYNCED if user hasn't made a newer local edit while sync was running!
                if (currentEntity.localVersion == sentEntity.localVersion) {
                    dao.updateRecord(
                        currentEntity.copy(
                            syncStatus = SyncStatus.SYNCED,
                            serverVersion = syncedItem.serverVersion,
                            localVersion = syncedItem.serverVersion,
                            hasConflict = false
                        )
                    )

                    val logEntity = SyncLogEntity(
                        id = "LOG-${UUID.randomUUID().toString().take(6)}",
                        recordTitle = currentEntity.title,
                        action = "Server Synced",
                        status = SyncStatus.SYNCED,
                        timestamp = getCurrentTimestamp(),
                        details = "Record ${syncedItem.id} acknowledged by Flask backend (Server v${syncedItem.serverVersion})."
                    )
                    logDao.insertLog(logEntity)
                } else {
                    // Local edit occurred during sync execution: Keep as PENDING_SYNC for next sync run!
                    val logEntity = SyncLogEntity(
                        id = "LOG-${UUID.randomUUID().toString().take(6)}",
                        recordTitle = currentEntity.title,
                        action = "Local Edit Preserved",
                        status = SyncStatus.PENDING_SYNC,
                        timestamp = getCurrentTimestamp(),
                        details = "New local edits detected during sync for ${syncedItem.id}. Retaining queue status."
                    )
                    logDao.insertLog(logEntity)
                }
            }
        }

        // Process tombstones acknowledged as DELETED by server
        result.deletedIds.forEach { deletedId ->
            dao.deleteRecordById(deletedId)

            val logEntity = SyncLogEntity(
                id = "LOG-${UUID.randomUUID().toString().take(6)}",
                recordTitle = "Deleted Record $deletedId",
                action = "Remote Deletion Synced",
                status = SyncStatus.SYNCED,
                timestamp = getCurrentTimestamp(),
                details = "Remote deletion confirmed by server. Tombstone removed from Room DB."
            )
            logDao.insertLog(logEntity)
        }

        // Process records identified as CONFLICT by server
        result.conflicts.forEach { conflict ->
            val currentEntity = dao.getRecordById(conflict.recordId)
            currentEntity?.let {
                dao.updateRecord(
                    it.copy(
                        syncStatus = SyncStatus.CONFLICT,
                        hasConflict = true,
                        conflictingServerTitle = conflict.serverTitle,
                        conflictingServerDescription = conflict.serverDescription,
                        conflictingServerLocation = conflict.serverLocation,
                        conflictingServerCategory = conflict.serverCategory,
                        conflictingServerUpdatedAt = conflict.serverUpdatedAt,
                        serverVersion = conflict.serverVersion
                    )
                )

                val logEntity = SyncLogEntity(
                    id = "LOG-${UUID.randomUUID().toString().take(6)}",
                    recordTitle = it.title,
                    action = "Conflict Detected",
                    status = SyncStatus.CONFLICT,
                    timestamp = getCurrentTimestamp(),
                    details = "Conflict detected with server v${conflict.serverVersion}. Review required."
                )
                logDao.insertLog(logEntity)
            }
        }

        Result.success()
    }
}
