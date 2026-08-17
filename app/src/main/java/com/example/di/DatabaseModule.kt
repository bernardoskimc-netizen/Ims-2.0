package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.dao.ConsumableInventoryDao
import com.example.data.dao.LeasingContractDao
import com.example.data.dao.MeterReadingDao
import com.example.data.dao.PrinterAssetDao
import com.example.data.dao.ServiceTicketDao
import com.example.data.dao.TonerQuickRequestDao
import com.example.data.repository.PrintOpsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module for providing Room Database and individual DAOs as dependencies
 * throughout the application with SingletonComponent lifecycle.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    fun providePrinterAssetDao(database: AppDatabase): PrinterAssetDao {
        return database.printerAssetDao()
    }

    @Provides
    fun provideLeasingContractDao(database: AppDatabase): LeasingContractDao {
        return database.leasingContractDao()
    }

    @Provides
    fun provideServiceTicketDao(database: AppDatabase): ServiceTicketDao {
        return database.serviceTicketDao()
    }

    @Provides
    fun provideMeterReadingDao(database: AppDatabase): MeterReadingDao {
        return database.meterReadingDao()
    }

    @Provides
    fun provideConsumableInventoryDao(database: AppDatabase): ConsumableInventoryDao {
        return database.consumableInventoryDao()
    }

    @Provides
    fun provideTonerQuickRequestDao(database: AppDatabase): TonerQuickRequestDao {
        return database.tonerQuickRequestDao()
    }

    @Provides
    @Singleton
    fun providePrintOpsRepository(
        printerAssetDao: PrinterAssetDao,
        leasingContractDao: LeasingContractDao,
        serviceTicketDao: ServiceTicketDao,
        meterReadingDao: MeterReadingDao,
        consumableInventoryDao: ConsumableInventoryDao,
        tonerQuickRequestDao: TonerQuickRequestDao
    ): PrintOpsRepository {
        return PrintOpsRepository(
            printerAssetDao = printerAssetDao,
            leasingContractDao = leasingContractDao,
            serviceTicketDao = serviceTicketDao,
            meterReadingDao = meterReadingDao,
            consumableInventoryDao = consumableInventoryDao,
            tonerQuickRequestDao = tonerQuickRequestDao
        )
    }
}
