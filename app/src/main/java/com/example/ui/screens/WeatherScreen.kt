package com.example.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.domain.DistrictInfo
import com.example.domain.KarnatakaCatalog
import com.example.domain.TalukLocation
import com.example.ui.components.OfflineNoticeBanner
import com.example.ui.components.SimpleDropdownSelector
import com.example.ui.components.weatherIconForCode
import com.example.ui.strings.AppStrings
import com.example.ui.strings.BilingualStrings
import com.example.ui.viewmodel.SmartKisanUiState

@Composable
fun WeatherScreen(
    uiState: SmartKisanUiState,
    strings: AppStrings,
    onSelectDistrict: (DistrictInfo) -> Unit,
    onSelectTaluk: (TalukLocation) -> Unit,
    onRequestGpsLocation: () -> Unit,
    onRefreshWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isKn = uiState.language == AppLanguage.KANNADA

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Location & GPS Controls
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onRequestGpsLocation,
                        enabled = !uiState.isDetectingLocation,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("detect_gps_button")
                    ) {
                        if (uiState.isDetectingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.detectingLocation)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = strings.detectLocationBtn,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.detectLocationBtn, maxLines = 1)
                        }
                    }

                    OutlinedButton(
                        onClick = onRefreshWeather,
                        enabled = !uiState.isWeatherLoading,
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .testTag("weather_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = strings.refreshBtn,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (uiState.locationNotice == "PERMISSION_DENIED") {
                    Text(
                        text = strings.locationPermissionDenied,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val districtNames = KarnatakaCatalog.districts.map { if (isKn) it.nameKn else it.nameEn }
                    val selectedDistrictLabel = if (isKn) uiState.selectedDistrict.nameKn else uiState.selectedDistrict.nameEn
                    SimpleDropdownSelector(
                        label = strings.selectDistrict,
                        selectedText = selectedDistrictLabel,
                        options = districtNames,
                        onOptionSelected = { idx -> onSelectDistrict(KarnatakaCatalog.districts[idx]) },
                        testTag = "weather_district_dropdown",
                        modifier = Modifier.weight(1f)
                    )

                    val taluks = uiState.selectedDistrict.taluks
                    val talukNames = taluks.map { if (isKn) it.nameKn else it.nameEn }
                    val selectedTalukLabel = if (isKn) uiState.selectedTaluk.nameKn else uiState.selectedTaluk.nameEn
                    SimpleDropdownSelector(
                        label = strings.selectTaluk,
                        selectedText = selectedTalukLabel,
                        options = talukNames,
                        onOptionSelected = { idx -> onSelectTaluk(taluks[idx]) },
                        testTag = "weather_taluk_dropdown",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (uiState.isWeatherLoading) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = strings.loadingWeather, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        val snapshot = uiState.weatherSnapshot
        if (snapshot != null) {
            if (snapshot.isFromCache) {
                OfflineNoticeBanner(
                    message = strings.offlineBannerTitle,
                    timestampMillis = snapshot.fetchedAtMillis,
                    strings = strings
                )
            }

            // Today's Weather Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_weather_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = strings.todayWeatherTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = if (isKn) snapshot.locationLabelKn else snapshot.locationLabelEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = weatherIconForCode(snapshot.weatherCode),
                                contentDescription = BilingualStrings.weatherConditionText(snapshot.weatherCode, uiState.language),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "${snapshot.temperatureC.toInt()}°C",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = BilingualStrings.weatherConditionText(snapshot.weatherCode, uiState.language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WeatherMetricChip(
                            icon = Icons.Filled.WaterDrop,
                            label = strings.rainChanceLabel,
                            value = "${snapshot.todayRainChancePercent}%",
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricChip(
                            icon = Icons.Filled.Thermostat,
                            label = strings.humidityLabel,
                            value = "${snapshot.humidityPercent}%",
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricChip(
                            icon = Icons.Filled.Air,
                            label = strings.windLabel,
                            value = "${snapshot.windSpeedKmh.toInt()} km/h",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Forecast-based Farming Tips
            if (uiState.weatherTips.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Agriculture,
                                contentDescription = strings.farmingTipsTitle,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.farmingTipsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        uiState.weatherTips.forEach { tip ->
                            Column {
                                Text(
                                    text = if (isKn) tip.titleKn else tip.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = if (isKn) tip.bodyKn else tip.bodyEn,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            // 7-Day Forecast
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("seven_day_forecast_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.WbTwilight,
                            contentDescription = strings.sevenDayForecastTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.sevenDayForecastTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    snapshot.forecastDays.forEachIndexed { index, day ->
                        val dayLabel = when (index) {
                            0 -> strings.todayLabel
                            1 -> strings.tomorrowLabel
                            else -> day.dateIso
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = weatherIconForCode(day.weatherCode),
                                    contentDescription = dayLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "🌧 ${day.rainChancePercent}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Text(
                                text = "${day.tempMinC.toInt()}° / ${day.tempMaxC.toInt()}°C",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (index < snapshot.forecastDays.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    }
                }
            }
        } else if (uiState.weatherError != null && !uiState.isWeatherLoading) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.weatherErrorNoCache,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(onClick = onRefreshWeather, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(strings.retryBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricChip(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
