package com.example.data.repository

import com.example.data.local.WeatherCacheDao
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.OpenMeteoApi
import com.example.domain.DailyWeatherDay
import com.example.domain.WeatherSnapshot
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

sealed class WeatherLoadResult {
    data class Success(val snapshot: WeatherSnapshot) : WeatherLoadResult()
    data class Error(val messageKey: WeatherErrorReason) : WeatherLoadResult()
}

enum class WeatherErrorReason {
    NETWORK_UNAVAILABLE_NO_CACHE
}

class WeatherRepository(
    private val openMeteoApi: OpenMeteoApi,
    private val weatherCacheDao: WeatherCacheDao,
    moshi: Moshi
) {
    private val forecastListAdapter: JsonAdapter<List<DailyWeatherDay>> = moshi.adapter(
        Types.newParameterizedType(List::class.java, DailyWeatherDay::class.java)
    )

    suspend fun loadWeather(
        cacheKey: String,
        latitude: Double,
        longitude: Double,
        locationLabelEn: String,
        locationLabelKn: String
    ): WeatherLoadResult {
        return try {
            val response = openMeteoApi.getForecast(latitude = latitude, longitude = longitude)
            val current = response.current
            val daily = response.daily
            if (current == null || daily == null || daily.time.isEmpty()) {
                return fallbackToCache(cacheKey)
            }

            val days = daily.time.indices.map { i ->
                DailyWeatherDay(
                    dateIso = daily.time[i],
                    weatherCode = daily.weatherCode.getOrElse(i) { 0 },
                    tempMaxC = daily.temperature2mMax.getOrElse(i) { current.temperature2m ?: 0.0 },
                    tempMinC = daily.temperature2mMin.getOrElse(i) { current.temperature2m ?: 0.0 },
                    rainChancePercent = daily.precipitationProbabilityMax.getOrNull(i) ?: 0
                )
            }

            val now = System.currentTimeMillis()
            val snapshot = WeatherSnapshot(
                locationLabelEn = locationLabelEn,
                locationLabelKn = locationLabelKn,
                temperatureC = current.temperature2m ?: days.first().tempMaxC,
                humidityPercent = current.relativeHumidity2m ?: 0,
                windSpeedKmh = current.windSpeed10m ?: 0.0,
                weatherCode = current.weatherCode ?: days.first().weatherCode,
                todayRainChancePercent = days.firstOrNull()?.rainChancePercent ?: 0,
                forecastDays = days,
                fetchedAtMillis = now,
                isFromCache = false
            )

            weatherCacheDao.upsert(
                WeatherCacheEntity(
                    cacheKey = cacheKey,
                    locationLabelEn = locationLabelEn,
                    locationLabelKn = locationLabelKn,
                    temperatureC = snapshot.temperatureC,
                    humidityPercent = snapshot.humidityPercent,
                    windSpeedKmh = snapshot.windSpeedKmh,
                    weatherCode = snapshot.weatherCode,
                    todayRainChancePercent = snapshot.todayRainChancePercent,
                    forecastJson = forecastListAdapter.toJson(days),
                    fetchedAtMillis = now
                )
            )
            WeatherLoadResult.Success(snapshot)
        } catch (_: Exception) {
            fallbackToCache(cacheKey)
        }
    }

    suspend fun loadCachedOnly(cacheKey: String): WeatherSnapshot? {
        val cached = weatherCacheDao.getByKey(cacheKey) ?: weatherCacheDao.getLatest() ?: return null
        return cached.toSnapshot()
    }

    private suspend fun fallbackToCache(cacheKey: String): WeatherLoadResult {
        val cached = weatherCacheDao.getByKey(cacheKey) ?: weatherCacheDao.getLatest()
        return if (cached != null) {
            WeatherLoadResult.Success(cached.toSnapshot())
        } else {
            WeatherLoadResult.Error(WeatherErrorReason.NETWORK_UNAVAILABLE_NO_CACHE)
        }
    }

    private fun WeatherCacheEntity.toSnapshot(): WeatherSnapshot {
        val days = runCatching { forecastListAdapter.fromJson(forecastJson) }.getOrNull().orEmpty()
        return WeatherSnapshot(
            locationLabelEn = locationLabelEn,
            locationLabelKn = locationLabelKn,
            temperatureC = temperatureC,
            humidityPercent = humidityPercent,
            windSpeedKmh = windSpeedKmh,
            weatherCode = weatherCode,
            todayRainChancePercent = todayRainChancePercent,
            forecastDays = days,
            fetchedAtMillis = fetchedAtMillis,
            isFromCache = true
        )
    }
}
