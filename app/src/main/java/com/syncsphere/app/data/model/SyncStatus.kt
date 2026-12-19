package com.syncsphere.app.data.model

import androidx.compose.ui.graphics.Color
import com.syncsphere.app.ui.theme.StatusDraftBg
import com.syncsphere.app.ui.theme.StatusDraftText
import com.syncsphere.app.ui.theme.StatusFailedBg
import com.syncsphere.app.ui.theme.StatusFailedText
import com.syncsphere.app.ui.theme.StatusPendingBg
import com.syncsphere.app.ui.theme.StatusPendingText
import com.syncsphere.app.ui.theme.StatusSyncedBg
import com.syncsphere.app.ui.theme.StatusSyncedText

enum class SyncStatus(
    val label: String,
    val backgroundColor: Color,
    val textColor: Color
) {
    DRAFT("Draft", StatusDraftBg, StatusDraftText),
    PENDING_SYNC("Pending Sync", StatusPendingBg, StatusPendingText),
    PENDING_DELETE("Pending Deletion", StatusFailedBg, StatusFailedText),
    SYNCED("Synchronized", StatusSyncedBg, StatusSyncedText),
    FAILED("Sync Failed", StatusFailedBg, StatusFailedText),
    CONFLICT("Conflict", Color(0xFFFFF0F5), Color(0xFFC71585))
}
