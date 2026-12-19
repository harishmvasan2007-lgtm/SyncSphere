package com.syncsphere.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.syncsphere.app.data.model.SyncLogItem
import com.syncsphere.app.data.model.SyncStatus

@Entity(tableName = "sync_logs")
data class SyncLogEntity(
    @PrimaryKey
    val id: String,
    val recordTitle: String,
    val action: String,
    val status: SyncStatus,
    val timestamp: String,
    val details: String
)

fun SyncLogEntity.toDomainModel(): SyncLogItem {
    return SyncLogItem(
        id = id,
        recordTitle = recordTitle,
        action = action,
        status = status,
        timestamp = timestamp,
        details = details
    )
}

fun SyncLogItem.toEntity(): SyncLogEntity {
    return SyncLogEntity(
        id = id,
        recordTitle = recordTitle,
        action = action,
        status = status,
        timestamp = timestamp,
        details = details
    )
}
