package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getByKey(key: String): WeatherCacheEntity?

    @Query("SELECT * FROM weather_cache ORDER BY fetchedAtMillis DESC LIMIT 1")
    suspend fun getLatest(): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WeatherCacheEntity)
}

@Dao
interface MandiPriceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MandiPriceEntity>)

    @Query("SELECT * FROM mandi_prices WHERE commodity = :commodity ORDER BY arrivalEpochDay DESC, modalPrice DESC")
    suspend fun getByCommodity(commodity: String): List<MandiPriceEntity>

    @Query("SELECT * FROM mandi_prices WHERE commodity = :commodity ORDER BY arrivalEpochDay DESC, modalPrice DESC")
    fun observeByCommodity(commodity: String): Flow<List<MandiPriceEntity>>

    @Query("SELECT * FROM mandi_prices ORDER BY fetchedAtMillis DESC LIMIT 200")
    fun observeRecentAll(): Flow<List<MandiPriceEntity>>
}

@Dao
interface PriceAlertDao {
    @Query("SELECT * FROM price_alerts ORDER BY createdAtMillis DESC")
    fun observeAlerts(): Flow<List<PriceAlertEntity>>

    @Query("SELECT * FROM price_alerts")
    suspend fun getAllAlerts(): List<PriceAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlert(alert: PriceAlertEntity)

    @Query("DELETE FROM price_alerts WHERE cropId = :cropId")
    suspend fun deleteAlert(cropId: String)
}

@Dao
interface SoilReadingDao {
    @Query("SELECT * FROM soil_readings ORDER BY createdAtMillis DESC LIMIT 10")
    fun observeReadings(): Flow<List<SoilReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: SoilReadingEntity)

    @Query("DELETE FROM soil_readings WHERE id = :id")
    suspend fun deleteReading(id: Int)
}
