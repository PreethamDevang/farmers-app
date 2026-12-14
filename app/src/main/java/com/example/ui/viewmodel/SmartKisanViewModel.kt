package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppLanguage
import com.example.data.local.PriceAlertEntity
import com.example.data.local.SmartKisanDatabase
import com.example.data.local.SoilReadingEntity
import com.example.data.local.ThemePreference
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.NetworkModule
import com.example.data.repository.AlertAndSoilRepository
import com.example.data.repository.MandiDataStatus
import com.example.data.repository.MandiRepository
import com.example.data.repository.MandiResult
import com.example.data.repository.TriggeredPriceAlert
import com.example.data.repository.WeatherErrorReason
import com.example.data.repository.WeatherLoadResult
import com.example.data.repository.WeatherRepository
import com.example.domain.CropInfo
import com.example.domain.DistrictInfo
import com.example.domain.FarmingAdviceEngine
import com.example.domain.FarmingTipItem
import com.example.domain.KarnatakaCatalog
import com.example.domain.SoilAnalysisResult
import com.example.domain.TalukLocation
import com.example.domain.WeatherSnapshot
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

enum class SmartKisanTab {
    HOME, WEATHER, PRICES, TIPS
}

data class SmartKisanUiState(
    val currentTab: SmartKisanTab = SmartKisanTab.HOME,
    val language: AppLanguage = AppLanguage.KANNADA,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val selectedDistrict: DistrictInfo = KarnatakaCatalog.findDistrict("mysuru"),
    val selectedTaluk: TalukLocation = KarnatakaCatalog.findTaluk(KarnatakaCatalog.findDistrict("mysuru"), "mysuru_taluk"),
    val selectedCrop: CropInfo = KarnatakaCatalog.findCrop("tomato"),
    val selectedMarket: String = "",
    val isGpsActive: Boolean = false,
    val gpsCoords: Pair<Double, Double>? = null,
    val isDetectingLocation: Boolean = false,
    val locationNotice: String? = null,
    val isWeatherLoading: Boolean = false,
    val weatherSnapshot: WeatherSnapshot? = null,
    val weatherError: WeatherErrorReason? = null,
    val weatherTips: List<FarmingTipItem> = emptyList(),
    val isMandiLoading: Boolean = false,
    val mandiResult: MandiResult? = null,
    val trendRangeDays: Int = 7,
    val activeAlerts: List<PriceAlertEntity> = emptyList(),
    val triggeredAlerts: List<TriggeredPriceAlert> = emptyList(),
    val soilAnalysis: SoilAnalysisResult? = null,
    val soilReadings: List<SoilReadingEntity> = emptyList(),
    val soilInputError: Boolean = false
)

class SmartKisanViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val weatherRepository: WeatherRepository,
    private val mandiRepository: MandiRepository,
    private val alertAndSoilRepository: AlertAndSoilRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SmartKisanUiState())
    val uiState: StateFlow<SmartKisanUiState> = _uiState.asStateFlow()

    init {
        observeUserState()
        viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            val district = KarnatakaCatalog.findDistrict(prefs.districtId)
            val taluk = KarnatakaCatalog.findTaluk(district, prefs.talukId)
            val crop = KarnatakaCatalog.findCrop(prefs.cropId)
            _uiState.update {
                it.copy(
                    language = prefs.language,
                    themePreference = prefs.themePreference,
                    selectedDistrict = district,
                    selectedTaluk = taluk,
                    selectedCrop = crop,
                    selectedMarket = prefs.selectedMarket,
                    isGpsActive = prefs.useGpsLocation
                )
            }
            refreshWeather()
            refreshMandiPrices()
        }
    }

    private fun observeUserState() {
        viewModelScope.launch {
            combine(
                preferencesRepository.preferencesFlow,
                alertAndSoilRepository.alertsFlow,
                alertAndSoilRepository.triggeredAlertsFlow,
                alertAndSoilRepository.soilReadingsFlow
            ) { prefs, alerts, triggered, soilHistory ->
                Quad(prefs, alerts, triggered, soilHistory)
            }.collect { (prefs, alerts, triggered, soilHistory) ->
                val district = KarnatakaCatalog.findDistrict(prefs.districtId)
                val taluk = KarnatakaCatalog.findTaluk(district, prefs.talukId)
                val crop = KarnatakaCatalog.findCrop(prefs.cropId)
                _uiState.update {
                    it.copy(
                        language = prefs.language,
                        themePreference = prefs.themePreference,
                        selectedDistrict = district,
                        selectedTaluk = taluk,
                        selectedCrop = crop,
                        selectedMarket = prefs.selectedMarket,
                        activeAlerts = alerts,
                        triggeredAlerts = triggered,
                        soilReadings = soilHistory
                    )
                }
            }
        }
    }

    fun selectTab(tab: SmartKisanTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun cycleThemePreference() {
        val next = when (_uiState.value.themePreference) {
            ThemePreference.SYSTEM -> ThemePreference.LIGHT
            ThemePreference.LIGHT -> ThemePreference.DARK
            ThemePreference.DARK -> ThemePreference.SYSTEM
        }
        _uiState.update { it.copy(themePreference = next) }
        viewModelScope.launch {
            preferencesRepository.setThemePreference(next)
        }
    }

    fun selectDistrict(district: DistrictInfo) {
        val firstTaluk = district.taluks.first()
        _uiState.update {
            it.copy(
                selectedDistrict = district,
                selectedTaluk = firstTaluk,
                selectedMarket = "",
                isGpsActive = false,
                gpsCoords = null,
                locationNotice = null
            )
        }
        viewModelScope.launch {
            preferencesRepository.setDistrictAndTaluk(district.id, firstTaluk.id, useGps = false)
            refreshWeather()
            refreshMandiPrices()
        }
    }

    fun selectTaluk(taluk: TalukLocation) {
        val district = _uiState.value.selectedDistrict
        _uiState.update {
            it.copy(
                selectedTaluk = taluk,
                isGpsActive = false,
                gpsCoords = null,
                locationNotice = null
            )
        }
        viewModelScope.launch {
            preferencesRepository.setDistrictAndTaluk(district.id, taluk.id, useGps = false)
            refreshWeather()
        }
    }

    fun selectCrop(crop: CropInfo) {
        _uiState.update { it.copy(selectedCrop = crop) }
        viewModelScope.launch {
            preferencesRepository.setCropId(crop.id)
            refreshMandiPrices()
        }
    }

    fun selectMarket(market: String) {
        _uiState.update { it.copy(selectedMarket = market) }
        viewModelScope.launch {
            preferencesRepository.setSelectedMarket(market)
            val state = _uiState.value
            val cached = weatherSafeMandiRefresh(state.selectedCrop, state.selectedDistrict, market)
            if (cached != null) {
                _uiState.update { it.copy(mandiResult = cached) }
            }
        }
    }

    private suspend fun weatherSafeMandiRefresh(
        crop: CropInfo,
        district: DistrictInfo,
        market: String
    ): MandiResult? {
        return mandiRepository.loadCachedOnly(
            commodity = crop.agmarknetCommodity,
            districtFilter = district.agmarknetName,
            preferredMarket = market
        )
    }

    fun setTrendRangeDays(days: Int) {
        _uiState.update { it.copy(trendRangeDays = days) }
    }

    fun refreshWeather() {
        val state = _uiState.value
        val coords = state.gpsCoords ?: (state.selectedTaluk.latitude to state.selectedTaluk.longitude)
        val cacheKey = if (state.isGpsActive) {
            "gps_${state.selectedTaluk.id}"
        } else {
            "taluk_${state.selectedTaluk.id}"
        }
        val labelEn = if (state.isGpsActive) {
            "${state.selectedTaluk.nameEn}, ${state.selectedDistrict.nameEn} (GPS)"
        } else {
            "${state.selectedTaluk.nameEn}, ${state.selectedDistrict.nameEn}"
        }
        val labelKn = if (state.isGpsActive) {
            "${state.selectedTaluk.nameKn}, ${state.selectedDistrict.nameKn} (GPS)"
        } else {
            "${state.selectedTaluk.nameKn}, ${state.selectedDistrict.nameKn}"
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isWeatherLoading = true, weatherError = null) }
            when (
                val result = weatherRepository.loadWeather(
                    cacheKey = cacheKey,
                    latitude = coords.first,
                    longitude = coords.second,
                    locationLabelEn = labelEn,
                    locationLabelKn = labelKn
                )
            ) {
                is WeatherLoadResult.Success -> {
                    val tips = FarmingAdviceEngine.generateWeatherTips(result.snapshot)
                    _uiState.update {
                        it.copy(
                            isWeatherLoading = false,
                            weatherSnapshot = result.snapshot,
                            weatherError = null,
                            weatherTips = tips
                        )
                    }
                }
                is WeatherLoadResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isWeatherLoading = false,
                            weatherError = result.messageKey
                        )
                    }
                }
            }
        }
    }

    fun refreshMandiPrices() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isMandiLoading = true) }
            val result = mandiRepository.loadMandiPrices(
                commodity = state.selectedCrop.agmarknetCommodity,
                districtFilter = state.selectedDistrict.agmarknetName,
                preferredMarket = state.selectedMarket
            )
            _uiState.update {
                it.copy(
                    isMandiLoading = false,
                    mandiResult = result
                )
            }
        }
    }

    fun savePriceAlert(cropId: String, targetPrice: Double) {
        if (targetPrice <= 0.0) return
        viewModelScope.launch {
            alertAndSoilRepository.savePriceAlert(cropId, targetPrice)
        }
    }

    fun deletePriceAlert(cropId: String) {
        viewModelScope.launch {
            alertAndSoilRepository.removePriceAlert(cropId)
        }
    }

    fun analyzeAndSaveSoil(phText: String, nText: String, pText: String, kText: String) {
        val ph = phText.trim().toDoubleOrNull()
        val n = nText.trim().toDoubleOrNull()
        val p = pText.trim().toDoubleOrNull()
        val k = kText.trim().toDoubleOrNull()

        if (ph == null || n == null || p == null || k == null || ph < 0.0 || ph > 14.0 || n < 0.0 || p < 0.0 || k < 0.0) {
            _uiState.update { it.copy(soilInputError = true) }
            return
        }

        val analysis = FarmingAdviceEngine.evaluateSoil(ph, n, p, k)
        _uiState.update {
            it.copy(
                soilAnalysis = analysis,
                soilInputError = false
            )
        }
        viewModelScope.launch {
            alertAndSoilRepository.saveSoilReading(ph, n, p, k)
        }
    }

    fun clearSoilAnalysis() {
        _uiState.update { it.copy(soilAnalysis = null, soilInputError = false) }
    }

    fun applySoilReading(reading: SoilReadingEntity) {
        val analysis = FarmingAdviceEngine.evaluateSoil(
            reading.ph,
            reading.nitrogen,
            reading.phosphorus,
            reading.potassium
        )
        _uiState.update { it.copy(soilAnalysis = analysis, soilInputError = false) }
    }

    fun onLocationPermissionDenied() {
        _uiState.update {
            it.copy(
                isDetectingLocation = false,
                locationNotice = "PERMISSION_DENIED"
            )
        }
    }

    fun clearLocationNotice() {
        _uiState.update { it.copy(locationNotice = null) }
    }

    @SuppressLint("MissingPermission")
    fun detectGpsLocation(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingLocation = true, locationNotice = null) }
            val location = fetchLastOrCurrentLocation(context)
            if (location != null) {
                val (nearestDistrict, nearestTaluk) = KarnatakaCatalog.findNearestDistrictAndTaluk(
                    location.latitude,
                    location.longitude
                )
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        selectedDistrict = nearestDistrict,
                        selectedTaluk = nearestTaluk,
                        selectedMarket = "",
                        isGpsActive = true,
                        gpsCoords = location.latitude to location.longitude
                    )
                }
                preferencesRepository.setDistrictAndTaluk(
                    districtId = nearestDistrict.id,
                    talukId = nearestTaluk.id,
                    useGps = true
                )
                refreshWeather()
                refreshMandiPrices()
            } else {
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        locationNotice = "UNAVAILABLE"
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLastOrCurrentLocation(context: Context): Location? {
        return suspendCancellableCoroutine { cont ->
            val fused = LocationServices.getFusedLocationProviderClient(context)
            fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        if (cont.isActive) cont.resume(loc)
                    } else {
                        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                        val fallback = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                        if (cont.isActive) cont.resume(fallback)
                    }
                }
                .addOnFailureListener {
                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    val fallback = runCatching {
                        lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    }.getOrNull()
                    if (cont.isActive) cont.resume(fallback)
                }
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    val db = SmartKisanDatabase.getInstance(appContext)
                    val moshi = NetworkModule.createMoshi()
                    val okHttp = NetworkModule.createOkHttpClient()
                    val openMeteoApi = NetworkModule.createOpenMeteoApi(client = okHttp, moshi = moshi)
                    val agmarknetApi = NetworkModule.createAgmarknetApi(client = okHttp, moshi = moshi)

                    val prefsRepo = UserPreferencesRepository(appContext)
                    val weatherRepo = WeatherRepository(openMeteoApi, db.weatherCacheDao(), moshi)
                    val mandiRepo = MandiRepository(agmarknetApi, db.mandiPriceDao())
                    val alertSoilRepo = AlertAndSoilRepository(
                        db.priceAlertDao(),
                        db.mandiPriceDao(),
                        db.soilReadingDao()
                    )
                    return SmartKisanViewModel(
                        preferencesRepository = prefsRepo,
                        weatherRepository = weatherRepo,
                        mandiRepository = mandiRepo,
                        alertAndSoilRepository = alertSoilRepo
                    ) as T
                }
            }
        }
    }
}
