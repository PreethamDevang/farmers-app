package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.smartKisanDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_kisan_prefs")

enum class AppLanguage(val code: String) {
    KANNADA("kn"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == ENGLISH.code) ENGLISH else KANNADA
    }
}

enum class ThemePreference {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromName(name: String?): ThemePreference =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.KANNADA,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val districtId: String = "mysuru",
    val talukId: String = "mysuru_taluk",
    val cropId: String = "tomato",
    val selectedMarket: String = "",
    val useGpsLocation: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme_mode")
        val DISTRICT_ID = stringPreferencesKey("district_id")
        val TALUK_ID = stringPreferencesKey("taluk_id")
        val CROP_ID = stringPreferencesKey("crop_id")
        val SELECTED_MARKET = stringPreferencesKey("selected_market")
        val USE_GPS = booleanPreferencesKey("use_gps")
    }

    val preferencesFlow: Flow<UserPreferences> = context.smartKisanDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themePreference = ThemePreference.fromName(prefs[Keys.THEME]),
            districtId = prefs[Keys.DISTRICT_ID] ?: "mysuru",
            talukId = prefs[Keys.TALUK_ID] ?: "mysuru_taluk",
            cropId = prefs[Keys.CROP_ID] ?: "tomato",
            selectedMarket = prefs[Keys.SELECTED_MARKET] ?: "",
            useGpsLocation = prefs[Keys.USE_GPS] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.smartKisanDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.smartKisanDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setDistrictAndTaluk(districtId: String, talukId: String, useGps: Boolean = false) {
        context.smartKisanDataStore.edit {
            it[Keys.DISTRICT_ID] = districtId
            it[Keys.TALUK_ID] = talukId
            it[Keys.USE_GPS] = useGps
            it[Keys.SELECTED_MARKET] = ""
        }
    }

    suspend fun setCropId(cropId: String) {
        context.smartKisanDataStore.edit { it[Keys.CROP_ID] = cropId }
    }

    suspend fun setSelectedMarket(market: String) {
        context.smartKisanDataStore.edit { it[Keys.SELECTED_MARKET] = market }
    }
}
