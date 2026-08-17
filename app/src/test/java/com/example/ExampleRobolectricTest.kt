package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.entity.LeasingContractEntity
import com.example.data.entity.ServiceTicketEntity
import com.example.domain.BillingEngine
import com.example.domain.DocumentGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("PrintOps Manager Pro", appName)
    }

    @Test
    fun `test billing engine calculation for rent and excess model`() {
        val contract = LeasingContractEntity(
            id = "CTR-TEST-1",
            contractNumber = "TEST-001",
            clientId = "CLI-1",
            clientName = "Empresa Test",
            billingModel = "RENTA_MAS_EXCEDENTES",
            baseMonthlyFee = 100.0,
            includedMonoPages = 2000,
            includedColorPages = 500,
            costPerExcessMono = 0.010,
            costPerExcessColor = 0.050,
            billingDayOfMonth = 30,
            slaHours = 4,
            startDate = 1000L,
            endDate = 2000L,
            status = "ACTIVO"
        )

        // Previous: mono 10000, color 5000 -> Current: mono 13000 (+3000), color 5700 (+700)
        // Included: 2000 mono, 500 color -> Excess: 1000 mono, 200 color
        val result = BillingEngine.calculateSettlement(
            contract = contract,
            currentMono = 13000,
            currentColor = 5700,
            previousMono = 10000,
            previousColor = 5000
        )

        assertEquals(100.0, result.baseMonthlyFee, 0.01)
        assertEquals(1000L, result.excessMonoPages)
        assertEquals(10.0, result.excessMonoCost, 0.01) // 1000 * 0.01
        assertEquals(200L, result.excessColorPages)
        assertEquals(10.0, result.excessColorCost, 0.01) // 200 * 0.05
        assertEquals(120.0, result.subtotal, 0.01) // 100 + 10 + 10
        assertEquals(22.8, result.taxAmount, 0.01) // 120 * 0.19
        assertEquals(142.8, result.totalInvoice, 0.01)
    }

    @Test
    fun `test billing engine calculation for click-only model`() {
        val contract = LeasingContractEntity(
            id = "CTR-TEST-2",
            contractNumber = "TEST-002",
            clientId = "CLI-2",
            clientName = "Empresa Clic",
            billingModel = "COSTO_POR_CLIC",
            baseMonthlyFee = 0.0,
            includedMonoPages = 0,
            includedColorPages = 0,
            costPerExcessMono = 0.015,
            costPerExcessColor = 0.060,
            billingDayOfMonth = 30,
            slaHours = 2,
            startDate = 1000L,
            endDate = 2000L,
            status = "ACTIVO"
        )

        val result = BillingEngine.calculateSettlement(
            contract = contract,
            currentMono = 4000,
            currentColor = 1000,
            previousMono = 0,
            previousColor = 0
        )

        assertEquals(0.0, result.baseMonthlyFee, 0.01)
        assertEquals(60.0, result.excessMonoCost, 0.01) // 4000 * 0.015
        assertEquals(60.0, result.excessColorCost, 0.01) // 1000 * 0.060
        assertEquals(120.0, result.subtotal, 0.01)
    }

    @Test
    fun `test service act document generator output`() {
        val ticket = ServiceTicketEntity(
            id = "TCK-99",
            ticketNumber = "TCK-2024-9999",
            printerId = "AST-1",
            printerModel = "Ricoh IM C3000",
            clientName = "Banco de Prueba",
            branchLocation = "Piso 5",
            technicianId = "TECH-1",
            technicianName = "Juan Técnico",
            priority = "URGENTE",
            status = "CERRADO",
            incidentCategory = "ATASCO_PAPEL",
            manufacturerErrorCode = "SC-542",
            reportedIssue = "Fallo de fusor",
            diagnosisNotes = "Cambio de rodillo completado con éxito",
            checklistOpticsCleaned = true,
            checklistRollersInspected = true,
            checklistFuserChecked = true,
            checklistCmykPatternPrinted = true,
            clientSignerName = "Mario Lopez",
            signerRole = "Supervisor TI",
            signerDni = "11.222.333-4",
            serviceDate = 100000L
        )

        val actText = DocumentGenerator.generateServiceActText(ticket, null)
        assertTrue(actText.contains("ACTA DE SERVICIO TÉCNICO"))
        assertTrue(actText.contains("TCK-2024-9999"))
        assertTrue(actText.contains("Mario Lopez"))
        assertTrue(actText.contains("Supervisor TI"))
    }

    @Test
    fun `test sync worker and manager constants`() {
        assertEquals("PrintOpsPeriodicDataSync", com.example.work.SyncManager.PERIODIC_SYNC_WORK_NAME)
        assertEquals("PrintOpsImmediateDataSync", com.example.work.SyncManager.ONE_TIME_SYNC_WORK_NAME)
        assertEquals("sync_status", com.example.work.SyncWorker.KEY_SYNC_STATUS)
        assertEquals("sync_timestamp", com.example.work.SyncWorker.KEY_SYNC_TIMESTAMP)
        assertEquals("records_synced", com.example.work.SyncWorker.KEY_RECORDS_SYNCED)
        assertEquals("SUCCESS", com.example.work.SyncWorker.STATUS_SUCCESS)
    }

    @Test
    fun `test Hilt DatabaseModule providers`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = com.example.di.DatabaseModule.provideAppDatabase(context)
        assertNotNull(db)

        val assetDao = com.example.di.DatabaseModule.providePrinterAssetDao(db)
        assertNotNull(assetDao)

        val contractDao = com.example.di.DatabaseModule.provideLeasingContractDao(db)
        assertNotNull(contractDao)

        val ticketDao = com.example.di.DatabaseModule.provideServiceTicketDao(db)
        assertNotNull(ticketDao)

        val readingDao = com.example.di.DatabaseModule.provideMeterReadingDao(db)
        assertNotNull(readingDao)

        val inventoryDao = com.example.di.DatabaseModule.provideConsumableInventoryDao(db)
        assertNotNull(inventoryDao)

        val tonerDao = com.example.di.DatabaseModule.provideTonerQuickRequestDao(db)
        assertNotNull(tonerDao)

        val repo = com.example.di.DatabaseModule.providePrintOpsRepository(
            assetDao, contractDao, ticketDao, readingDao, inventoryDao, tonerDao
        )
        assertNotNull(repo)
    }
}
