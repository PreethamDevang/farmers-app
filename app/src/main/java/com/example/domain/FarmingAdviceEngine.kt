package com.example.domain

data class DailyWeatherDay(
    val dateIso: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
    val rainChancePercent: Int
)

data class WeatherSnapshot(
    val locationLabelEn: String,
    val locationLabelKn: String,
    val temperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val todayRainChancePercent: Int,
    val forecastDays: List<DailyWeatherDay>,
    val fetchedAtMillis: Long,
    val isFromCache: Boolean
)

data class FarmingTipItem(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val bodyEn: String,
    val bodyKn: String,
    val category: TipCategory
)

enum class TipCategory {
    RAIN, HEAT, WIND, HUMIDITY, GENERAL
}

enum class SoilLevel {
    LOW, MEDIUM, HIGH
}

data class SoilParameterAdvice(
    val parameterKey: String,
    val labelEn: String,
    val labelKn: String,
    val valueText: String,
    val level: SoilLevel,
    val adviceEn: String,
    val adviceKn: String
)

data class SoilAnalysisResult(
    val phAdvice: SoilParameterAdvice,
    val nitrogenAdvice: SoilParameterAdvice,
    val phosphorusAdvice: SoilParameterAdvice,
    val potassiumAdvice: SoilParameterAdvice,
    val summaryEn: String,
    val summaryKn: String
)

object FarmingAdviceEngine {

    fun generateWeatherTips(weather: WeatherSnapshot): List<FarmingTipItem> {
        val tips = mutableListOf<FarmingTipItem>()
        val tomorrowRain = weather.forecastDays.getOrNull(1)?.rainChancePercent ?: weather.todayRainChancePercent
        val maxRainNext3Days = weather.forecastDays.take(3).maxOfOrNull { it.rainChancePercent } ?: weather.todayRainChancePercent

        if (weather.todayRainChancePercent >= 50 || tomorrowRain >= 50) {
            tips += FarmingTipItem(
                id = "rain_alert",
                titleEn = "Rain expected soon",
                titleKn = "ಶೀಘ್ರದಲ್ಲೇ ಮಳೆ ನಿರೀಕ್ಷೆಯಿದೆ",
                bodyEn = "Rain chance is $maxRainNext3Days% in the next 1–2 days. Avoid spraying pesticides and skip irrigation today. Clear field drainage channels.",
                bodyKn = "ಮುಂದಿನ 1–2 ದಿನಗಳಲ್ಲಿ ಶೇ. $maxRainNext3Days ಮಳೆ ಸಾಧ್ಯತೆ ಇದೆ. ಇಂದು ಔಷಧ ಸಿಂಪಡಣೆ ಮತ್ತು ನೀರಾವರಿ ತಪ್ಪಿಸಿ. ಹೊಲದ ನೀರು ಹರಿಯುವ ಕಾಲುವೆಗಳನ್ನು ಸ್ವಚ್ಛಗೊಳಿಸಿ.",
                category = TipCategory.RAIN
            )
        } else if (weather.temperatureC >= 33.0 && weather.todayRainChancePercent < 25) {
            tips += FarmingTipItem(
                id = "heat_evening_water",
                titleEn = "Hot and dry weather",
                titleKn = "ಬಿಸಿಲು ಮತ್ತು ಒಣ ಹವಾಮಾನ",
                bodyEn = "Temperature is ${weather.temperatureC.toInt()}°C with low rain chance. Water crops in the evening or early morning and add dry mulch around roots.",
                bodyKn = "ತಾಪಮಾನ ${weather.temperatureC.toInt()}°C ಇದ್ದು ಮಳೆ ಕಡಿಮೆ ಇದೆ. ಬೆಳೆಗಳಿಗೆ ಸಂಜೆ ಅಥವಾ ಮುಂಜಾನೆ ನೀರು ಕೊಡಿ ಹಾಗೂ ಬೇರುಗಳ ಸುತ್ತ ಒಣ ಹುಲ್ಲಿನ ಹೊದಿಕೆ ಹಾಕಿ.",
                category = TipCategory.HEAT
            )
        }

        if (weather.windSpeedKmh >= 18.0) {
            tips += FarmingTipItem(
                id = "wind_spray",
                titleEn = "Strong winds today",
                titleKn = "ಇಂದು ಗಾಳಿ ವೇಗ ಹೆಚ್ಚಿದೆ",
                bodyEn = "Wind speed is ${weather.windSpeedKmh.toInt()} km/h. Avoid foliar or pesticide spraying because drift wastes spray and reduces effectiveness.",
                bodyKn = "ಗಾಳಿಯ ವೇಗ ಗಂಟೆಗೆ ${weather.windSpeedKmh.toInt()} ಕಿ.ಮೀ ಇದೆ. ಗಾಳಿಯಲ್ಲಿ ಔಷಧ ಹಾರಿಹೋಗುವುದರಿಂದ ಇಂದು ಸಿಂಪಡಣೆ ಮಾಡಬೇಡಿ.",
                category = TipCategory.WIND
            )
        }

        if (weather.humidityPercent >= 80) {
            tips += FarmingTipItem(
                id = "humidity_fungal",
                titleEn = "High humidity watch",
                titleKn = "ತೇವಾಂಶ ಹೆಚ್ಚಾಗಿದೆ — ಎಚ್ಚರಿಕೆ",
                bodyEn = "Humidity is ${weather.humidityPercent}%. Inspect Tomato, Onion, and Chilli leaves for early fungal spots and ensure good spacing/airflow.",
                bodyKn = "ಗಾಳಿಯಲ್ಲಿ ತೇವಾಂಶ ಶೇ. ${weather.humidityPercent} ಇದೆ. ಟೊಮೆಟೊ, ಈರುಳ್ಳಿ ಮತ್ತು ಮೆಣಸಿನಕಾಯಿ ಎಲೆಗಳಲ್ಲಿ ಬೂಷ್ಟು ರೋಗ ಕಾಣಿಸದಂತೆ ಗಮನಿಸಿ.",
                category = TipCategory.HUMIDITY
            )
        }

        if (tips.isEmpty()) {
            tips += FarmingTipItem(
                id = "favorable_window",
                titleEn = "Good field work window",
                titleKn = "ಕೃಷಿ ಕೆಲಸಗಳಿಗೆ ಉತ್ತಮ ಹವಾಮಾನ",
                bodyEn = "Weather is calm (${weather.temperatureC.toInt()}°C, ${weather.todayRainChancePercent}% rain chance). Safe for weeding, top-dressing fertilizer, and scheduled spraying.",
                bodyKn = "ಹವಾಮಾನ ಅನುಕೂಲಕರವಾಗಿದೆ (${weather.temperatureC.toInt()}°C, ಮಳೆ ಸಾಧ್ಯತೆ ${weather.todayRainChancePercent}%). ಕಳೆ ತೆಗೆಯಲು, ಗೊಬ್ಬರ ಹಾಕಲು ಮತ್ತು ಔಷಧ ಸಿಂಪಡಣೆಗೆ ಉತ್ತಮ ಸಮಯ.",
                category = TipCategory.GENERAL
            )
        }

        return tips
    }

