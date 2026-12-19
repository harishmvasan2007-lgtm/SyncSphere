package com.syncsphere.app.data.model

data class SyncLogItem(
    val id: String,
    val recordTitle: String,
    val action: String,
    val status: SyncStatus,
    val timestamp: String,
    val details: String
)
