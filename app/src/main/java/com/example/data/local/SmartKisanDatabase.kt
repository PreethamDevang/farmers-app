package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WeatherCacheEntity::class,
        MandiPriceEntity::class,
        PriceAlertEntity::class,
        SoilReadingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SmartKisanDatabase : RoomDatabase() {
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun mandiPriceDao(): MandiPriceDao
    abstract fun priceAlertDao(): PriceAlertDao
    abstract fun soilReadingDao(): SoilReadingDao

    companion object {
        @Volatile
        private var INSTANCE: SmartKisanDatabase? = null

        fun getInstance(context: Context): SmartKisanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartKisanDatabase::class.java,
                    "smart_kisan.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
