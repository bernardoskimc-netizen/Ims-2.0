package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PrinterAssetEntity::class,
        LeasingContractEntity::class,
        ServiceTicketEntity::class,
        MeterReadingEntity::class,
        ConsumableInventoryEntity::class,
        TonerQuickRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun printerAssetDao(): PrinterAssetDao
    abstract fun leasingContractDao(): LeasingContractDao
    abstract fun serviceTicketDao(): ServiceTicketDao
    abstract fun meterReadingDao(): MeterReadingDao
    abstract fun consumableInventoryDao(): ConsumableInventoryDao
    abstract fun tonerQuickRequestDao(): TonerQuickRequestDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "printops_manager_pro.db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "printops_manager_pro.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database)
                    }
                }
            }

            suspend fun populateDatabase(db: AppDatabase) {
                db.printerAssetDao().insertAll(SampleData.initialPrinters)
                db.leasingContractDao().insertAll(SampleData.initialContracts)
                db.serviceTicketDao().insertAll(SampleData.initialTickets)
                db.meterReadingDao().insertAll(SampleData.initialReadings)
                db.consumableInventoryDao().insertAll(SampleData.initialInventory)
                db.tonerQuickRequestDao().insertAll(SampleData.initialTonerRequests)
            }
        }
    }
}
