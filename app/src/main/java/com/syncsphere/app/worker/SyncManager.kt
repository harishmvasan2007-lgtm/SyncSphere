package com.syncsphere.app.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.syncsphere.app.network.NetworkConnectivityObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.concurrent.TimeUnit

class SyncManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val networkObserver = NetworkConnectivityObserver(context)

    fun initialize() {
        try {
            schedulePeriodicSync()
            listenToNetworkChanges()
        } catch (e: Exception) {
            // Prevent startup crash if WorkManager or NetworkObserver initialization fails
        }
    }

    private fun listenToNetworkChanges() {
        try {
            networkObserver.isConnected
                .onEach { isConnected ->
                    if (isConnected) {
                        try {
                            triggerImmediateSync()
                        } catch (e: Exception) {
                            // Ignore trigger errors in network listener
                        }
                    }
                }
                .launchIn(scope)
        } catch (e: Exception) {
            // Ignore observer flow launch exception
        }
    }

    fun triggerImmediateSync() {
        try {
            val workManager = WorkManager.getInstance(context)
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            workManager.enqueueUniqueWork(
                WORK_NAME_ONETIME,
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )
        } catch (e: Exception) {
            // Gracefully handle WorkManager enqueuing exceptions
        }
    }

    fun schedulePeriodicSync() {
        try {
            val workManager = WorkManager.getInstance(context)
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val periodicSyncRequest = PeriodicWorkRequestBuilder<SyncWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            workManager.enqueueUniquePeriodicWork(
                WORK_NAME_PERIODIC,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicSyncRequest
            )
        } catch (e: Exception) {
            // Gracefully handle WorkManager periodic scheduling exceptions
        }
    }

    companion object {
        private const val WORK_NAME_ONETIME = "SyncSphere_OneTimeSync"
        private const val WORK_NAME_PERIODIC = "SyncSphere_PeriodicSync"

        @Volatile
        private var INSTANCE: SyncManager? = null

        fun getInstance(context: Context): SyncManager {
            return INSTANCE ?: synchronized(this) {
                val instance = SyncManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
