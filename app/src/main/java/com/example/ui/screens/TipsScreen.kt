package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.local.SoilReadingEntity
import com.example.domain.SoilLevel
import com.example.domain.SoilParameterAdvice
import com.example.ui.components.formatTimestamp
import com.example.ui.strings.AppStrings
import com.example.ui.viewmodel.SmartKisanUiState

@Composable
fun TipsScreen(
    uiState: SmartKisanUiState,
    strings: AppStrings,
    onAnalyzeSoil: (String, String, String, String) -> Unit,
    onClearSoil: () -> Unit,
    onSelectSavedReading: (SoilReadingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isKn = uiState.language == AppLanguage.KANNADA
    var phText by remember { mutableStateOf("") }
    var nText by remember { mutableStateOf("") }
    var pText by remember { mutableStateOf("") }
    var kText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Forecast-Based Farming Tips
        if (uiState.weatherTips.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Agriculture,
                            contentDescription = strings.farmingTipsTitle,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.farmingTipsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    uiState.weatherTips.forEach { tip ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isKn) tip.titleKn else tip.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isKn) tip.bodyKn else tip.bodyEn,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Soil Health Tip Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("soil_health_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Science,
                        contentDescription = strings.soilCardTitle,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.soilCardTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.soilCardSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SoilNumericField(
                        value = phText,
                        onValueChange = { phText = it },
                        label = strings.phLabel,
                        testTag = "soil_ph_input",
                        modifier = Modifier.weight(1f)
                    )
                    SoilNumericField(
                        value = nText,
                        onValueChange = { nText = it },
                        label = strings.nitrogenLabel,
                        testTag = "soil_n_input",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SoilNumericField(
                        value = pText,
                        onValueChange = { pText = it },
                        label = strings.phosphorusLabel,
                        testTag = "soil_p_input",
                        modifier = Modifier.weight(1f)
                    )
                    SoilNumericField(
                        value = kText,
                        onValueChange = { kText = it },
                        label = strings.potassiumLabel,
                        testTag = "soil_k_input",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (uiState.soilInputError) {
                    Text(
                        text = strings.soilInvalidInput,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onAnalyzeSoil(phText, nText, pText, kText) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("analyze_soil_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = strings.analyzeSoilBtn
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.analyzeSoilBtn)
                    }
                    OutlinedButton(
                        onClick = {
                            phText = ""
                            nText = ""
                            pText = ""
                            kText = ""
                            onClearSoil()
                        },
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) {
                        Text(strings.resetSoilBtn)
                    }
                }
            }
        }

        // Soil Advice Result Cards
        val analysis = uiState.soilAnalysis
        if (analysis != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("soil_result_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isKn) analysis.summaryKn else analysis.summaryEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    SoilAdviceRow(analysis.phAdvice, isKn, strings)
                    SoilAdviceRow(analysis.nitrogenAdvice, isKn, strings)
                    SoilAdviceRow(analysis.phosphorusAdvice, isKn, strings)
                    SoilAdviceRow(analysis.potassiumAdvice, isKn, strings)
                }
            }
        }

        // Saved Soil History
        if (uiState.soilReadings.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = strings.soilHistoryTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.soilHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    uiState.soilReadings.take(5).forEach { reading ->
                        OutlinedButton(
                            onClick = {
                                phText = reading.ph.toString()
                                nText = reading.nitrogen.toInt().toString()
                                pText = reading.phosphorus.toInt().toString()
                                kText = reading.potassium.toInt().toString()
                                onSelectSavedReading(reading)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = "pH ${reading.ph} · N:${reading.nitrogen.toInt()} · P:${reading.phosphorus.toInt()} · K:${reading.potassium.toInt()} (${formatTimestamp(reading.createdAtMillis)})",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoilNumericField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.all { it.isDigit() || it == '.' }) {
                onValueChange(input)
            }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier.testTag(testTag)
    )
}

@Composable
private fun SoilAdviceRow(
    item: SoilParameterAdvice,
    isKn: Boolean,
    strings: AppStrings
) {
    val badgeBg = when (item.level) {
        SoilLevel.LOW -> MaterialTheme.colorScheme.errorContainer
        SoilLevel.MEDIUM -> MaterialTheme.colorScheme.primaryContainer
        SoilLevel.HIGH -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val badgeFg = when (item.level) {
        SoilLevel.LOW -> MaterialTheme.colorScheme.onErrorContainer
        SoilLevel.MEDIUM -> MaterialTheme.colorScheme.onPrimaryContainer
        SoilLevel.HIGH -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${if (isKn) item.labelKn else item.labelEn} (${item.valueText})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = strings.soilLevelLabel(item.level),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isKn) item.adviceKn else item.adviceEn,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
