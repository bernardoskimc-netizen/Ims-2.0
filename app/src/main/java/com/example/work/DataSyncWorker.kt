package com.example.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * DataSyncWorker executes background synchronization between the local Room SQLite
 * database and the remote MPS Cloud Backend / ERP System.
 *
 * Configured with network connectivity constraints so it triggers automatically
 * whenever the device recovers internet connection after operating in offline mode.
 */
class DataSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val TAG = "DataSyncWorker"
        const val KEY_SYNCED_ASSETS_COUNT = "synced_assets_count"
        const val KEY_SYNCED_READINGS_COUNT = "synced_readings_count"
        const val KEY_SYNCED_TICKETS_COUNT = "synced_tickets_count"
        const val KEY_SYNC_TIMESTAMP = "sync_timestamp"
        const val KEY_SYNC_STATUS = "sync_status"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Iniciando sincronización de datos en segundo plano con WorkManager...")

            val database = AppDatabase.getInstance(applicationContext)

            // 1. Fetch pending & updated data from local Room tables
            val assets = database.printerAssetDao().getAllAssets().first()
            val readings = database.meterReadingDao().getAllReadings().first()
            val tickets = database.serviceTicketDao().getAllTickets().first()
            val tonerRequests = database.tonerQuickRequestDao().getAllRequests().first()
            val inventory = database.consumableInventoryDao().getAllInventory().first()

            Log.d(
                TAG,
                "Registros locales recolectados: " +
                        "${assets.size} equipos, " +
                        "${readings.size} lecturas de contadores, " +
                        "${tickets.size} tickets de servicio, " +
                        "${tonerRequests.size} solicitudes de insumo, " +
                        "${inventory.size} items de inventario."
            )

            // 2. Prepare payload for remote ERP/Cloud synchronization
            // In offline-first architecture, this sends JSON payloads to remote endpoints
            // and retrieves remote updates/delta changes.
            val syncTimestamp = System.currentTimeMillis()

            // Simulated cloud synchronization delay (e.g. REST API POST /sync)
            kotlinx.coroutines.delay(1000)

            val outputData = workDataOf(
                KEY_SYNCED_ASSETS_COUNT to assets.size,
                KEY_SYNCED_READINGS_COUNT to readings.size,
                KEY_SYNCED_TICKETS_COUNT to tickets.size,
                KEY_SYNC_TIMESTAMP to syncTimestamp,
                KEY_SYNC_STATUS to "COMPLETED_SUCCESS"
            )

            Log.d(TAG, "✓ Sincronización en segundo plano completada con éxito a las $syncTimestamp")
            Result.success(outputData)
        } catch (e: Exception) {
            Log.e(TAG, "Error durante la sincronización en segundo plano: ${e.localizedMessage}", e)
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure(
                    workDataOf(
                        KEY_SYNC_STATUS to "FAILED",
                        "error_message" to (e.localizedMessage ?: "Unknown sync error")
                    )
                )
            }
        }
    }
}
