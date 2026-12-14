package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppLanguage
import com.example.ui.components.BigActionTile
import com.example.ui.components.BigLanguageToggleCard
import com.example.ui.components.OfflineNoticeBanner
import com.example.ui.components.TriggeredPriceAlertBanner
import com.example.ui.components.weatherIconForCode
import com.example.ui.strings.AppStrings
import com.example.ui.strings.BilingualStrings
import com.example.ui.viewmodel.SmartKisanTab
import com.example.ui.viewmodel.SmartKisanUiState

@Composable
fun HomeScreen(
    uiState: SmartKisanUiState,
    strings: AppStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onNavigateTab: (SmartKisanTab) -> Unit,
    onRequestGpsLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isKn = uiState.language == AppLanguage.KANNADA

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner with Karnataka Farm Illustration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_farm_hero),
                contentDescription = strings.appTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.20f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = strings.welcomeFarmer,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.homeHeroSubtext,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        // Big Prominent Kannada / English Toggle right on first screen
        BigLanguageToggleCard(
            currentLanguage = uiState.language,
            strings = strings,
            onSelectLanguage = onSelectLanguage
        )

        // Triggered Price Alert Banner (if target reached)
        TriggeredPriceAlertBanner(
            triggeredAlerts = uiState.triggeredAlerts,
            language = uiState.language,
            strings = strings,
            onClick = { onNavigateTab(SmartKisanTab.PRICES) }
        )

        // Location Bar + GPS Quick Button
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = strings.selectDistrict,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val talukName = if (isKn) uiState.selectedTaluk.nameKn else uiState.selectedTaluk.nameEn
                        val districtName = if (isKn) uiState.selectedDistrict.nameKn else uiState.selectedDistrict.nameEn
                        Text(
                            text = "$talukName, $districtName",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    OutlinedButton(
                        onClick = onRequestGpsLocation,
                        enabled = !uiState.isDetectingLocation,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_gps_button")
                    ) {
                        if (uiState.isDetectingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = strings.detectLocationBtn,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "GPS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Today's Weather Snapshot Card (1-tap to full Weather)
        val snapshot = uiState.weatherSnapshot
        if (snapshot != null) {
            if (snapshot.isFromCache) {
                OfflineNoticeBanner(
                    message = strings.offlineBannerTitle,
                    timestampMillis = snapshot.fetchedAtMillis,
                    strings = strings
                )
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_weather_summary_card")
                    .clickable { onNavigateTab(SmartKisanTab.WEATHER) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = weatherIconForCode(snapshot.weatherCode),
                            contentDescription = strings.todayWeatherTitle,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${snapshot.temperatureC.toInt()}°C · ${BilingualStrings.weatherConditionText(snapshot.weatherCode, uiState.language)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${strings.rainChanceLabel}: ${snapshot.todayRainChancePercent}% · ${strings.humidityLabel}: ${snapshot.humidityPercent}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = strings.checkWeatherBtn,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        } else if (uiState.isWeatherLoading) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = strings.loadingWeather, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // Quick Services Grid (at most 1-2 taps to any result)
        Text(
            text = strings.quickActionsTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BigActionTile(
                title = strings.checkWeatherBtn,
                icon = Icons.Filled.WbSunny,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                testTag = "quick_weather_tile",
                onClick = { onNavigateTab(SmartKisanTab.WEATHER) },
                modifier = Modifier.weight(1f)
            )
            BigActionTile(
                title = strings.checkPricesBtn,
                icon = Icons.Filled.CurrencyRupee,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                testTag = "quick_prices_tile",
                onClick = { onNavigateTab(SmartKisanTab.PRICES) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BigActionTile(
                title = strings.soilCardBtn,
                icon = Icons.Filled.Eco,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                testTag = "quick_soil_tile",
                onClick = { onNavigateTab(SmartKisanTab.TIPS) },
                modifier = Modifier.weight(1f)
            )
            BigActionTile(
                title = strings.setAlertBtn,
                icon = Icons.Filled.NotificationsActive,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                testTag = "quick_alert_tile",
                onClick = { onNavigateTab(SmartKisanTab.PRICES) },
                modifier = Modifier.weight(1f)
            )
        }

        // Featured Mandi Snapshot if cached/live
        val mandiRecord = uiState.mandiResult?.selectedMarketRecord
        if (mandiRecord != null) {
            val cropName = if (isKn) uiState.selectedCrop.nameKn else uiState.selectedCrop.nameEn
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTab(SmartKisanTab.PRICES) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.selectedCrop.emoji} $cropName · ${mandiRecord.market}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${strings.modalPriceLabel}: ₹${mandiRecord.modalPrice.toInt()} ${strings.perQuintalUnit}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${strings.arrivalDateLabel}: ${mandiRecord.arrivalDate}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = strings.checkPricesBtn,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
