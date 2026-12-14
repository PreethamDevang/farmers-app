package com.example.data.repository

import com.example.data.local.MandiPriceDao
import com.example.data.local.MandiPriceEntity
import com.example.data.local.PriceAlertDao
import com.example.data.local.PriceAlertEntity
import com.example.data.local.SoilReadingDao
import com.example.data.local.SoilReadingEntity
import com.example.domain.KarnatakaCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class TriggeredPriceAlert(
    val alert: PriceAlertEntity,
    val matchingPrice: MandiPriceEntity
)

class AlertAndSoilRepository(
    private val priceAlertDao: PriceAlertDao,
    private val mandiPriceDao: MandiPriceDao,
    private val soilReadingDao: SoilReadingDao
) {
    val alertsFlow: Flow<List<PriceAlertEntity>> = priceAlertDao.observeAlerts()

    val soilReadingsFlow: Flow<List<SoilReadingEntity>> = soilReadingDao.observeReadings()

    val triggeredAlertsFlow: Flow<List<TriggeredPriceAlert>> = combine(
        priceAlertDao.observeAlerts(),
        mandiPriceDao.observeRecentAll()
    ) { alerts, prices ->
        evaluateTriggeredAlerts(alerts, prices)
    }

    suspend fun savePriceAlert(cropId: String, targetPricePerQuintal: Double) {
        val crop = KarnatakaCatalog.findCrop(cropId)
        priceAlertDao.upsertAlert(
            PriceAlertEntity(
                cropId = crop.id,
                commodityName = crop.agmarknetCommodity,
                targetPricePerQuintal = targetPricePerQuintal,
                enabled = true,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun removePriceAlert(cropId: String) {
        priceAlertDao.deleteAlert(cropId)
    }

    suspend fun saveSoilReading(ph: Double, nitrogen: Double, phosphorus: Double, potassium: Double) {
        soilReadingDao.insertReading(
            SoilReadingEntity(
                ph = ph,
                nitrogen = nitrogen,
                phosphorus = phosphorus,
                potassium = potassium,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSoilReading(id: Int) {
        soilReadingDao.deleteReading(id)
    }

    companion object {
        fun evaluateTriggeredAlerts(
            alerts: List<PriceAlertEntity>,
            prices: List<MandiPriceEntity>
        ): List<TriggeredPriceAlert> {
            return alerts.filter { it.enabled }.mapNotNull { alert ->
                val matching = prices
                    .filter { it.commodity.equals(alert.commodityName, ignoreCase = true) }
                    .filter { it.modalPrice >= alert.targetPricePerQuintal }
                    .maxByOrNull { it.modalPrice }
                if (matching != null) {
                    TriggeredPriceAlert(alert = alert, matchingPrice = matching)
                } else {
                    null
                }
            }
        }
    }
}
