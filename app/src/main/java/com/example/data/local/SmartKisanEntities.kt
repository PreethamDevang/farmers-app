package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cacheKey: String,
    val locationLabelEn: String,
    val locationLabelKn: String,
    val temperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val todayRainChancePercent: Int,
    val forecastJson: String,
    val fetchedAtMillis: Long
)

@Entity(
    tableName = "mandi_prices",
    primaryKeys = ["commodity", "district", "market", "arrivalDate", "variety"]
)
data class MandiPriceEntity(
    val commodity: String,
    val state: String,
    val district: String,
    val market: String,
    val variety: String,
    val grade: String,
    val arrivalDate: String,
    val arrivalEpochDay: Long,
    val minPrice: Double,
    val maxPrice: Double,
    val modalPrice: Double,
    val fetchedAtMillis: Long
)

@Entity(tableName = "price_alerts")
data class PriceAlertEntity(
    @PrimaryKey val cropId: String,
    val commodityName: String,
    val targetPricePerQuintal: Double,
    val enabled: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "soil_readings")
data class SoilReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ph: Double,
    val nitrogen: Double,
    val phosphorus: Double,
    val potassium: Double,
    val createdAtMillis: Long = System.currentTimeMillis()
)
