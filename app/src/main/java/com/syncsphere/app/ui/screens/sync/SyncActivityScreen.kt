package com.syncsphere.app.ui.screens.sync

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncsphere.app.data.model.SyncStatus
import com.syncsphere.app.data.repository.SampleDataRepository
import com.syncsphere.app.ui.components.ConnectivityBanner
import com.syncsphere.app.ui.components.SyncLogItemCard
import com.syncsphere.app.ui.theme.StatusFailedText
import com.syncsphere.app.ui.theme.StatusPendingText
import com.syncsphere.app.ui.theme.StatusSyncedText

@Composable
fun SyncActivityScreen(
    onNavigateToConflictResolution: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val records by SampleDataRepository.records.collectAsState()
    val syncLogs by SampleDataRepository.syncLogs.collectAsState()
    val isOnline by SampleDataRepository.isOnline.collectAsState()

    var selectedLogFilter by remember { mutableStateOf<SyncStatus?>(null) }

    val pendingRecords = records.filter { it.syncStatus == SyncStatus.PENDING_SYNC }
    val syncedRecords = records.filter { it.syncStatus == SyncStatus.SYNCED }
    val failedRecords = records.filter { it.syncStatus == SyncStatus.FAILED }
    val conflictRecords = records.filter { it.syncStatus == SyncStatus.CONFLICT || it.hasConflict }

    val filteredLogs = syncLogs.filter { log ->
        selectedLogFilter == null || log.status == selectedLogFilter
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Sync Activity & Queue",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Monitor offline queue, background WorkManager sync, and logs",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            ConnectivityBanner(
                isOnline = isOnline,
                onToggleConnectivity = { SampleDataRepository.toggleConnectivity() }
            )
        }

        // Conflict Alert if any records have conflicts
        if (conflictRecords.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF0F5)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Conflict",
                                tint = Color(0xFFC71585),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${conflictRecords.size} Record Conflict(s) Require Review",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC71585),
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Record version mismatch between local DB and remote server. Tap below to review diffs.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        conflictRecords.forEach { record ->
                            OutlinedButton(
                                onClick = { onNavigateToConflictResolution(record.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.MergeType, contentDescription = "Resolve", modifier = Modifier.padding(end = 4.dp))
                                Text("Resolve ${record.id}: ${record.title.take(24)}...", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Summary Cards Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pending Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = StatusPendingText.copy(alpha = 0.12f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PendingActions,
                                contentDescription = "Pending",
                                tint = StatusPendingText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pending", fontSize = 12.sp, color = StatusPendingText, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${pendingRecords.size} Queued",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Synced Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = StatusSyncedText.copy(alpha = 0.12f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Synced",
                                tint = StatusSyncedText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Synced", fontSize = 12.sp, color = StatusSyncedText, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${syncedRecords.size} Uploaded",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Failed Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = StatusFailedText.copy(alpha = 0.12f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Failed",
                                tint = StatusFailedText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Failed", fontSize = 12.sp, color = StatusFailedText, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${failedRecords.size} Errors",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Trigger Sync Action Button
        item {
            Button(
                onClick = {
                    Toast.makeText(context, "Enqueuing WorkManager Sync Task...", Toast.LENGTH_SHORT).show()
                    SampleDataRepository.triggerSyncAllPending()
                },
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Sync Now",
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = if (pendingRecords.isEmpty() && failedRecords.isEmpty())
                        "Force Sync Queue (${records.size} Total Records)"
                    else
                        "Process Queue & Synchronize (${pendingRecords.size + failedRecords.size} Items)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        // Sync Explanation Card
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Offline Architecture",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Automatic WorkManager Sync Engine",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Field inspection records are instantly saved to Room SQLite Database on your device. Android WorkManager automatically triggers background synchronization when connectivity is detected.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Activity Logs Filter & Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activity Log History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedLogFilter == null,
                    onClick = { selectedLogFilter = null },
                    label = { Text("All Logs", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = selectedLogFilter == SyncStatus.PENDING_SYNC,
                    onClick = {
                        selectedLogFilter = if (selectedLogFilter == SyncStatus.PENDING_SYNC) null else SyncStatus.PENDING_SYNC
                    },
                    label = { Text("Pending", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = selectedLogFilter == SyncStatus.SYNCED,
                    onClick = {
                        selectedLogFilter = if (selectedLogFilter == SyncStatus.SYNCED) null else SyncStatus.SYNCED
                    },
                    label = { Text("Synced", fontSize = 11.sp) }
                )
            }
        }

        // Timeline Items
        if (filteredLogs.isEmpty()) {
            item {
                Text(
                    text = "No sync activity logs found for this filter.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(filteredLogs, key = { it.id }) { logItem ->
                SyncLogItemCard(logItem = logItem)
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
