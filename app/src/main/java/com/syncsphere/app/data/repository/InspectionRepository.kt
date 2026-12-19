package com.syncsphere.app.data.repository

import android.content.Context
import com.syncsphere.app.data.local.dao.InspectionRecordDao
import com.syncsphere.app.data.local.dao.SyncLogDao
import com.syncsphere.app.data.local.entity.InspectionRecordEntity
import com.syncsphere.app.data.local.entity.SyncLogEntity
import com.syncsphere.app.data.local.entity.toDomainModel
import com.syncsphere.app.data.model.InspectionRecord
import com.syncsphere.app.data.model.SyncLogItem
import com.syncsphere.app.data.model.SyncStatus
import com.syncsphere.app.worker.SyncManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class InspectionRepository(
    private val dao: InspectionRecordDao,
    private val logDao: SyncLogDao
) {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())

    private fun getCurrentTimestamp(): String = dateFormat.format(Date())

    val records: Flow<List<InspectionRecord>> = dao.getAllRecords().map { entities ->
        entities.map { it.toDomainModel() }
    }

    val pendingRecords: Flow<List<InspectionRecord>> = dao.getPendingRecords().map { entities ->
        entities.map { it.toDomainModel() }
    }

    val syncLogs: Flow<List<SyncLogItem>> = logDao.getAllLogs().map { entities ->
        entities.map { it.toDomainModel() }
    }

    suspend fun getRecordById(id: String): InspectionRecord? {
        return dao.getRecordById(id)?.toDomainModel()
    }

    suspend fun addRecord(
        title: String,
        description: String,
        location: String,
        category: String,
        initialStatus: SyncStatus = SyncStatus.PENDING_SYNC,
        isOnline: Boolean = true
    ): InspectionRecord {
        val timestampId = System.currentTimeMillis().toString().takeLast(5)
        var candidateId = "REC-$timestampId"
        var counter = 1
        while (dao.getRecordById(candidateId) != null) {
            candidateId = "REC-${timestampId.toLong() + counter}"
            counter++
        }

        val timestamp = getCurrentTimestamp()
        val syncStatus = if (isOnline && initialStatus == SyncStatus.PENDING_SYNC) {
            SyncStatus.PENDING_SYNC
        } else {
            initialStatus
        }

        val entity = InspectionRecordEntity(
            id = candidateId,
            title = title,
            description = description,
            location = location,
            category = category,
            syncStatus = syncStatus,
            createdAt = timestamp,
            updatedAt = timestamp,
            inspectorName = "Alex Vance",
            localVersion = 1,
            serverVersion = 1,
            isDeleted = false,
            hasConflict = false
        )

        dao.insertRecord(entity)

        // Persistent log entry in Room DB
        val logEntity = SyncLogEntity(
            id = "LOG-${UUID.randomUUID().toString().take(6)}",
            recordTitle = title,
            action = if (syncStatus == SyncStatus.DRAFT) "Draft Created" else "Record Queued",
            status = syncStatus,
            timestamp = timestamp,
            details = if (isOnline) "Record saved to Room DB & queued for background sync." else "Record created in Room DB (Offline Mode)."
        )
        logDao.insertLog(logEntity)

        return entity.toDomainModel()
    }

    suspend fun updateRecord(
        id: String,
        title: String,
        description: String,
        location: String,
        category: String,
        syncStatus: SyncStatus
    ) {
        val existing = dao.getRecordById(id)
        val timestamp = getCurrentTimestamp()
        val currentLocalVersion = existing?.localVersion ?: 1

        val nextStatus = if (syncStatus == SyncStatus.SYNCED) {
            SyncStatus.PENDING_SYNC
        } else {
            syncStatus
        }

        val updatedEntity = InspectionRecordEntity(
            id = id,
            title = title,
            description = description,
            location = location,
            category = category,
            syncStatus = nextStatus,
            createdAt = existing?.createdAt ?: timestamp,
            updatedAt = timestamp,
            inspectorName = existing?.inspectorName ?: "Alex Vance",
            localVersion = currentLocalVersion + 1,
            serverVersion = existing?.serverVersion ?: 1,
            isDeleted = false,
            hasConflict = false
        )

        dao.updateRecord(updatedEntity)

        val logEntity = SyncLogEntity(
            id = "LOG-${UUID.randomUUID().toString().take(6)}",
            recordTitle = title,
            action = "Updated",
            status = nextStatus,
            timestamp = timestamp,
            details = "Record $id updated in Room DB (v${currentLocalVersion + 1})."
        )
        logDao.insertLog(logEntity)
    }

    /**
     * Tombstone Deletion: Marks record as isDeleted = true and syncStatus = PENDING_DELETE.
     * Record is permanently removed from Room only after server deletion acknowledgement!
     */
    suspend fun deleteRecord(id: String) {
        val existing = dao.getRecordById(id)
        existing?.let {
            val tombstone = it.copy(
                isDeleted = true,
                syncStatus = SyncStatus.PENDING_DELETE,
                updatedAt = getCurrentTimestamp()
            )
            dao.updateRecord(tombstone)

            val logEntity = SyncLogEntity(
                id = "LOG-${UUID.randomUUID().toString().take(6)}",
                recordTitle = it.title,
                action = "Queued Deletion",
                status = SyncStatus.PENDING_DELETE,
                timestamp = getCurrentTimestamp(),
                details = "Record $id marked as tombstone for remote server deletion."
            )
            logDao.insertLog(logEntity)
        }
    }

    fun triggerSyncAllPending(context: Context) {
        SyncManager.getInstance(context).triggerImmediateSync()
    }

    suspend fun logManualSyncRequested() {
        val logEntity = SyncLogEntity(
            id = "LOG-${UUID.randomUUID().toString().take(6)}",
            recordTitle = "Manual Sync Triggered",
            action = "WorkManager Enqueued",
            status = SyncStatus.PENDING_SYNC,
            timestamp = getCurrentTimestamp(),
            details = "User tapped Process Queue & Synchronize. WorkManager task enqueued."
        )
        logDao.insertLog(logEntity)
    }

    suspend fun resolveConflictKeepLocal(id: String) {
        val existing = dao.getRecordById(id)
        existing?.let {
            val resolved = it.copy(
                syncStatus = SyncStatus.PENDING_SYNC,
                hasConflict = false,
                conflictingServerTitle = null,
                conflictingServerDescription = null,
                conflictingServerLocation = null,
                conflictingServerCategory = null,
                conflictingServerUpdatedAt = null,
                localVersion = it.localVersion + 1,
                serverVersion = it.serverVersion, // Matched with server's current version so next sync succeeds
                updatedAt = getCurrentTimestamp()
            )
            dao.updateRecord(resolved)

            val logEntity = SyncLogEntity(
                id = "LOG-${UUID.randomUUID().toString().take(6)}",
                recordTitle = it.title,
                action = "Conflict Kept Local",
                status = SyncStatus.PENDING_SYNC,
                timestamp = getCurrentTimestamp(),
                details = "User kept local version. Queued for sync with server v${it.serverVersion}."
            )
            logDao.insertLog(logEntity)
        }
    }

    suspend fun resolveConflictAcceptServer(id: String) {
        val existing = dao.getRecordById(id)
        existing?.let {
            val resolved = it.copy(
                title = it.conflictingServerTitle ?: it.title,
                description = it.conflictingServerDescription ?: it.description,
                location = it.conflictingServerLocation ?: it.location,
                category = it.conflictingServerCategory ?: it.category,
                updatedAt = it.conflictingServerUpdatedAt ?: it.updatedAt,
                syncStatus = SyncStatus.SYNCED,
                hasConflict = false,
                conflictingServerTitle = null,
                conflictingServerDescription = null,
                conflictingServerLocation = null,
                conflictingServerCategory = null,
                conflictingServerUpdatedAt = null,
                localVersion = it.serverVersion,
                serverVersion = it.serverVersion
            )
            dao.updateRecord(resolved)

            val logEntity = SyncLogEntity(
                id = "LOG-${UUID.randomUUID().toString().take(6)}",
                recordTitle = resolved.title,
                action = "Conflict Server Accepted",
                status = SyncStatus.SYNCED,
                timestamp = getCurrentTimestamp(),
                details = "User accepted server remote version (v${it.serverVersion})."
            )
            logDao.insertLog(logEntity)
        }
    }

    suspend fun resolveConflictMerge(id: String) {
        val existing = dao.getRecordById(id)
        existing?.let {
            val mergedDescription = "LOCAL FINDINGS:\n${it.description}\n\nSERVER FINDINGS:\n${it.conflictingServerDescription ?: "No server notes."}"
            val resolved = it.copy(
                description = mergedDescription,
                syncStatus = SyncStatus.PENDING_SYNC,
                hasConflict = false,
                conflictingServerTitle = null,
                conflictingServerDescription = null,
                conflictingServerLocation = null,
                conflictingServerCategory = null,
                conflictingServerUpdatedAt = null,
                localVersion = it.localVersion + 1,
                serverVersion = it.serverVersion,
                updatedAt = getCurrentTimestamp()
            )
            dao.updateRecord(resolved)

            val logEntity = SyncLogEntity(
                id = "LOG-${UUID.randomUUID().toString().take(6)}",
                recordTitle = it.title,
                action = "Conflict Merged",
                status = SyncStatus.PENDING_SYNC,
                timestamp = getCurrentTimestamp(),
                details = "User merged local and server findings into record."
            )
            logDao.insertLog(logEntity)
        }
    }

    suspend fun seedInitialDataIfEmpty() {
        if (dao.getRecordCount() == 0) {
            val defaultEntities = listOf(
                InspectionRecordEntity(
                    id = "REC-1001",
                    title = "North Bridge Concrete Structural Inspection",
                    description = "Detailed examination of bridge support pillars, tension cables, and deck surface cracks following heavy rainfall.",
                    location = "North Sector, Highway 104 - Pillar 4B",
                    category = "Structural",
                    syncStatus = SyncStatus.SYNCED,
                    createdAt = "Nov 14, 2026 • 09:30",
                    updatedAt = "Nov 14, 2026 • 10:15",
                    inspectorName = "Alex Vance",
                    localVersion = 1,
                    serverVersion = 1,
                    isDeleted = false
                ),
                InspectionRecordEntity(
                    id = "REC-1002",
                    title = "Substation B Transformer Insulation Test",
                    description = "Thermal imaging scan and dielectric oil analysis for Substation B main transformer unit.",
                    location = "East Grid Substation, Building 3",
                    category = "Electrical",
                    syncStatus = SyncStatus.PENDING_SYNC,
                    createdAt = "Nov 16, 2026 • 14:00",
                    updatedAt = "Nov 16, 2026 • 14:45",
                    inspectorName = "Maria Santos",
                    localVersion = 1,
                    serverVersion = 1,
                    isDeleted = false
                ),
                InspectionRecordEntity(
                    id = "REC-1003",
                    title = "Water Treatment Valve & Pressure Audit",
                    description = "Pressure gauge calibration check and outflow valve integrity measurement.",
                    location = "Central Water Facility, Tank #2",
                    category = "Environmental",
                    syncStatus = SyncStatus.PENDING_SYNC,
                    createdAt = "Nov 16, 2026 • 16:20",
                    updatedAt = "Nov 16, 2026 • 16:20",
                    inspectorName = "Alex Vance",
                    localVersion = 1,
                    serverVersion = 1,
                    isDeleted = false
                ),
                InspectionRecordEntity(
                    id = "REC-1004",
                    title = "Solar Array Inverter #4 Safety Assessment",
                    description = "Ground fault protection test and wiring inspection for solar panel array row D.",
                    location = "West Field Solar Installation",
                    category = "Safety",
                    syncStatus = SyncStatus.DRAFT,
                    createdAt = "Nov 15, 2026 • 11:10",
                    updatedAt = "Nov 15, 2026 • 11:10",
                    inspectorName = "Maria Santos",
                    localVersion = 1,
                    serverVersion = 1,
                    isDeleted = false
                ),
                InspectionRecordEntity(
                    id = "REC-1005",
                    title = "Pipeline Spill Barrier Hazard Check",
                    description = "Secondary containment berm integrity assessment after storm event.",
                    location = "Pipeline Junction 8, Zone C",
                    category = "Environmental",
                    syncStatus = SyncStatus.FAILED,
                    createdAt = "Nov 13, 2026 • 08:45",
                    updatedAt = "Nov 13, 2026 • 09:12",
                    inspectorName = "David Chen",
                    localVersion = 1,
                    serverVersion = 1,
                    isDeleted = false
                )
            )
            dao.insertRecords(defaultEntities)
        }

        if (logDao.getLogCount() == 0) {
            val initialLogs = listOf(
                SyncLogEntity(
                    id = "LOG-01",
                    recordTitle = "Substation B Transformer Insulation Test",
                    action = "Queued Offline",
                    status = SyncStatus.PENDING_SYNC,
                    timestamp = "Nov 16, 2026 • 14:45",
                    details = "Record saved locally while device was in offline mode. Waiting for connection."
                ),
                SyncLogEntity(
                    id = "LOG-02",
                    recordTitle = "Water Treatment Valve & Pressure Audit",
                    action = "Queued Offline",
                    status = SyncStatus.PENDING_SYNC,
                    timestamp = "Nov 16, 2026 • 16:20",
                    details = "Record created offline. Added to local synchronization queue."
                ),
                SyncLogEntity(
                    id = "LOG-03",
                    recordTitle = "North Bridge Concrete Structural Inspection",
                    action = "Synchronized",
                    status = SyncStatus.SYNCED,
                    timestamp = "Nov 14, 2026 • 10:15",
                    details = "Record data successfully transmitted and verified."
                ),
                SyncLogEntity(
                    id = "LOG-04",
                    recordTitle = "Pipeline Spill Barrier Hazard Check",
                    action = "Sync Timeout",
                    status = SyncStatus.FAILED,
                    timestamp = "Nov 13, 2026 • 09:12",
                    details = "Network connection timed out during upload. Retrying queued for next online session."
                )
            )
            logDao.insertLogs(initialLogs)
        }
    }

    suspend fun resetDatabaseToInitial() {
        dao.deleteAllRecords()
        logDao.deleteAllLogs()
        seedInitialDataIfEmpty()
    }
}
