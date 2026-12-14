package com.example

import com.example.data.local.AppLanguage
import com.example.data.local.MandiPriceDao
import com.example.data.local.MandiPriceEntity
import com.example.data.local.PriceAlertEntity
import com.example.data.local.WeatherCacheDao
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.AgmarknetApi
import com.example.data.remote.AgmarknetRecordDto
import com.example.data.remote.AgmarknetResponse
import com.example.data.remote.CurrentWeatherDto
import com.example.data.remote.DailyWeatherDto
import com.example.data.remote.NetworkModule
import com.example.data.remote.OpenMeteoApi
import com.example.data.remote.OpenMeteoResponse
import com.example.data.repository.AlertAndSoilRepository
import com.example.data.repository.MandiDataStatus
import com.example.data.repository.MandiRepository
import com.example.data.repository.WeatherErrorReason
import com.example.data.repository.WeatherLoadResult
import com.example.data.repository.WeatherRepository
import com.example.domain.FarmingAdviceEngine
import com.example.domain.SoilLevel
import com.example.ui.strings.BilingualStrings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SmartKisanUnitTests {

    private class InMemoryWeatherDao : WeatherCacheDao {
        private val store = mutableMapOf<String, WeatherCacheEntity>()
        override suspend fun getByKey(key: String): WeatherCacheEntity? = store[key]
        override suspend fun getLatest(): WeatherCacheEntity? = store.values.maxByOrNull { it.fetchedAtMillis }
        override suspend fun upsert(entity: WeatherCacheEntity) {
            store[entity.cacheKey] = entity
        }
    }

    private class InMemoryMandiDao : MandiPriceDao {
        private val flow = MutableStateFlow<List<MandiPriceEntity>>(emptyList())
        override suspend fun upsertAll(items: List<MandiPriceEntity>) {
            val map = flow.value.associateBy { listOf(it.commodity, it.district, it.market, it.arrivalDate, it.variety) }.toMutableMap()
            items.forEach { item ->
                map[listOf(item.commodity, item.district, item.market, item.arrivalDate, item.variety)] = item
            }
            flow.value = map.values.toList()
        }
        override suspend fun getByCommodity(commodity: String): List<MandiPriceEntity> =
            flow.value.filter { it.commodity == commodity }.sortedByDescending { it.arrivalEpochDay }
        override fun observeByCommodity(commodity: String): Flow<List<MandiPriceEntity>> =
            flow.map { list -> list.filter { it.commodity == commodity } }
        override fun observeRecentAll(): Flow<List<MandiPriceEntity>> = flow
    }

    // Test Case 1: Weather loads from Open-Meteo and generates rain farming tip
    @Test
    fun testCase1_weatherLoadsAndGeneratesFarmingTips() = runTest {
        val fakeOpenMeteo = object : OpenMeteoApi {
            override suspend fun getForecast(
                latitude: Double,
                longitude: Double,
                current: String,
                daily: String,
                forecastDays: Int,
                timezone: String
            ) = OpenMeteoResponse(
                latitude = latitude,
                longitude = longitude,
                current = CurrentWeatherDto(
                    temperature2m = 27.5,
                    relativeHumidity2m = 74,
                    windSpeed10m = 12.0,
                    weatherCode = 2
                ),
                daily = DailyWeatherDto(
                    time = listOf("2026-12-14", "2026-12-15"),
                    weatherCode = listOf(2, 63),
                    temperature2mMax = listOf(29.0, 26.0),
                    temperature2mMin = listOf(19.0, 18.5),
                    precipitationProbabilityMax = listOf(20, 80)
                )
            )
        }

        val repo = WeatherRepository(fakeOpenMeteo, InMemoryWeatherDao(), NetworkModule.createMoshi())
        val result = repo.loadWeather("taluk_mysuru", 12.29, 76.63, "Mysuru", "ಮೈಸೂರು")

        assertTrue(result is WeatherLoadResult.Success)
        val snapshot = (result as WeatherLoadResult.Success).snapshot
        assertEquals(27.5, snapshot.temperatureC, 0.01)
        assertEquals(false, snapshot.isFromCache)
        assertEquals(2, snapshot.forecastDays.size)

        val tips = FarmingAdviceEngine.generateWeatherTips(snapshot)
        assertTrue(tips.any { it.id == "rain_alert" })
    }

    // Test Case 2: Mandi prices load from Agmarknet and select Best Nearby Market
    @Test
    fun testCase2_mandiPricesLoadAndSuggestBestMarket() = runTest {
        val fakeAgmarknet = object : AgmarknetApi {
            override suspend fun getDailyMandiPrices(
                apiKey: String,
                format: String,
                limit: Int,
                state: String,
                commodity: String?,
                district: String?
            ) = AgmarknetResponse(
                records = listOf(
                    AgmarknetRecordDto(
                        state = "Karnataka",
                        district = "Mysore",
                        market = "Mysore (Bandipalya)",
                        commodity = "Tomato",
                        variety = "Hybrid",
                        grade = "FAQ",
                        arrivalDate = "14/12/2026",
                        minPrice = "1200",
                        maxPrice = "1800",
                        modalPrice = "1500"
                    ),
                    AgmarknetRecordDto(
                        state = "Karnataka",
                        district = "Kolar",
                        market = "Kolar",
                        commodity = "Tomato",
                        variety = "Hybrid",
                        grade = "FAQ",
                        arrivalDate = "14/12/2026",
                        minPrice = "1700",
                        maxPrice = "2300",
                        modalPrice = "2100"
                    )
                )
            )
        }

        val repo = MandiRepository(fakeAgmarknet, InMemoryMandiDao()) { "valid-test-key" }
        val result = repo.loadMandiPrices("Tomato", "Mysore", "")

        assertEquals(MandiDataStatus.LIVE, result.status)
        assertEquals("Mysore (Bandipalya)", result.selectedMarketRecord?.market)
        assertEquals(1500.0, result.selectedMarketRecord?.modalPrice ?: 0.0, 0.01)
        assertEquals("Kolar", result.bestNearbyMarketRecord?.market)
        assertEquals(2100.0, result.bestNearbyMarketRecord?.modalPrice ?: 0.0, 0.01)
    }

    // Test Case 3: Offline mode returns last saved data and never invents fake numbers when empty
    @Test
    fun testCase3_offlineModeUsesCachedDataAndNeverFakesEmptyData() = runTest {
        val failingWeatherApi = object : OpenMeteoApi {
            override suspend fun getForecast(
                latitude: Double,
                longitude: Double,
                current: String,
                daily: String,
                forecastDays: Int,
                timezone: String
            ): OpenMeteoResponse = throw IOException("Offline")
        }
        val weatherRepo = WeatherRepository(failingWeatherApi, InMemoryWeatherDao(), NetworkModule.createMoshi())

        val emptyWeather = weatherRepo.loadWeather("taluk_kolar", 13.13, 78.12, "Kolar", "ಕೋಲಾರ")
        assertTrue(emptyWeather is WeatherLoadResult.Error)
        assertEquals(WeatherErrorReason.NETWORK_UNAVAILABLE_NO_CACHE, (emptyWeather as WeatherLoadResult.Error).messageKey)

        val failingMandiApi = object : AgmarknetApi {
            override suspend fun getDailyMandiPrices(
                apiKey: String,
                format: String,
                limit: Int,
                state: String,
                commodity: String?,
                district: String?
            ): AgmarknetResponse = throw IOException("Offline")
        }
        val mandiDao = InMemoryMandiDao()
        val mandiRepo = MandiRepository(failingMandiApi, mandiDao) { "valid-test-key" }

        val noCacheMandi = mandiRepo.loadMandiPrices("Onion", "Dharwad", "")
        assertEquals(MandiDataStatus.ERROR_NO_CACHE, noCacheMandi.status)
        assertNull(noCacheMandi.selectedMarketRecord)

        mandiDao.upsertAll(
            listOf(
                MandiPriceEntity(
                    commodity = "Onion",
                    state = "Karnataka",
                    district = "Dharwad",
                    market = "Hubli (Amaragol)",
                    variety = "Telagi",
                    grade = "FAQ",
                    arrivalDate = "13/12/2026",
                    arrivalEpochDay = 20800L,
                    minPrice = 1600.0,
                    maxPrice = 2400.0,
                    modalPrice = 2050.0,
                    fetchedAtMillis = 1700000000000L
                )
            )
        )
        val cachedMandi = mandiRepo.loadMandiPrices("Onion", "Dharwad", "")
        assertEquals(MandiDataStatus.CACHED_OFFLINE, cachedMandi.status)
        assertEquals(2050.0, cachedMandi.selectedMarketRecord?.modalPrice ?: 0.0, 0.01)
    }

    // Test Case 4: Bilingual Kannada (default) and English localization parity
    @Test
    fun testCase4_kannadaAndEnglishStringsComplete() {
        val kn = BilingualStrings.forLanguage(AppLanguage.KANNADA)
        val en = BilingualStrings.forLanguage(AppLanguage.ENGLISH)

        assertEquals("ಸ್ಮಾರ್ಟ್ ಕಿಸಾನ್", kn.appTitle)
        assertEquals("Smart Kisan", en.appTitle)
        assertEquals("ಮುಖಪುಟ", kn.navHome)
        assertEquals("Home", en.navHome)
        assertTrue(kn.weatherErrorNoCache.isNotBlank())
        assertTrue(en.weatherErrorNoCache.isNotBlank())
    }

    // Test Case 5: Price alert triggers when modal price >= target & Soil Tip evaluation
    @Test
    fun testCase5_priceAlertTriggersAndSoilAdviceEvaluates() {
        val alerts = listOf(
            PriceAlertEntity(cropId = "tomato", commodityName = "Tomato", targetPricePerQuintal = 1800.0)
        )
        val prices = listOf(
            MandiPriceEntity(
                commodity = "Tomato",
                state = "Karnataka",
                district = "Kolar",
                market = "Kolar",
                variety = "Hybrid",
                grade = "FAQ",
                arrivalDate = "14/12/2026",
                arrivalEpochDay = 20801L,
                minPrice = 1500.0,
                maxPrice = 2100.0,
                modalPrice = 1950.0,
                fetchedAtMillis = 1700000000000L
            )
        )

        val triggered = AlertAndSoilRepository.evaluateTriggeredAlerts(alerts, prices)
        assertEquals(1, triggered.size)
        assertEquals("Kolar", triggered.first().matchingPrice.market)

        val soil = FarmingAdviceEngine.evaluateSoil(
            ph = 5.4,
            nitrogen = 210.0,
            phosphorus = 18.0,
            potassium = 310.0
        )
        assertEquals(SoilLevel.LOW, soil.phAdvice.level)
        assertEquals(SoilLevel.LOW, soil.nitrogenAdvice.level)
        assertEquals(SoilLevel.MEDIUM, soil.phosphorusAdvice.level)
        assertEquals(SoilLevel.HIGH, soil.potassiumAdvice.level)
    }
}
