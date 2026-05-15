package com.logiflow.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.logiflow.data.local.dao.*
import com.logiflow.data.local.entity.*

@Database(
    entities = [
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        DeliveryOrderEntity::class,
        StockItemEntity::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun invoiceDao(): InvoiceDao
    abstract fun deliveryOrderDao(): DeliveryOrderDao
    abstract fun stockDao(): StockDao

    companion object {
        const val DATABASE_NAME = "logiflow_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
