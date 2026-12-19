package com.syncsphere.app.data.model

data class InspectionRecord(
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
