package com.example.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Dashboard : Screen("dashboard", "Dashboard")
    object Fleet : Screen("fleet", "Parque")
    object AssetDetail : Screen("asset_detail", "Detalle Activo")
    object Billing : Screen("billing", "Facturación")
    object MeterReading : Screen("meter_reading", "Contadores OCR")
    object FieldTickets : Screen("field_tickets", "Tickets")
    object TicketDetail : Screen("ticket_detail", "Orden de Trabajo")
    object VanInventory : Screen("van_inventory", "Inventario")
}
