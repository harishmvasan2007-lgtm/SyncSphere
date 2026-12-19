package com.syncsphere.app.data.local.converter

import androidx.room.TypeConverter
import com.syncsphere.app.data.model.SyncStatus

class Converters {

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String {
        return status.name
    }

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus {
        return try {
            SyncStatus.valueOf(value)
        } catch (e: Exception) {
            SyncStatus.PENDING_SYNC
        }
    }
}