    fun evaluateSoil(ph: Double, nitrogen: Double, phosphorus: Double, potassium: Double): SoilAnalysisResult {
        val phLevel = when {
            ph < 6.0 -> SoilLevel.LOW
            ph <= 7.5 -> SoilLevel.MEDIUM
            else -> SoilLevel.HIGH
        }
        val phAdvice = when (phLevel) {
            SoilLevel.LOW -> SoilParameterAdvice(
                parameterKey = "pH",
                labelEn = "Soil pH (Acidic)",
                labelKn = "ಮಣ್ಣಿನ pH (ಆಮ್ಲೀಯ)",
                valueText = String.format("%.1f", ph),
                level = SoilLevel.LOW,
                adviceEn = "Soil is acidic (< 6.0). Apply agricultural lime before sowing and mix well with compost to improve nutrient uptake.",
                adviceKn = "ಮಣ್ಣು ಆಮ್ಲೀಯವಾಗಿದೆ (< 6.0). ಬಿತ್ತನೆಗೂ ಮುನ್ನ ಕೃಷಿ ಸುಣ್ಣವನ್ನು ಕೊಟ್ಟಿಗೆ ಗೊಬ್ಬರದೊಂದಿಗೆ ಮಿಶ್ರಣ ಮಾಡಿ ಹಾಕಿ."
            )
            SoilLevel.MEDIUM -> SoilParameterAdvice(
                parameterKey = "pH",
                labelEn = "Soil pH (Balanced)",
                labelKn = "ಮಣ್ಣಿನ pH (ಸಮತೋಲಿತ)",
                valueText = String.format("%.1f", ph),
                level = SoilLevel.MEDIUM,
                adviceEn = "Ideal soil pH (6.0–7.5) for Ragi, Maize, Tomato, Onion, and Groundnut. Maintain with yearly farmyard manure.",
                adviceKn = "ರಾಗಿ, ಮೆಕ್ಕೆಜೋಳ, ಟೊಮೆಟೊ, ಈರುಳ್ಳಿ ಮತ್ತು ಶೇಂಗಾ ಬೆಳೆಗಳಿಗೆ ಉತ್ತಮ pH (6.0–7.5) ಇದೆ. ಪ್ರತಿ ವರ್ಷ ಕೊಟ್ಟಿಗೆ ಗೊಬ್ಬರ ಹಾಕಿ ಕಾಪಾಡಿ."
            )
            SoilLevel.HIGH -> SoilParameterAdvice(
                parameterKey = "pH",
                labelEn = "Soil pH (Alkaline)",
                labelKn = "ಮಣ್ಣಿನ pH (ಕ್ಷಾರೀಯ)",
                valueText = String.format("%.1f", ph),
                level = SoilLevel.HIGH,
                adviceEn = "Soil is alkaline (> 7.5). Apply gypsum as per local KVK advice and add plenty of green manure or FYM.",
                adviceKn = "ಮಣ್ಣು ಕ್ಷಾರೀಯವಾಗಿದೆ (> 7.5). ಹಸಿರೆಲೆ ಗೊಬ್ಬರ, ಕೊಟ್ಟಿಗೆ ಗೊಬ್ಬರ ಹಾಗೂ ತಜ್ಞರ ಸಲಹೆಯಂತೆ ಜಿಪ್ಸಂ ಬಳಸಿ."
            )
        }

        val nLevel = when {
            nitrogen < 280.0 -> SoilLevel.LOW
            nitrogen <= 560.0 -> SoilLevel.MEDIUM
            else -> SoilLevel.HIGH
        }
        val nAdvice = when (nLevel) {
            SoilLevel.LOW -> SoilParameterAdvice(
                parameterKey = "N",
                labelEn = "Nitrogen (N)",
                labelKn = "ಸಾರಜನಕ (N)",
                valueText = "${nitrogen.toInt()} kg/ha",
                level = SoilLevel.LOW,
                adviceEn = "Low Nitrogen (< 280 kg/ha). Apply Urea in 2–3 split doses or add neem-coated urea + vermicompost for leafy growth.",
                adviceKn = "ಸಾರಜನಕ ಕಡಿಮೆ ಇದೆ (< 280 ಕೆಜಿ/ಹೆ). ಯೂರಿಯಾವನ್ನು 2–3 ಕಂತುಗಳಲ್ಲಿ ನೀಡಿ ಮತ್ತು ಎರೆಹುಳು ಗೊಬ್ಬರ ಸೇರಿಸಿ."
            )
            SoilLevel.MEDIUM -> SoilParameterAdvice(
                parameterKey = "N",
                labelEn = "Nitrogen (N)",
                labelKn = "ಸಾರಜನಕ (N)",
                valueText = "${nitrogen.toInt()} kg/ha",
                level = SoilLevel.MEDIUM,
                adviceEn = "Medium Nitrogen (280–560 kg/ha). Follow standard recommended dose for your crop and avoid over-applying urea.",
                adviceKn = "ಸಾರಜನಕ ಮಧ್ಯಮ ಮಟ್ಟದಲ್ಲಿದೆ (280–560 ಕೆಜಿ/ಹೆ). ಬೆಳೆಗೆ ಶಿಫಾರಸು ಮಾಡಿದ ಸಾಮಾನ್ಯ ಪ್ರಮಾಣವನ್ನು ಮಾತ್ರ ಬಳಸಿ."
            )
            SoilLevel.HIGH -> SoilParameterAdvice(
                parameterKey = "N",
                labelEn = "Nitrogen (N)",
                labelKn = "ಸಾರಜನಕ (N)",
                valueText = "${nitrogen.toInt()} kg/ha",
                level = SoilLevel.HIGH,
                adviceEn = "High Nitrogen (> 560 kg/ha). Reduce urea by 25% to save money and prevent excessive soft leafy growth that attracts pests.",
                adviceKn = "ಸಾರಜನಕ ಹೆಚ್ಚಾಗಿದೆ (> 560 ಕೆಜಿ/ಹೆ). ಯೂರಿಯಾ ಬಳಕೆಯನ್ನು ಶೇ. 25 ಕಡಿಮೆ ಮಾಡಿ — ಹಣ ಉಳಿಯುತ್ತದೆ ಮತ್ತು ಕೀಟ ಬಾಧೆ ತಗ್ಗುತ್ತದೆ."
            )
        }

        val pLevel = when {
            phosphorus < 10.0 -> SoilLevel.LOW
            phosphorus <= 25.0 -> SoilLevel.MEDIUM
            else -> SoilLevel.HIGH
        }
        val pAdvice = when (pLevel) {
            SoilLevel.LOW -> SoilParameterAdvice(
                parameterKey = "P",
                labelEn = "Phosphorus (P)",
                labelKn = "ರಂಜಕ (P)",
                valueText = "${phosphorus.toInt()} kg/ha",
                level = SoilLevel.LOW,
                adviceEn = "Low Phosphorus (< 10 kg/ha). Apply DAP or Single Super Phosphate (SSP) at sowing time near the root zone for strong roots.",
                adviceKn = "ರಂಜಕ ಕಡಿಮೆ ಇದೆ (< 10 ಕೆಜಿ/ಹೆ). ಬಿತ್ತನೆ ಸಮಯದಲ್ಲಿ ಬೇರಿನ ಬಳಿ ಡಿಎಪಿ (DAP) ಅಥವಾ ಎಸ್‌ಎಸ್‌ಪಿ (SSP) ಗೊಬ್ಬರ ನೀಡಿ."
            )
            SoilLevel.MEDIUM -> SoilParameterAdvice(
                parameterKey = "P",
                labelEn = "Phosphorus (P)",
                labelKn = "ರಂಜಕ (P)",
                valueText = "${phosphorus.toInt()} kg/ha",
                level = SoilLevel.MEDIUM,
                adviceEn = "Medium Phosphorus (10–25 kg/ha). Standard basal dose at planting is enough for healthy flowering and root growth.",
                adviceKn = "ರಂಜಕ ಮಧ್ಯಮ ಮಟ್ಟದಲ್ಲಿದೆ (10–25 ಕೆಜಿ/ಹೆ). ಬಿತ್ತನೆ ಸಮಯದ ಸಾಮಾನ್ಯ ಪ್ರಮಾಣ ಸಾಕಾಗುತ್ತದೆ."
            )
            SoilLevel.HIGH -> SoilParameterAdvice(
                parameterKey = "P",
                labelEn = "Phosphorus (P)",
                labelKn = "ರಂಜಕ (P)",
                valueText = "${phosphorus.toInt()} kg/ha",
                level = SoilLevel.HIGH,
                adviceEn = "High Phosphorus (> 25 kg/ha). Skip or cut DAP by 25–30% this season; excess phosphorus blocks zinc uptake.",
                adviceKn = "ರಂಜಕ ಹೆಚ್ಚಾಗಿದೆ (> 25 ಕೆಜಿ/ಹೆ). ಈ ಬಾರಿ ಡಿಎಪಿ ಕಡಿಮೆ ಮಾಡಿ; ಹೆಚ್ಚಿನ ರಂಜಕವು ಜಿಂಕ್ ಪೋಷಕಾಂಶ ಹೀರುವಿಕೆಯನ್ನು ತಡೆಯುತ್ತದೆ."
            )
        }

        val kLevel = when {
            potassium < 110.0 -> SoilLevel.LOW
            potassium <= 280.0 -> SoilLevel.MEDIUM
            else -> SoilLevel.HIGH
        }
        val kAdvice = when (kLevel) {
            SoilLevel.LOW -> SoilParameterAdvice(
                parameterKey = "K",
                labelEn = "Potassium (K)",
                labelKn = "ಪೊಟ್ಯಾಶ್ (K)",
                valueText = "${potassium.toInt()} kg/ha",
                level = SoilLevel.LOW,
                adviceEn = "Low Potassium (< 110 kg/ha). Apply Muriate of Potash (MOP) or wood ash/compost to improve fruit quality and drought tolerance.",
                adviceKn = "ಪೊಟ್ಯಾಶ್ ಕಡಿಮೆ ಇದೆ (< 110 ಕೆಜಿ/ಹೆ). ಬೆಳೆ ಗಾತ್ರ ಮತ್ತು ಬರ ಸಹಿಷ್ಣುತೆ ಹೆಚ್ಚಿಸಲು ಎಂಒಪಿ (MOP) ಅಥವಾ ಬೂದಿ/ಕಾಂಪೋಸ್ಟ್ ಬಳಸಿ."
            )
            SoilLevel.MEDIUM -> SoilParameterAdvice(
                parameterKey = "K",
                labelEn = "Potassium (K)",
                labelKn = "ಪೊಟ್ಯಾಶ್ (K)",
                valueText = "${potassium.toInt()} kg/ha",
                level = SoilLevel.MEDIUM,
                adviceEn = "Medium Potassium (110–280 kg/ha). Apply standard crop-specific potash dose for good grain/fruit weight.",
                adviceKn = "ಪೊಟ್ಯಾಶ್ ಮಧ್ಯಮ ಮಟ್ಟದಲ್ಲಿದೆ (110–280 ಕೆಜಿ/ಹೆ). ಉತ್ತಮ ಕಾಳು ಮತ್ತು ಹಣ್ಣಿನ ತೂಕಕ್ಕಾಗಿ ಶಿಫಾರಸು ಮಾಡಿದ ಪ್ರಮಾಣ ಬಳಸಿ."
            )
            SoilLevel.HIGH -> SoilParameterAdvice(
                parameterKey = "K",
                labelEn = "Potassium (K)",
                labelKn = "ಪೊಟ್ಯಾಶ್ (K)",
                valueText = "${potassium.toInt()} kg/ha",
                level = SoilLevel.HIGH,
                adviceEn = "High Potassium (> 280 kg/ha). Reduce MOP fertilizer by 25% and retain crop residue in the field.",
                adviceKn = "ಪೊಟ್ಯಾಶ್ ಹೆಚ್ಚಾಗಿದೆ (> 280 ಕೆಜಿ/ಹೆ). ಎಂಒಪಿ ಗೊಬ್ಬರವನ್ನು ಶೇ. 25 ಕಡಿಮೆ ಮಾಡಿ ಮತ್ತು ಬೆಳೆ ತ್ಯಾಜ್ಯವನ್ನು ಮಣ್ಣಿಗೆ ಸೇರಿಸಿ."
            )
        }

        val lowCount = listOf(nLevel, pLevel, kLevel).count { it == SoilLevel.LOW }
        val summaryEn = when {
            lowCount >= 2 -> "Multiple nutrients are low. Prioritize organic compost + targeted basal fertilizer before sowing."
            phLevel != SoilLevel.MEDIUM -> "Adjust soil pH first so crops can absorb N, P, and K effectively."
            else -> "Overall soil balance looks healthy. Follow split fertilizer application and keep adding organic matter."
        }
        val summaryKn = when {
            lowCount >= 2 -> "ಹಲವು ಪೋಷಕಾಂಶಗಳು ಕಡಿಮೆಯಿವೆ. ಬಿತ್ತನೆಗೆ ಮುನ್ನ ಕೊಟ್ಟಿಗೆ ಗೊಬ್ಬರ ಮತ್ತು ಅಗತ್ಯ ಮೂಲ ಗೊಬ್ಬರವನ್ನು ಆದ್ಯತೆಯ ಮೇಲೆ ನೀಡಿ."
            phLevel != SoilLevel.MEDIUM -> "ಬೆಳೆಗಳು N, P, K ಪೋಷಕಾಂಶಗಳನ್ನು ಸರಿಯಾಗಿ ಹೀರಿಕೊಳ್ಳಲು ಮೊದಲು ಮಣ್ಣಿನ pH ಸರಿಪಡಿಸಿ."
            else -> "ಮಣ್ಣಿನ ಆರೋಗ್ಯ ಉತ್ತಮವಾಗಿದೆ. ಗೊಬ್ಬರವನ್ನು ಕಂತುಗಳಲ್ಲಿ ನೀಡಿ ಮತ್ತು ಸಾವಯವ ಗೊಬ್ಬರವನ್ನು ಮುಂದುವರಿಸಿ."
        }

        return SoilAnalysisResult(
            phAdvice = phAdvice,
            nitrogenAdvice = nAdvice,
            phosphorusAdvice = pAdvice,
            potassiumAdvice = kAdvice,
            summaryEn = summaryEn,
            summaryKn = summaryKn
        )
    }
}
