package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.SampleData
import com.example.data.entity.ConsumableInventoryEntity
import com.example.data.entity.LeasingContractEntity
import com.example.data.entity.MeterReadingEntity
import com.example.data.entity.PrinterAssetEntity
import com.example.data.entity.ServiceTicketEntity
import com.example.data.entity.TonerQuickRequestEntity
import com.example.data.repository.PrintOpsRepository
import com.example.domain.BillingCalculationResult
import com.example.domain.BillingEngine
import com.example.work.SyncManager
import androidx.work.WorkInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    val repository = PrintOpsRepository(db)

    // Background Synchronization State via WorkManager
    val syncWorkInfo: StateFlow<WorkInfo?> = SyncManager.getSyncWorkInfoFlow(application)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Schedule periodic background data synchronization (with network constraints)
        SyncManager.schedulePeriodicSync(application, repeatIntervalMinutes = 15)

        // Ensure data is seeded in case onCreate didn't trigger
        viewModelScope.launch {
            val existing = repository.getAssetByIdDirect("AST-8492")
            if (existing == null) {
                db.printerAssetDao().insertAll(SampleData.initialPrinters)
                db.leasingContractDao().insertAll(SampleData.initialContracts)
                db.serviceTicketDao().insertAll(SampleData.initialTickets)
                db.meterReadingDao().insertAll(SampleData.initialReadings)
                db.consumableInventoryDao().insertAll(SampleData.initialInventory)
                db.tonerQuickRequestDao().insertAll(SampleData.initialTonerRequests)
            }
        }
    }

    // Search and Filters
    val searchQuery = MutableStateFlow("")
    val selectedBrandFilter = MutableStateFlow("TODOS") // TODOS, Ricoh, Xerox, HP, Kyocera, Konica Minolta, Brother, Canon
    val selectedStatusFilter = MutableStateFlow("TODOS") // TODOS, OPERATIVA, FALLA_CRITICA, MANTENIMIENTO_PENDIENTE, TONER_BAJO, EN_BODEGA

    // Navigation & Selection State
    val selectedAssetId = MutableStateFlow<String?>("AST-8492")
    val selectedTicketId = MutableStateFlow<String?>("TCK-1048")
    val selectedContractId = MutableStateFlow<String?>("CTR-2024-001")

    // UI Snackbars / Alerts
    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage.asStateFlow()

    fun showSnackbar(msg: String) {
        _snackBarMessage.value = msg
    }

    fun clearSnackbar() {
        _snackBarMessage.value = null
    }

    // Filtered Assets State
    val filteredAssets: StateFlow<List<PrinterAssetEntity>> = combine(
        repository.allAssets,
        searchQuery,
        selectedBrandFilter,
        selectedStatusFilter
    ) { assets, query, brand, status ->
        assets.filter { asset ->
            val matchesQuery = query.isBlank() ||
                    asset.model.contains(query, ignoreCase = true) ||
                    asset.brand.contains(query, ignoreCase = true) ||
                    asset.serialNumber.contains(query, ignoreCase = true) ||
                    asset.clientName.contains(query, ignoreCase = true) ||
                    asset.department.contains(query, ignoreCase = true) ||
                    (asset.ipAddress?.contains(query, ignoreCase = true) == true) ||
                    asset.id.contains(query, ignoreCase = true)

            val matchesBrand = brand == "TODOS" || asset.brand.equals(brand, ignoreCase = true)
            val matchesStatus = status == "TODOS" || asset.status.equals(status, ignoreCase = true)

            matchesQuery && matchesBrand && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Assets
    val allAssets: StateFlow<List<PrinterAssetEntity>> = repository.allAssets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Contracts
    val allContracts: StateFlow<List<LeasingContractEntity>> = repository.allContracts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Tickets
    val allTickets: StateFlow<List<ServiceTicketEntity>> = repository.allTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTickets: StateFlow<List<ServiceTicketEntity>> = repository.activeTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Readings
    val allReadings: StateFlow<List<MeterReadingEntity>> = repository.allReadings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Inventory
    val allInventory: StateFlow<List<ConsumableInventoryEntity>> = repository.allInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Pending Quick Toner Requests
    val pendingTonerRequests: StateFlow<List<TonerQuickRequestEntity>> = repository.pendingTonerRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Action: Fast QR scan lookup
    fun lookupAssetByQr(qrText: String, onFound: (PrinterAssetEntity) -> Unit, onNotFound: () -> Unit) {
        viewModelScope.launch {
            val asset = repository.getAssetByQrOrSerial(qrText.trim())
            if (asset != null) {
                selectedAssetId.value = asset.id
                onFound(asset)
            } else {
                onNotFound()
            }
        }
    }

    // Action: Update Ticket Workflow Status
    fun updateTicketStatus(ticketId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateTicketStatus(ticketId, newStatus)
            showSnackbar("Estado del ticket actualizado a $newStatus")
        }
    }

    // Action: GPS Arrival Check-in
    fun registerGpsArrival(ticketId: String, lat: Double = -33.4172, lng: Double = -70.6052) {
        viewModelScope.launch {
            repository.registerGpsArrival(ticketId, lat, lng)
            showSnackbar("✓ Check-in GPS verificado en sede. Estado: EN ATENCIÓN")
        }
    }

    // Action: Sign and Close Ticket
    fun signAndCloseTicket(
        ticketId: String,
        signatureBase64: String,
        signerName: String,
        signerRole: String,
        signerDni: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.signAndCloseTicket(
                id = ticketId,
                signatureBase64 = signatureBase64,
                signerName = signerName,
                signerRole = signerRole,
                signerDni = signerDni,
                notes = notes
            )
            showSnackbar("✓ Acta de servicio firmada y ticket cerrado exitosamente.")
        }
    }

    // Action: Submit New Meter Reading
    fun submitMeterReading(
        printerId: String,
        contractId: String,
        monoCounter: Long,
        colorCounter: Long,
        source: String = "OCR_CAMERA",
        onCompleted: (MeterReadingEntity) -> Unit
    ) {
        viewModelScope.launch {
            val reading = repository.recordMeterReading(
                printerId = printerId,
                contractId = contractId,
                monoCounter = monoCounter,
                colorCounter = colorCounter,
                source = source
            )
            if (reading.auditFlag == "WARNING_DECREASE") {
                showSnackbar("⚠️ Lectura guardada con alerta: Contador actual inferior al anterior.")
            } else if (reading.auditFlag == "WARNING_HIGH_SPIKE") {
                showSnackbar("⚠️ Lectura guardada con alerta: Salto atípico de consumo (>300%).")
            } else {
                showSnackbar("✓ Lectura conciliada correctamente.")
            }
            onCompleted(reading)
        }
    }

    // Action: Fast 1-Click Toner Request
    fun requestQuickToner(asset: PrinterAssetEntity, colors: String) {
        viewModelScope.launch {
            repository.requestQuickToner(
                printerId = asset.id,
                printerModel = "${asset.brand} ${asset.model}",
                clientName = asset.clientName,
                branchLocation = "${asset.branchLocation} - ${asset.department}",
                requestedColors = colors
            )
            showSnackbar("✓ Solicitud de tóner enviada a despacho express.")
        }
    }

    // Action: Update Toner Request Status
    fun updateTonerRequestStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateTonerRequestStatus(id, status)
            showSnackbar("✓ Estado de despacho actualizado a $status.")
        }
    }

    // Action: Transfer Stock from Central to Van
    fun transferStockToVan(itemId: String, quantity: Int) {
        viewModelScope.launch {
            val ok = repository.transferToVan(itemId, quantity)
            if (ok) {
                showSnackbar("✓ $quantity unidad(es) transferidas a la camioneta del técnico.")
            } else {
                showSnackbar("Error: Stock insuficiente en almacén central.")
            }
        }
    }

    // Action: Consume from Van
    fun consumeFromVan(itemId: String, quantity: Int) {
        viewModelScope.launch {
            val ok = repository.consumeFromVan(itemId, quantity)
            if (ok) {
                showSnackbar("✓ $quantity unidad(es) descontadas de camioneta.")
            } else {
                showSnackbar("Error: Stock insuficiente en la camioneta.")
            }
        }
    }

    // Action: Create New Ticket
    fun createServiceTicket(
        printer: PrinterAssetEntity,
        priority: String,
        category: String,
        errorCode: String?,
        reportedIssue: String
    ) {
        viewModelScope.launch {
            val ticket = ServiceTicketEntity(
                id = "TCK-${UUID.randomUUID().toString().take(6).uppercase()}",
                ticketNumber = "TCK-2024-${(1050..9999).random()}",
                printerId = printer.id,
                printerModel = "${printer.brand} ${printer.model}",
                clientName = printer.clientName,
                branchLocation = "${printer.branchLocation} (${printer.department})",
                technicianId = "TECH-07",
                technicianName = "Carlos Mendoza (Líder MPS)",
                priority = priority,
                status = "ABIERTO",
                incidentCategory = category,
                manufacturerErrorCode = errorCode,
                reportedIssue = reportedIssue,
                diagnosisNotes = null,
                serviceDate = System.currentTimeMillis()
            )
            repository.insertTicket(ticket)
            repository.updateAssetStatus(printer.id, if (priority == "URGENTE") "FALLA_CRITICA" else "MANTENIMIENTO_PENDIENTE")
            showSnackbar("✓ Ticket de servicio ${ticket.ticketNumber} generado.")
        }
    }

    // Action: Trigger Manual Sync via WorkManager
    fun triggerManualSync() {
        SyncManager.triggerImmediateSync(getApplication())
        showSnackbar("⏳ Sincronización en segundo plano iniciada (WorkManager)...")
    }
}
