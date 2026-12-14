# Smart Kisan (ಸ್ಮಾರ್ಟ್ ಕಿಸಾನ್) — Smart Agriculture Solution

**Smart Kisan** is a farmer-first, offline-capable Android application built with **Kotlin** and **Jetpack Compose** for small and marginal farmers in Karnataka, India (created for the *"Smart Agriculture Solution"* college community project).

It features **Kannada as the default language** with a large 1-tap toggle to **English**, high-contrast earth-and-leaf-green Light & Dark themes, big touch targets, and at most **3 taps** to reach any result.

---

## Core Features

1. **Weather & 7-Day Forecast (Open-Meteo API — No Key Needed)**
   - Auto-detects GPS location (with runtime permission) or lets farmers pick any Karnataka **District & Taluk**.
   - Displays today's temperature (°C), rain probability (%), humidity (%), and wind speed (km/h) plus a 7-day forecast.
   - Generates actionable, plain-language **farming tips** based on forecast conditions (e.g., *"Rain expected soon, avoid spraying & irrigation"*, *"Hot and dry, water in the evening"*).
   - Caches the latest forecast in **Room** for offline access.

2. **Daily Mandi Prices (data.gov.in Agmarknet API)**
   - Supports Karnataka crops (Tomato, Onion, Ragi, Maize, Paddy, Groundnut, Potato, Tur, Cotton, Green Chilli, Arecanut, Coconut) across major districts and mandis.
   - Displays **Min, Modal, and Max price per quintal (₹)** with arrival date and variety.
   - Highlights the **Best Nearby Market** (highest modal price for the chosen crop).
   - Renders a **7-day / 30-day price trend line chart** from genuinely recorded daily fetches.
   - **Strict No-Fake-Numbers Offline Rule**: If offline or unconfigured, displays the last saved Room records with a clear timestamp banner (never fabricated prices).

3. **Crop Price Alerts**
   - Farmers set a target price (`₹/Quintal`) for any crop.
   - Displays a prominent top **Target Price Reached** banner on Home and Prices screens whenever the market modal price meets or exceeds the target.

4. **Soil Health Tip Card**
   - Farmers enter **pH, Nitrogen (N), Phosphorus (P), Potassium (K)** values from their Soil Health Card.
   - Evaluates each parameter as **Low / Medium / High** and provides practical Kannada & English advice (lime, gypsum, urea split dosing, DAP/SSP, MOP/compost), saving past reports locally.

---

## Project Structure

```text
app/src/main/java/com/example/
├── domain/
│   ├── KarnatakaCatalog.kt          # Bilingual Karnataka districts, taluks, coordinates & crops
│   └── FarmingAdviceEngine.kt       # Forecast farming tips + Soil N/P/K/pH analyzer
├── data/
│   ├── remote/
│   │   ├── OpenMeteoApi.kt          # Open-Meteo forecast Retrofit service & Moshi DTOs
│   │   ├── AgmarknetApi.kt          # data.gov.in Agmarknet Retrofit service & Moshi DTOs
│   │   └── NetworkModule.kt         # Low-bandwidth timeouts, OkHttp, Moshi, Retrofit builders
│   ├── local/
│   │   ├── SmartKisanEntities.kt    # Room tables: weather_cache, mandi_prices, price_alerts, soil_readings
│   │   ├── SmartKisanDaos.kt        # Flow-based Room DAOs
│   │   ├── SmartKisanDatabase.kt    # Room database singleton
│   │   └── UserPreferencesRepository.kt # DataStore prefs (Kannada default, theme, selections)
│   └── repository/
│       ├── WeatherRepository.kt     # Live Open-Meteo + offline Room fallback
│       ├── MandiRepository.kt       # Live Agmarknet + offline Room fallback + best market logic
│       └── AlertAndSoilRepository.kt# Price alert trigger matching & soil reading persistence
└── ui/
    ├── strings/AppStrings.kt        # Complete Kannada & English localization
    ├── theme/                       # Green & earth-tone Light/Dark palettes + Outfit & Noto Sans Kannada
    ├── viewmodel/SmartKisanViewModel.kt
    ├── components/CommonComponents.kt # Big language toggle, banners, Canvas trend chart
    ├── screens/                     # HomeScreen, WeatherScreen, MandiScreen, TipsScreen
    └── SmartKisanApp.kt             # Adaptive NavigationBar / NavigationRail + BackHandler
```

---

## How to Get the `data.gov.in` Agmarknet API Key

1. Visit **[https://data.gov.in](https://data.gov.in)** and register / log in with your email.
2. Open **My Account → Generate API Key** (free for students and developers).
3. Copy your API key.
4. In **Google AI Studio**, open the **Secrets** panel and set:
   ```properties
   DATA_GOV_API_KEY=<your_api_key_here>
   ```
   *(For local Android Studio builds outside AI Studio, add `DATA_GOV_API_KEY=...` to a gitignored `.env` file in the project root—never commit real keys or hardcode them in Kotlin.)*

> **Security Note**: This project uses the Secrets Gradle Plugin (`BuildConfig.DATA_GOV_API_KEY`) for prototype/college demonstration convenience. Do not distribute a compiled APK publicly if it embeds a personal API key; for public production release, route calls through a backend proxy.

---

## Running & Testing

- **Build APK**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Run Automated Unit & Robolectric Tests**:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```

---

## 5 Project Demonstration Test Cases

All 5 demonstration test cases are implemented both in the live app and as automated tests in `app/src/test/java/com/example/SmartKisanUnitTests.kt`:

1. **Test Case 1 — Weather Loads & Farming Tip Appears**
   - *Steps*: Open the app → tap **Weather (ಹವಾಮಾನ)** → allow GPS or pick **Mysuru / Mysuru**.
   - *Expected*: Today's temperature, rain chance, humidity, wind, 7-day forecast, and forecast-based farming advice load from Open-Meteo.
2. **Test Case 2 — Mandi Prices Load & Best Nearby Market**
   - *Steps*: Tap **Prices (ಮಾರುಕಟ್ಟೆ)** → select **Tomato (ಟೊಮೆಟೊ)** and district **Mysuru** (with `DATA_GOV_API_KEY` set).
   - *Expected*: Displays Min, Modal, Max ₹/Quintal with arrival date, trend chart, and highlights the **Best Nearby Market** with the highest modal price.
3. **Test Case 3 — Offline Mode Uses Cached Data (No Fake Numbers)**
   - *Steps*: Load Weather and Mandi once online, turn off mobile data/Wi-Fi, reopen Weather and Prices.
   - *Expected*: App displays the last saved records with an *"Offline / Last saved"* banner and timestamp; uncached crops show an honest message instead of fake numbers.
4. **Test Case 4 — Kannada Default & 1-Tap Language Toggle**
   - *Steps*: Launch app on Home screen (defaults to **ಕನ್ನಡ**), tap **English** on the big language toggle card.
   - *Expected*: Entire interface (labels, crops, districts, tips, soil advice, errors) immediately switches to English and persists across restarts.
5. **Test Case 5 — Price Alert Triggers & Soil Tip Card**
   - *Steps*: On **Prices**, enter a target price ≤ current modal price (e.g., `1800`) and tap **Save Alert**. Then open **Tips (ಸಲಹೆ)** and enter `pH = 5.4`, `N = 210`, `P = 18`, `K = 310`.
   - *Expected*: A green **Target Price Reached!** banner appears at the top of Prices and Home; the Soil Tip Card displays `Low` (pH, N), `Medium` (P), `High` (K) badges with actionable Kannada/English advice.
