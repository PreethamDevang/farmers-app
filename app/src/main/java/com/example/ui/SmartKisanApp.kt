package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppLanguage
import com.example.data.local.ThemePreference
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MandiScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.strings.BilingualStrings
import com.example.ui.theme.SmartKisanTheme
import com.example.ui.viewmodel.SmartKisanTab
import com.example.ui.viewmodel.SmartKisanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartKisanApp(viewModel: SmartKisanViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = BilingualStrings.forLanguage(uiState.language)
    val context = LocalContext.current

    val darkTheme = when (uiState.themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.detectGpsLocation(context)
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    val requestLocationWithPermission: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.detectGpsLocation(context)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    BackHandler(enabled = uiState.currentTab != SmartKisanTab.HOME) {
        viewModel.selectTab(SmartKisanTab.HOME)
    }

    SmartKisanTheme(darkTheme = darkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            val navItems = listOf(
                Triple(SmartKisanTab.HOME, strings.navHome, Icons.Filled.Home to Icons.Outlined.Home),
                Triple(SmartKisanTab.WEATHER, strings.navWeather, Icons.Filled.WbSunny to Icons.Outlined.WbSunny),
                Triple(SmartKisanTab.PRICES, strings.navPrices, Icons.Filled.CurrencyRupee to Icons.Outlined.CurrencyRupee),
                Triple(SmartKisanTab.TIPS, strings.navTips, Icons.Filled.Eco to Icons.Outlined.Eco)
            )

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.appSubtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        actions = {
                            FilledTonalButton(
                                onClick = {
                                    val next = if (uiState.language == AppLanguage.KANNADA) {
                                        AppLanguage.ENGLISH
                                    } else {
                                        AppLanguage.KANNADA
                                    }
                                    viewModel.setLanguage(next)
                                },
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .testTag("topbar_language_toggle")
                            ) {
                                Text(
                                    text = if (uiState.language == AppLanguage.KANNADA) "EN" else "ಕನ್ನಡ",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = { viewModel.cycleThemePreference() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("theme_toggle_button")
                            ) {
                                val (themeIcon, themeLabel) = when (uiState.themePreference) {
                                    ThemePreference.SYSTEM -> Icons.Filled.BrightnessAuto to strings.themeAuto
                                    ThemePreference.LIGHT -> Icons.Filled.LightMode to strings.themeLight
                                    ThemePreference.DARK -> Icons.Filled.DarkMode to strings.themeDark
                                }
                                Icon(imageVector = themeIcon, contentDescription = themeLabel)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { (tab, label, icons) ->
                                val selected = uiState.currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            navItems.forEach { (tab, label, icons) ->
                                val selected = uiState.currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier.widthIn(max = 680.dp)
                        when (uiState.currentTab) {
                            SmartKisanTab.HOME -> HomeScreen(
                                uiState = uiState,
                                strings = strings,
                                onSelectLanguage = viewModel::setLanguage,
                                onNavigateTab = viewModel::selectTab,
                                onRequestGpsLocation = requestLocationWithPermission,
                                modifier = contentModifier
                            )
                            SmartKisanTab.WEATHER -> WeatherScreen(
                                uiState = uiState,
                                strings = strings,
                                onSelectDistrict = viewModel::selectDistrict,
                                onSelectTaluk = viewModel::selectTaluk,
                                onRequestGpsLocation = requestLocationWithPermission,
                                onRefreshWeather = viewModel::refreshWeather,
                                modifier = contentModifier
                            )
                            SmartKisanTab.PRICES -> MandiScreen(
                                uiState = uiState,
                                strings = strings,
                                onSelectCrop = viewModel::selectCrop,
                                onSelectDistrict = viewModel::selectDistrict,
                                onSelectMarket = viewModel::selectMarket,
                                onSelectTrendDays = viewModel::setTrendRangeDays,
                                onRefreshPrices = viewModel::refreshMandiPrices,
                                onSaveAlert = viewModel::savePriceAlert,
                                onDeleteAlert = viewModel::deletePriceAlert,
                                modifier = contentModifier
                            )
                            SmartKisanTab.TIPS -> TipsScreen(
                                uiState = uiState,
                                strings = strings,
                                onAnalyzeSoil = viewModel::analyzeAndSaveSoil,
                                onClearSoil = viewModel::clearSoilAnalysis,
                                onSelectSavedReading = viewModel::applySoilReading,
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
