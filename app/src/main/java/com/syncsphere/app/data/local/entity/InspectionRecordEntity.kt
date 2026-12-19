package com.syncsphere.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.syncsphere.app.data.model.InspectionRecord
import com.syncsphere.app.data.model.SyncStatus

@Entity(tableName = "inspection_records")
data class InspectionRecordEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val location: String,
    val category: String,
    val syncStatus: SyncStatus,
    val createdAt: String,
    val updatedAt: String,
    val inspectorName: String = "Inspector Alex Vance",
    val localVersion: Int = 1,
    val serverVersion: Int = 1,
    val isDeleted: Boolean = false,
    val hasConflict: Boolean = false,
    val conflictingServerTitle: String? = null,
    val conflictingServerDescription: String? = null,
    val conflictingServerLocation: String? = null,
    val conflictingServerCategory: String? = null,
    val conflictingServerUpdatedAt: String? = null
)

fun InspectionRecordEntity.toDomainModel(): InspectionRecord {
    return InspectionRecord(
        id = id,
        title = title,
        description = description,
        location = location,
        category = category,
        syncStatus = syncStatus,
        createdAt = createdAt,
        updatedAt = updatedAt,
        inspectorName = inspectorName,
        localVersion = localVersion,
        serverVersion = serverVersion,
        isDeleted = isDeleted,
        hasConflict = hasConflict,
        conflictingServerTitle = conflictingServerTitle,
        conflictingServerDescription = conflictingServerDescription,
        conflictingServerLocation = conflictingServerLocation,
        conflictingServerCategory = conflictingServerCategory,
        conflictingServerUpdatedAt = conflictingServerUpdatedAt
    )
}

fun InspectionRecord.toEntity(): InspectionRecordEntity {
    return InspectionRecordEntity(
        id = id,
        title = title,
        description = description,
        location = location,
        category = category,
        syncStatus = syncStatus,
        createdAt = createdAt,
        updatedAt = updatedAt,
        inspectorName = inspectorName,
        localVersion = localVersion,
        serverVersion = serverVersion,
        isDeleted = isDeleted,
        hasConflict = hasConflict,
        conflictingServerTitle = conflictingServerTitle,
        conflictingServerDescription = conflictingServerDescription,
        conflictingServerLocation = conflictingServerLocation,
        conflictingServerCategory = conflictingServerCategory,
        conflictingServerUpdatedAt = conflictingServerUpdatedAt
    )
}
