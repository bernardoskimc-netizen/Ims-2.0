package com.example.work

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * SyncWorker is a WorkManager CoroutineWorker responsible for background synchronization
 * between the local Room database and the remote cloud server / ERP backend.
 *
 * Features:
 * - Network connectivity verification before initiating network payloads.
 * - Extraction of pending local Room records (assets, readings, service tickets, inventory).
 * - Upstream push of offline transactions and downstream pull of delta updates.
 * - Exponential backoff retry logic on transient network or server errors.
 */
class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val TAG = "SyncWorker"
        const val KEY_SYNC_STATUS = "sync_status"
        const val KEY_SYNC_TIMESTAMP = "sync_timestamp"
        const val KEY_RECORDS_SYNCED = "records_synced"
        const val STATUS_SUCCESS = "SUCCESS"
        const val STATUS_NO_NETWORK = "NO_NETWORK"
        const val STATUS_FAILED = "FAILED"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "SyncWorker triggered - starting background data synchronization task")

            // 1. Check Network Connectivity
            if (!isNetworkConnected(applicationContext)) {
                Log.w(TAG, "No active internet connection detected. Requesting WorkManager retry.")
                return@withContext Result.retry()
            }

            // 2. Access local Room Database instance
            val database = AppDatabase.getInstance(applicationContext)
            val assetDao = database.printerAssetDao()
            val readingDao = database.meterReadingDao()
            val ticketDao = database.serviceTicketDao()
            val inventoryDao = database.consumableInventoryDao()
            val tonerRequestDao = database.tonerQuickRequestDao()

            // 3. Fetch local records to synchronize
            val assets = assetDao.getAllAssets().first()
            val readings = readingDao.getAllReadings().first()
            val activeTickets = ticketDao.getActiveTickets().first()
            val inventory = inventoryDao.getAllInventory().first()
            val pendingTonerRequests = tonerRequestDao.getPendingRequests().first()

            val totalPendingRecords = assets.size + readings.size + activeTickets.size +
                    inventory.size + pendingTonerRequests.size

            Log.d(
                TAG,
                "Synchronizing local Room records: " +
                        "${assets.size} assets, " +
                        "${readings.size} meter readings, " +
                        "${activeTickets.size} active tickets, " +
                        "${inventory.size} inventory items, " +
                        "${pendingTonerRequests.size} pending toner requests."
            )

            // 4. Skeleton Logic: Push Local Changes to Remote Server / ERP
            val pushSuccess = pushLocalChangesToRemote(
                assets = assets,
                readings = readings,
                tickets = activeTickets
            )

            if (!pushSuccess) {
                Log.w(TAG, "Remote server sync rejected or failed. Scheduling retry.")
                if (runAttemptCount < 3) {
                    return@withContext Result.retry()
                } else {
                    return@withContext Result.failure(
                        workDataOf(
                            KEY_SYNC_STATUS to STATUS_FAILED,
                            "error" to "Max retry attempts reached during server push"
                        )
                    )
                }
            }

            // 5. Skeleton Logic: Pull Remote Updates & Merge into Room
            pullRemoteUpdatesAndMerge(database)

            val syncTimestamp = System.currentTimeMillis()
            Log.d(TAG, "Sync completed successfully at $syncTimestamp with $totalPendingRecords records.")

            val outputData = workDataOf(
                KEY_SYNC_STATUS to STATUS_SUCCESS,
                KEY_SYNC_TIMESTAMP to syncTimestamp,
                KEY_RECORDS_SYNCED to totalPendingRecords
            )

            Result.success(outputData)
        } catch (e: Exception) {
            Log.e(TAG, "Unhandled exception during sync: ${e.localizedMessage}", e)
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure(
                    workDataOf(
                        KEY_SYNC_STATUS to STATUS_FAILED,
                        "error_message" to (e.localizedMessage ?: "Unknown error")
                    )
                )
            }
        }
    }

    /**
     * Checks if the device has an active Internet connection (WiFi, Cellular, or Ethernet).
     */
    private fun isNetworkConnected(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Skeleton method simulating an API request to push local Room modifications to remote ERP/Cloud.
     */
    @Suppress("UNUSED_PARAMETER")
    private suspend fun pushLocalChangesToRemote(
        assets: List<Any>,
        readings: List<Any>,
        tickets: List<Any>
    ): Boolean {
        // Simulated network I/O delay (e.g. POST /api/v1/sync/push)
        kotlinx.coroutines.delay(800)
        return true
    }

    /**
     * Skeleton method simulating fetching remote delta changes and updating Room DAOs.
     */
    @Suppress("UNUSED_PARAMETER")
    private suspend fun pullRemoteUpdatesAndMerge(database: AppDatabase) {
        // Simulated network I/O delay (e.g. GET /api/v1/sync/pull)
        kotlinx.coroutines.delay(500)
    }
}
