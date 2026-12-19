package com.syncsphere.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syncsphere.app.data.model.SyncStatus
import com.syncsphere.app.data.repository.SampleDataRepository
import com.syncsphere.app.ui.components.ConnectivityBanner
import com.syncsphere.app.ui.components.MetricCard
import com.syncsphere.app.ui.components.RecordCardItem
import com.syncsphere.app.ui.theme.StatusPendingText
import com.syncsphere.app.ui.theme.StatusSyncedText

@Composable
fun HomeScreen(
    onNavigateToRecords: () -> Unit,
    onNavigateToAddRecord: () -> Unit,
    onNavigateToSync: () -> Unit,
    onNavigateToRecordDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val records by SampleDataRepository.records.collectAsState()
    val isOnline by SampleDataRepository.isOnline.collectAsState()

    val totalCount = records.size
    val pendingCount = records.count { it.syncStatus == SyncStatus.PENDING_SYNC }
    val syncedCount = records.count { it.syncStatus == SyncStatus.SYNCED }
    val recentRecords = records.take(3)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Header Branding
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "SyncSphere",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Offline-First Field Collaboration",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "SyncSphere Logo",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Connectivity Status Banner
        item {
            ConnectivityBanner(
                isOnline = isOnline,
                onToggleConnectivity = { SampleDataRepository.toggleConnectivity() }
            )
        }

        // Metrics Section
        item {
            Text(
                text = "Sync & Records Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    title = "Total",
                    count = totalCount,
                    icon = Icons.Default.Folder,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToRecords,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Pending",
                    count = pendingCount,
                    icon = Icons.Default.PendingActions,
                    accentColor = StatusPendingText,
                    onClick = onNavigateToSync,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Synced",
                    count = syncedCount,
                    icon = Icons.Default.CheckCircle,
                    accentColor = StatusSyncedText,
                    onClick = onNavigateToSync,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNavigateToAddRecord,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text("New Record", fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = onNavigateToRecords,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Assignment,
                        contentDescription = "Records",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text("View Records", fontSize = 13.sp)
                }
            }
        }

        // Recently Updated Records Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recently Updated Records",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = onNavigateToRecords,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("See All", fontSize = 12.sp)
                }
            }
        }

        if (recentRecords.isEmpty()) {
            item {
                Text(
                    text = "No recent records available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            items(recentRecords, key = { it.id }) { record ->
                RecordCardItem(
                    record = record,
                    onClick = { onNavigateToRecordDetail(record.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
