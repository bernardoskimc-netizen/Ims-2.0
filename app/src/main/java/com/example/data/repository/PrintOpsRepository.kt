package com.example.data.repository

import com.example.data.AppDatabase
import com.example.data.dao.ConsumableInventoryDao
import com.example.data.dao.LeasingContractDao
import com.example.data.dao.MeterReadingDao
import com.example.data.dao.PrinterAssetDao
import com.example.data.dao.ServiceTicketDao
import com.example.data.dao.TonerQuickRequestDao
import com.example.data.entity.ConsumableInventoryEntity
import com.example.data.entity.LeasingContractEntity
import com.example.data.entity.MeterReadingEntity
import com.example.data.entity.PrinterAssetEntity
import com.example.data.entity.ServiceTicketEntity
import com.example.data.entity.TonerQuickRequestEntity
import com.example.domain.BillingCalculationResult
import com.example.domain.BillingEngine
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PrintOpsRepository(
    private val printerAssetDao: PrinterAssetDao,
    private val leasingContractDao: LeasingContractDao,
    private val serviceTicketDao: ServiceTicketDao,
    private val meterReadingDao: MeterReadingDao,
    private val consumableInventoryDao: ConsumableInventoryDao,
    private val tonerQuickRequestDao: TonerQuickRequestDao
) {
    // Secondary constructor for direct AppDatabase injection
    constructor(db: AppDatabase) : this(
        printerAssetDao = db.printerAssetDao(),
        leasingContractDao = db.leasingContractDao(),
        serviceTicketDao = db.serviceTicketDao(),
        meterReadingDao = db.meterReadingDao(),
        consumableInventoryDao = db.consumableInventoryDao(),
        tonerQuickRequestDao = db.tonerQuickRequestDao()
    )

    // Assets Flow
    val allAssets: Flow<List<PrinterAssetEntity>> = printerAssetDao.getAllAssets()

    fun getAssetById(id: String): Flow<PrinterAssetEntity?> = printerAssetDao.getAssetById(id)

    suspend fun getAssetByIdDirect(id: String): PrinterAssetEntity? = printerAssetDao.getAssetByIdDirect(id)

    suspend fun getAssetByQrOrSerial(query: String): PrinterAssetEntity? = printerAssetDao.getAssetByQrOrSerial(query)

    suspend fun insertAsset(asset: PrinterAssetEntity) = printerAssetDao.insertAsset(asset)

    suspend fun updateAsset(asset: PrinterAssetEntity) = printerAssetDao.updateAsset(asset)

    suspend fun updateAssetCounters(id: String, mono: Long, color: Long) {
        printerAssetDao.updateCounters(id, mono, color, System.currentTimeMillis())
    }

    suspend fun updateAssetStatus(id: String, status: String) {
        printerAssetDao.updateStatus(id, status)
    }

    suspend fun updateTonerLevels(id: String, k: Int, c: Int?, m: Int?, y: Int?, waste: Int) {
        printerAssetDao.updateTonerLevels(id, k, c, m, y, waste)
    }

    // Contracts Flow
    val allContracts: Flow<List<LeasingContractEntity>> = leasingContractDao.getAllContracts()

    fun getContractById(id: String): Flow<LeasingContractEntity?> = leasingContractDao.getContractById(id)

    suspend fun getContractByIdDirect(id: String): LeasingContractEntity? = leasingContractDao.getContractByIdDirect(id)

    suspend fun insertContract(contract: LeasingContractEntity) = leasingContractDao.insertContract(contract)

    suspend fun updateContract(contract: LeasingContractEntity) = leasingContractDao.updateContract(contract)

    // Tickets Flow
    val allTickets: Flow<List<ServiceTicketEntity>> = serviceTicketDao.getAllTickets()
    val activeTickets: Flow<List<ServiceTicketEntity>> = serviceTicketDao.getActiveTickets()

    fun getTicketById(id: String): Flow<ServiceTicketEntity?> = serviceTicketDao.getTicketById(id)

    fun getTicketsForPrinter(printerId: String): Flow<List<ServiceTicketEntity>> = serviceTicketDao.getTicketsForPrinter(printerId)

    suspend fun insertTicket(ticket: ServiceTicketEntity) = serviceTicketDao.insertTicket(ticket)

    suspend fun updateTicket(ticket: ServiceTicketEntity) = serviceTicketDao.updateTicket(ticket)

    suspend fun updateTicketStatus(id: String, status: String) {
        serviceTicketDao.updateStatus(id, status)
    }

    suspend fun registerGpsArrival(id: String, lat: Double, lng: Double) {
        serviceTicketDao.updateArrival(id, "EN_ATENCION", System.currentTimeMillis(), lat, lng)
    }

    suspend fun signAndCloseTicket(
        id: String,
        signatureBase64: String,
        signerName: String,
        signerRole: String,
        signerDni: String,
        notes: String
    ) {
        serviceTicketDao.signAndCloseTicket(
            id = id,
            sig = signatureBase64,
            name = signerName,
            role = signerRole,
            dni = signerDni,
            completedDate = System.currentTimeMillis(),
            notes = notes
        )
    }

    // Meter Readings Flow
    val allReadings: Flow<List<MeterReadingEntity>> = meterReadingDao.getAllReadings()

    fun getReadingsForPrinter(printerId: String): Flow<List<MeterReadingEntity>> = meterReadingDao.getReadingsForPrinter(printerId)

    suspend fun recordMeterReading(
        printerId: String,
        contractId: String,
        monoCounter: Long,
        colorCounter: Long,
        source: String,
        photoUri: String? = null
    ): MeterReadingEntity {
        val printer = printerAssetDao.getAssetByIdDirect(printerId)
        val contract = leasingContractDao.getContractByIdDirect(contractId)

        val prevMono = printer?.currentMonoCounter ?: 0L
        val prevColor = printer?.currentColorCounter ?: 0L

        val calculation = if (contract != null) {
            BillingEngine.calculateSettlement(contract, monoCounter, colorCounter, prevMono, prevColor)
        } else null

        val auditFlag = when {
            calculation?.fraudWarningDecrease == true -> "WARNING_DECREASE"
            calculation?.fraudWarningHighSpike == true -> "WARNING_HIGH_SPIKE"
            else -> "OK"
        }

        val reading = MeterReadingEntity(
            id = "RDG-${UUID.randomUUID().toString().take(8).uppercase()}",
            printerId = printerId,
            contractId = contractId,
            readingDate = System.currentTimeMillis(),
            monoCounter = monoCounter,
            colorCounter = colorCounter,
            source = source,
            photoUri = photoUri,
            monoPagesDiff = calculation?.actualMonoPages ?: (monoCounter - prevMono),
            colorPagesDiff = calculation?.actualColorPages ?: (colorCounter - prevColor),
            monoExcess = calculation?.excessMonoPages ?: 0L,
            colorExcess = calculation?.excessColorPages ?: 0L,
            calculatedTotalCost = calculation?.totalInvoice ?: 0.0,
            status = "CONCILIADO",
            auditFlag = auditFlag
        )

        meterReadingDao.insertReading(reading)
        printerAssetDao.updateCounters(printerId, monoCounter, colorCounter, System.currentTimeMillis())

        return reading
    }

    // Consumable Inventory Flow
    val allInventory: Flow<List<ConsumableInventoryEntity>> = consumableInventoryDao.getAllInventory()
    val lowStockInventory: Flow<List<ConsumableInventoryEntity>> = consumableInventoryDao.getLowStockItems()

    suspend fun transferToVan(id: String, quantity: Int): Boolean {
        return consumableInventoryDao.transferToVan(id, quantity) > 0
    }

    suspend fun consumeFromVan(id: String, quantity: Int): Boolean {
        return consumableInventoryDao.consumeFromVan(id, quantity) > 0
    }

    suspend fun restockCentral(id: String, quantity: Int) {
        consumableInventoryDao.restockCentral(id, quantity)
    }

    // Toner Quick Requests Flow
    val allTonerRequests: Flow<List<TonerQuickRequestEntity>> = tonerQuickRequestDao.getAllRequests()
    val pendingTonerRequests: Flow<List<TonerQuickRequestEntity>> = tonerQuickRequestDao.getPendingRequests()

    suspend fun requestQuickToner(
        printerId: String,
        printerModel: String,
        clientName: String,
        branchLocation: String,
        requestedColors: String,
        urgency: String = "ALTA"
    ) {
        val req = TonerQuickRequestEntity(
            id = "TRQ-${UUID.randomUUID().toString().take(6).uppercase()}",
            printerId = printerId,
            printerModel = printerModel,
            clientName = clientName,
            branchLocation = branchLocation,
            requestedColors = requestedColors,
            requestDate = System.currentTimeMillis(),
            urgency = urgency,
            status = "PENDIENTE"
        )
        tonerQuickRequestDao.insertRequest(req)
    }

    suspend fun updateTonerRequestStatus(id: String, status: String) {
        tonerQuickRequestDao.updateStatus(id, status)
    }
}
