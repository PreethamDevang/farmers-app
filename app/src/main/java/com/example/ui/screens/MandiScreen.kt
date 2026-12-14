package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.repository.MandiDataStatus
import com.example.domain.CropInfo
import com.example.domain.DistrictInfo
import com.example.domain.KarnatakaCatalog
import com.example.ui.components.MandiPriceTrendChart
import com.example.ui.components.OfflineNoticeBanner
import com.example.ui.components.SimpleDropdownSelector
import com.example.ui.components.TriggeredPriceAlertBanner
import com.example.ui.strings.AppStrings
import com.example.ui.viewmodel.SmartKisanUiState

@Composable
fun MandiScreen(
    uiState: SmartKisanUiState,
    strings: AppStrings,
    onSelectCrop: (CropInfo) -> Unit,
    onSelectDistrict: (DistrictInfo) -> Unit,
    onSelectMarket: (String) -> Unit,
    onSelectTrendDays: (Int) -> Unit,
    onRefreshPrices: () -> Unit,
    onSaveAlert: (String, Double) -> Unit,
    onDeleteAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isKn = uiState.language == AppLanguage.KANNADA
    var targetPriceInput by remember(uiState.selectedCrop.id) { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Triggered Alert Banner if active
        TriggeredPriceAlertBanner(
            triggeredAlerts = uiState.triggeredAlerts,
            language = uiState.language,
            strings = strings,
            onClick = {}
        )

        // Crop Picker Row
        Text(
            text = strings.selectCrop,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KarnatakaCatalog.crops.forEach { crop ->
                val selected = crop.id == uiState.selectedCrop.id
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCrop(crop) },
                    label = {
                        Text(
                            text = "${crop.emoji} ${if (isKn) crop.nameKn else crop.nameEn}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("crop_chip_${crop.id}")
                )
            }
        }

        // District & Market Pickers + Refresh
        val result = uiState.mandiResult
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val districtNames = KarnatakaCatalog.districts.map { if (isKn) it.nameKn else it.nameEn }
                    val selectedDistrictLabel = if (isKn) uiState.selectedDistrict.nameKn else uiState.selectedDistrict.nameEn
                    SimpleDropdownSelector(
                        label = strings.selectDistrict,
                        selectedText = selectedDistrictLabel,
                        options = districtNames,
                        onOptionSelected = { idx -> onSelectDistrict(KarnatakaCatalog.districts[idx]) },
                        testTag = "mandi_district_dropdown",
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onRefreshPrices,
                        enabled = !uiState.isMandiLoading,
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("mandi_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = strings.refreshBtn
                        )
                    }
                }

                val marketOptions = result?.availableMarkets?.takeIf { it.isNotEmpty() }
                    ?: uiState.selectedDistrict.defaultMarketsEn
                val selectedMarketLabel = uiState.selectedMarket.ifBlank {
                    result?.selectedMarketRecord?.market ?: marketOptions.firstOrNull().orEmpty()
                }
                SimpleDropdownSelector(
                    label = strings.selectMarket,
                    selectedText = selectedMarketLabel,
                    options = marketOptions,
                    onOptionSelected = { idx -> onSelectMarket(marketOptions[idx]) },
                    testTag = "mandi_market_dropdown",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (uiState.isMandiLoading) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = strings.loadingPrices, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // Status Banners (Offline / Missing Key / Empty) — NEVER fabricate fake prices
        if (result != null) {
            when (result.status) {
                MandiDataStatus.CACHED_OFFLINE -> {
                    OfflineNoticeBanner(
                        message = strings.offlineBannerTitle,
                        timestampMillis = result.lastUpdatedMillis,
                        strings = strings
                    )
                }
                MandiDataStatus.API_KEY_MISSING_WITH_CACHE -> {
                    OfflineNoticeBanner(
                        message = strings.apiKeyMissingWithCacheNote,
                        timestampMillis = result.lastUpdatedMillis,
                        strings = strings
                    )
                }
                MandiDataStatus.API_KEY_MISSING_NO_DATA -> {
                    MandiMessageCard(
                        message = strings.apiKeyMissingNote,
                        isError = false,
                        onRetry = onRefreshPrices,
                        retryLabel = strings.retryBtn
                    )
                }
                MandiDataStatus.ERROR_NO_CACHE -> {
                    MandiMessageCard(
                        message = strings.mandiErrorNoCache,
                        isError = true,
                        onRetry = onRefreshPrices,
                        retryLabel = strings.retryBtn
                    )
                }
                MandiDataStatus.NO_RECORDS_FOR_SELECTION -> {
                    MandiMessageCard(
                        message = strings.mandiNoRecordsForSelection,
                        isError = false,
                        onRetry = onRefreshPrices,
                        retryLabel = strings.retryBtn
                    )
                }
                MandiDataStatus.LIVE -> Unit
            }

            // Selected Market Daily Prices Card
            val record = result.selectedMarketRecord
            if (record != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mandi_price_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = record.market,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${uiState.selectedCrop.emoji} ${record.market} (${record.district})",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${strings.arrivalDateLabel}: ${record.arrivalDate} · ${strings.varietyLabel}: ${record.variety}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PriceBox(
                                label = strings.minPriceLabel,
                                price = record.minPrice,
                                unit = strings.perQuintalUnit,
                                highlight = false,
                                modifier = Modifier.weight(1f)
                            )
                            PriceBox(
                                label = strings.modalPriceLabel,
                                price = record.modalPrice,
                                unit = strings.perQuintalUnit,
                                highlight = true,
                                modifier = Modifier.weight(1f)
                            )
                            PriceBox(
                                label = strings.maxPriceLabel,
                                price = record.maxPrice,
                                unit = strings.perQuintalUnit,
                                highlight = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Best Nearby Market Suggestion
            val best = result.bestNearbyMarketRecord
            if (best != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("best_market_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = strings.bestNearbyMarketTitle,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.bestNearbyMarketTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "${best.market} (${best.district})",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "${strings.bestNearbyMarketSubtitle}: ₹${best.modalPrice.toInt()} ${strings.perQuintalUnit}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // 7-Day / 30-Day Price Trend Line Chart
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.ShowChart,
                                contentDescription = strings.priceTrendTitle,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.priceTrendTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = uiState.trendRangeDays == 7,
                                onClick = { onSelectTrendDays(7) },
                                label = { Text(strings.trend7Days) }
                            )
                            FilterChip(
                                selected = uiState.trendRangeDays == 30,
                                onClick = { onSelectTrendDays(30) },
                                label = { Text(strings.trend30Days) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val slicedPoints = result.trendPoints.takeLast(uiState.trendRangeDays)
                    MandiPriceTrendChart(
                        points = slicedPoints,
                        strings = strings
                    )
                }
            }
        }

        // Price Alert Setup Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("price_alert_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = strings.priceAlertTitle,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.priceAlertTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.priceAlertSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = targetPriceInput,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() || it == '.' }) {
                                targetPriceInput = input
                            }
                        },
                        label = { Text(strings.targetPriceHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alert_price_input")
                    )
                    Button(
                        onClick = {
                            val target = targetPriceInput.toDoubleOrNull()
                            if (target != null && target > 0.0) {
                                onSaveAlert(uiState.selectedCrop.id, target)
                                targetPriceInput = ""
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("save_alert_button")
                    ) {
                        Text(strings.saveAlertBtn)
                    }
                }

                if (uiState.activeAlerts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.activeAlertsTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    uiState.activeAlerts.forEach { alert ->
                        val crop = KarnatakaCatalog.findCrop(alert.cropId)
                        val cropName = if (isKn) crop.nameKn else crop.nameEn
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${crop.emoji} $cropName — ≥ ₹${alert.targetPricePerQuintal.toInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = { onDeleteAlert(alert.cropId) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = strings.deleteLabel,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceBox(
    label: String,
    price: Double,
    unit: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    val container = if (highlight) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    val textColor = if (highlight) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "₹${price.toInt()}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelMedium,
                color = textColor.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun MandiMessageCard(
    message: String,
    isError: Boolean,
    onRetry: () -> Unit,
    retryLabel: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mandi_status_card"),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(retryLabel)
            }
        }
    }
}
