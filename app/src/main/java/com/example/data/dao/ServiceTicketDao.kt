package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ServiceTicketEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceTicketDao {
    @Query("SELECT * FROM service_tickets ORDER BY serviceDate DESC")
    fun getAllTickets(): Flow<List<ServiceTicketEntity>>

    @Query("SELECT * FROM service_tickets WHERE id = :id")
    fun getTicketById(id: String): Flow<ServiceTicketEntity?>

    @Query("SELECT * FROM service_tickets WHERE printerId = :printerId ORDER BY serviceDate DESC")
    fun getTicketsForPrinter(printerId: String): Flow<List<ServiceTicketEntity>>

    @Query("SELECT * FROM service_tickets WHERE status != 'CERRADO' ORDER BY priority ASC, serviceDate DESC")
    fun getActiveTickets(): Flow<List<ServiceTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: ServiceTicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tickets: List<ServiceTicketEntity>)

    @Update
    suspend fun updateTicket(ticket: ServiceTicketEntity)

    @Query("UPDATE service_tickets SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE service_tickets SET status = :status, arrivedAtLocationDate = :arrivedDate, arrivalLatitude = :lat, arrivalLongitude = :lng WHERE id = :id")
    suspend fun updateArrival(id: String, status: String, arrivedDate: Long, lat: Double, lng: Double)

    @Query("UPDATE service_tickets SET status = 'CERRADO', clientSignatureBase64 = :sig, clientSignerName = :name, signerRole = :role, signerDni = :dni, completedDate = :completedDate, diagnosisNotes = :notes WHERE id = :id")
    suspend fun signAndCloseTicket(id: String, sig: String, name: String, role: String, dni: String, completedDate: Long, notes: String)

    @Query("DELETE FROM service_tickets WHERE id = :id")
    suspend fun deleteTicket(id: String)
}
