package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.MandiPriceDao
import com.example.data.local.MandiPriceEntity
import com.example.data.remote.AgmarknetApi
import com.example.data.remote.AgmarknetRecordDto
import java.text.SimpleDateFormat
import java.util.Locale

enum class MandiDataStatus {
    LIVE,
    CACHED_OFFLINE,
    API_KEY_MISSING_WITH_CACHE,
    API_KEY_MISSING_NO_DATA,
    NO_RECORDS_FOR_SELECTION,
    ERROR_NO_CACHE
}

data class MandiTrendPoint(
    val dateLabel: String,
    val epochDay: Long,
    val modalPrice: Double
)

data class MandiResult(
    val status: MandiDataStatus,
    val selectedMarketRecord: MandiPriceEntity?,
    val availableMarkets: List<String>,
    val bestNearbyMarketRecord: MandiPriceEntity?,
    val trendPoints: List<MandiTrendPoint>,
    val lastUpdatedMillis: Long?
)

class MandiRepository(
    private val agmarknetApi: AgmarknetApi,
    private val mandiPriceDao: MandiPriceDao,
    private val apiKeyProvider: () -> String = { BuildConfig.DATA_GOV_API_KEY }
) {

    suspend fun loadMandiPrices(
        commodity: String,
        districtFilter: String,
        preferredMarket: String
    ): MandiResult {
        val apiKey = apiKeyProvider().trim()
        val hasValidKey = apiKey.isNotEmpty() &&
            apiKey != "YOUR_DATA_GOV_IN_API_KEY" &&
            !apiKey.contains("MY_")

        if (!hasValidKey) {
            val cached = mandiPriceDao.getByCommodity(commodity)
            return if (cached.isNotEmpty()) {
                buildResult(
                    status = MandiDataStatus.API_KEY_MISSING_WITH_CACHE,
                    allCommodityRecords = cached,
                    districtFilter = districtFilter,
                    preferredMarket = preferredMarket
                )
            } else {
                MandiResult(
                    status = MandiDataStatus.API_KEY_MISSING_NO_DATA,
                    selectedMarketRecord = null,
                    availableMarkets = emptyList(),
                    bestNearbyMarketRecord = null,
                    trendPoints = emptyList(),
                    lastUpdatedMillis = null
                )
            }
        }

        return try {
            val stateResponse = agmarknetApi.getDailyMandiPrices(
                apiKey = apiKey,
                limit = 100,
                state = "Karnataka",
                commodity = commodity,
                district = null
            )

            val allDtos = mutableListOf<AgmarknetRecordDto>()
            allDtos += stateResponse.records

            // Also ensure selected district is explicitly queried if not present in top 100 state rows
            val hasDistrictInStateResp = stateResponse.records.any {
                it.district?.equals(districtFilter, ignoreCase = true) == true
            }
            if (!hasDistrictInStateResp) {
                runCatching {
                    agmarknetApi.getDailyMandiPrices(
                        apiKey = apiKey,
                        limit = 50,
                        state = "Karnataka",
                        commodity = commodity,
                        district = districtFilter
                    )
                }.getOrNull()?.records?.let { allDtos += it }
            }

            val now = System.currentTimeMillis()
            val mapped = allDtos.mapNotNull { dto -> dto.toEntity(now) }
            if (mapped.isNotEmpty()) {
                mandiPriceDao.upsertAll(mapped)
            }

            val stored = mandiPriceDao.getByCommodity(commodity)
            if (stored.isEmpty()) {
                MandiResult(
                    status = MandiDataStatus.NO_RECORDS_FOR_SELECTION,
                    selectedMarketRecord = null,
                    availableMarkets = emptyList(),
                    bestNearbyMarketRecord = null,
                    trendPoints = emptyList(),
                    lastUpdatedMillis = null
                )
            } else {
                buildResult(
                    status = if (mapped.isEmpty()) MandiDataStatus.NO_RECORDS_FOR_SELECTION else MandiDataStatus.LIVE,
                    allCommodityRecords = stored,
                    districtFilter = districtFilter,
                    preferredMarket = preferredMarket
                )
            }
        } catch (_: Exception) {
            val cached = mandiPriceDao.getByCommodity(commodity)
            if (cached.isNotEmpty()) {
                buildResult(
                    status = MandiDataStatus.CACHED_OFFLINE,
                    allCommodityRecords = cached,
                    districtFilter = districtFilter,
                    preferredMarket = preferredMarket
                )
            } else {
                MandiResult(
                    status = MandiDataStatus.ERROR_NO_CACHE,
                    selectedMarketRecord = null,
                    availableMarkets = emptyList(),
                    bestNearbyMarketRecord = null,
                    trendPoints = emptyList(),
                    lastUpdatedMillis = null
                )
            }
        }
    }

    suspend fun loadCachedOnly(
        commodity: String,
        districtFilter: String,
        preferredMarket: String
    ): MandiResult? {
        val cached = mandiPriceDao.getByCommodity(commodity)
        if (cached.isEmpty()) return null
        return buildResult(
            status = MandiDataStatus.CACHED_OFFLINE,
            allCommodityRecords = cached,
            districtFilter = districtFilter,
            preferredMarket = preferredMarket
        )
    }

    private fun buildResult(
        status: MandiDataStatus,
        allCommodityRecords: List<MandiPriceEntity>,
        districtFilter: String,
        preferredMarket: String
    ): MandiResult {
        val districtMatches = allCommodityRecords.filter {
            it.district.equals(districtFilter, ignoreCase = true)
        }
        val pool = if (districtMatches.isNotEmpty()) districtMatches else allCommodityRecords

        val latestEpoch = pool.maxOfOrNull { it.arrivalEpochDay } ?: 0L
        val latestPool = pool.filter { it.arrivalEpochDay == latestEpoch }.ifEmpty { pool }

        val availableMarkets = pool.map { it.market }.distinct().sorted()

        val selectedRecord = when {
            preferredMarket.isNotBlank() ->
                pool.firstOrNull { it.market.equals(preferredMarket, ignoreCase = true) }
                    ?: latestPool.firstOrNull()
            else -> latestPool.firstOrNull()
        }

        // Best nearby market: highest modal price on the latest available date across Karnataka records
        val globalLatestEpoch = allCommodityRecords.maxOfOrNull { it.arrivalEpochDay } ?: 0L
        val latestGlobalPool = allCommodityRecords.filter { it.arrivalEpochDay == globalLatestEpoch }
            .ifEmpty { allCommodityRecords }
        val bestNearby = latestGlobalPool.maxByOrNull { it.modalPrice }

        // Build honest chronological trend points for the selected market (or district pool)
        val trendSource = if (selectedRecord != null) {
            allCommodityRecords.filter { it.market.equals(selectedRecord.market, ignoreCase = true) }
        } else {
            pool
        }
        val trendPoints = trendSource
            .groupBy { it.arrivalDate }
            .values
            .map { sameDay ->
                val rep = sameDay.maxByOrNull { it.fetchedAtMillis } ?: sameDay.first()
                MandiTrendPoint(
                    dateLabel = rep.arrivalDate.take(5),
                    epochDay = rep.arrivalEpochDay,
                    modalPrice = sameDay.map { it.modalPrice }.average()
                )
            }
            .sortedBy { it.epochDay }

        return MandiResult(
            status = status,
            selectedMarketRecord = selectedRecord,
            availableMarkets = availableMarkets,
            bestNearbyMarketRecord = bestNearby,
            trendPoints = trendPoints,
            lastUpdatedMillis = selectedRecord?.fetchedAtMillis ?: allCommodityRecords.maxOfOrNull { it.fetchedAtMillis }
        )
    }

    private fun AgmarknetRecordDto.toEntity(fetchedAt: Long): MandiPriceEntity? {
        val modal = modalPrice?.toDoubleOrNull() ?: return null
        val min = minPrice?.toDoubleOrNull() ?: modal
        val max = maxPrice?.toDoubleOrNull() ?: modal
        val marketName = market?.trim().orEmpty()
        val districtName = district?.trim().orEmpty()
        val commodityName = commodity?.trim().orEmpty()
        val dateStr = arrivalDate?.trim().orEmpty()
        if (marketName.isEmpty() || commodityName.isEmpty() || dateStr.isEmpty()) return null

        return MandiPriceEntity(
            commodity = commodityName,
            state = state?.trim().orEmpty().ifEmpty { "Karnataka" },
            district = districtName,
            market = marketName,
            variety = variety?.trim().orEmpty().ifEmpty { "FAQ" },
            grade = grade?.trim().orEmpty().ifEmpty { "FAQ" },
            arrivalDate = dateStr,
            arrivalEpochDay = parseEpochDay(dateStr),
            minPrice = min,
            maxPrice = max,
            modalPrice = modal,
            fetchedAtMillis = fetchedAt
        )
    }

    companion object {
        fun parseEpochDay(dateStr: String): Long {
            val formats = listOf("dd/MM/yyyy", "yyyy-MM-dd", "dd-MM-yyyy")
            for (pattern in formats) {
                runCatching {
                    val sdf = SimpleDateFormat(pattern, Locale.US)
                    sdf.isLenient = false
                    val parsed = sdf.parse(dateStr)
                    if (parsed != null) {
                        return parsed.time / 86_400_000L
                    }
                }
            }
            return 0L
        }
    }
}
