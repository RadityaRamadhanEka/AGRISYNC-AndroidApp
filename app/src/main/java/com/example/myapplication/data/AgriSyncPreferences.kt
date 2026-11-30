package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import kotlin.math.roundToInt

/**
 * Persisted user profile shown on Home, Settings, and Edit Profile screens.
 */
data class UserProfile(
    val fullName: String = "Raditya",
    val email: String = "raditya@agrisync.com",
    val farmRole: String = "Farm Manager"
)

/**
 * Persisted notification toggle state used in NotificationPreferencesScreen.
 */
data class NotificationSettings(
    val systemAlerts: Boolean = true,
    val cropReminders: Boolean = true,
    val weeklyReports: Boolean = true,
    val appUpdates: Boolean = false
)

/**
 * Persisted ecosystem control toggles synced with DigitalTwinScreen and its 3D scene.
 */
data class DigitalTwinControlState(
    val growLightOn: Boolean = true,
    val nutritionOn: Boolean = true,
    val waterPumpOn: Boolean = false,
    val fanOn: Boolean = false
) {
    val activeCount: Int
        get() = listOf(growLightOn, nutritionOn, waterPumpOn, fanOn).count { it }
}

enum class FoliageHealthTier {
    UNDETECTED,
    HEALTHY,
    CHLOROSIS,
    STRESS
}

data class FoliageAssessment(
    val tier: FoliageHealthTier,
    val coveragePercent: Int,
    val healthScore: Int,
    val spad: Float
)

data class BepProjection(
    val deltaKg: Float,
    val estimatedNetRp: Int,
    val isProfit: Boolean,
    val isBreakEven: Boolean
)

/**
 * Pure Kotlin domain calculations shared across screens and verified via JVM unit tests.
 */
object AgriCalculations {
    const val BEP_MARGIN_PER_KG_RP = 14_200f

    fun calculateBepProjection(
        currentHarvestKg: Float,
        bepKg: Float = 112f,
        marginPerKgRp: Float = BEP_MARGIN_PER_KG_RP
    ): BepProjection {
        val deltaKg = currentHarvestKg - bepKg
        val estimatedNetRp = (deltaKg * marginPerKgRp).toInt()
        return BepProjection(
            deltaKg = deltaKg,
            estimatedNetRp = estimatedNetRp,
            isProfit = estimatedNetRp > 0,
            isBreakEven = estimatedNetRp == 0
        )
    }

    fun daysInMonth(monthZeroBased: Int, year: Int): Int {
        return when (monthZeroBased) {
            0, 2, 4, 6, 7, 9, 11 -> 31
            3, 5, 8, 10 -> 30
            1 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
            else -> 31
        }
    }

    fun classifyFoliageRatios(
        greenRatio: Float,
        yellowRatio: Float,
        brownRatio: Float
    ): FoliageAssessment {
        val safeGreen = greenRatio.coerceIn(0f, 1f)
        val safeYellow = yellowRatio.coerceIn(0f, 1f)
        val safeBrown = brownRatio.coerceIn(0f, 1f)
        val foliageRatio = (safeGreen + safeYellow + safeBrown).coerceAtLeast(0f)
        val coveragePercent = (foliageRatio * 100f).roundToInt().coerceIn(0, 100)

        if (foliageRatio < 0.08f) {
            return FoliageAssessment(
                tier = FoliageHealthTier.UNDETECTED,
                coveragePercent = coveragePercent,
                healthScore = 0,
                spad = 0f
            )
        }

        val healthyShare = (safeGreen / foliageRatio).coerceIn(0f, 1f)
        val yellowShare = (safeYellow / foliageRatio).coerceIn(0f, 1f)
        val brownShare = (safeBrown / foliageRatio).coerceIn(0f, 1f)

        return when {
            healthyShare >= 0.72f && safeBrown < 0.12f -> {
                val normalized = ((healthyShare - 0.72f) / 0.28f).coerceIn(0f, 1f)
                val score = (84 + normalized * 13f).roundToInt().coerceIn(84, 97)
                val spad = 38.0f + normalized * 8.5f
                FoliageAssessment(
                    tier = FoliageHealthTier.HEALTHY,
                    coveragePercent = coveragePercent,
                    healthScore = score,
                    spad = spad
                )
            }
            safeYellow >= safeBrown -> {
                val severity = yellowShare.coerceIn(0f, 1f)
                val score = (78 - severity * 20f).roundToInt().coerceIn(58, 78)
                val spad = (35.0f - severity * 9.0f).coerceIn(26.0f, 35.0f)
                FoliageAssessment(
                    tier = FoliageHealthTier.CHLOROSIS,
                    coveragePercent = coveragePercent,
                    healthScore = score,
                    spad = spad
                )
            }
            else -> {
                val severity = brownShare.coerceIn(0f, 1f)
                val score = (64 - severity * 22f).roundToInt().coerceIn(42, 64)
                val spad = (32.0f - severity * 10.0f).coerceIn(22.0f, 32.0f)
                FoliageAssessment(
                    tier = FoliageHealthTier.STRESS,
                    coveragePercent = coveragePercent,
                    healthScore = score,
                    spad = spad
                )
            }
        }
    }
}

/**
 * Lightweight SharedPreferences persistence for user session, profile, theme, notifications,
 * and IoT automation/device state across process restarts.
 */
class AgriSyncPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit { putBoolean(KEY_DARK_MODE, value) }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(value) = prefs.edit { putBoolean(KEY_LOGGED_IN, value) }

    var isIotAutoMode: Boolean
        get() = prefs.getBoolean(KEY_IOT_AUTO_MODE, false)
        set(value) = prefs.edit { putBoolean(KEY_IOT_AUTO_MODE, value) }

    var selectedWeatherCityId: String
        get() = prefs.getString(KEY_WEATHER_CITY_ID, EastJavaWeatherCatalog.defaultCity.id)
            ?: EastJavaWeatherCatalog.defaultCity.id
        set(value) = prefs.edit { putString(KEY_WEATHER_CITY_ID, value) }

    fun saveCachedWeather(snapshot: WeatherSnapshot) {
        prefs.edit {
            putString(KEY_WEATHER_CACHE_CITY_ID, snapshot.cityId)
            putFloat(KEY_WEATHER_CACHE_TEMP_C, snapshot.temperatureC.toFloat())
            putFloat(KEY_WEATHER_CACHE_APPARENT_C, snapshot.apparentTemperatureC.toFloat())
            putInt(KEY_WEATHER_CACHE_HUMIDITY, snapshot.humidityPercent)
            putFloat(KEY_WEATHER_CACHE_WIND_KMH, snapshot.windSpeedKmh.toFloat())
            putInt(KEY_WEATHER_CACHE_CODE, snapshot.weatherCode)
            putBoolean(KEY_WEATHER_CACHE_IS_DAY, snapshot.isDay)
            putString(KEY_WEATHER_CACHE_OBSERVED_TIME, snapshot.observedTimeIso)
            putLong(KEY_WEATHER_CACHE_FETCHED_AT, snapshot.fetchedAtEpochMs)
        }
    }

    fun getCachedWeather(cityId: String): WeatherSnapshot? {
        val cachedCityId = prefs.getString(KEY_WEATHER_CACHE_CITY_ID, null) ?: return null
        if (!cachedCityId.equals(cityId, ignoreCase = true)) return null
        if (!prefs.contains(KEY_WEATHER_CACHE_TEMP_C)) return null
        val city = EastJavaWeatherCatalog.findById(cachedCityId)
        return WeatherSnapshot(
            cityId = city.id,
            cityName = city.name,
            temperatureC = prefs.getFloat(KEY_WEATHER_CACHE_TEMP_C, 28f).toDouble(),
            apparentTemperatureC = prefs.getFloat(KEY_WEATHER_CACHE_APPARENT_C, 28f).toDouble(),
            humidityPercent = prefs.getInt(KEY_WEATHER_CACHE_HUMIDITY, 70),
            windSpeedKmh = prefs.getFloat(KEY_WEATHER_CACHE_WIND_KMH, 0f).toDouble(),
            weatherCode = prefs.getInt(KEY_WEATHER_CACHE_CODE, 0),
            isDay = prefs.getBoolean(KEY_WEATHER_CACHE_IS_DAY, true),
            observedTimeIso = prefs.getString(KEY_WEATHER_CACHE_OBSERVED_TIME, "").orEmpty(),
            fetchedAtEpochMs = prefs.getLong(KEY_WEATHER_CACHE_FETCHED_AT, 0L),
            isFromCache = true
        )
    }

    fun getUserProfile(): UserProfile {
        val defaultProfile = UserProfile()
        return UserProfile(
            fullName = prefs.getString(KEY_USER_NAME, defaultProfile.fullName) ?: defaultProfile.fullName,
            email = prefs.getString(KEY_USER_EMAIL, defaultProfile.email) ?: defaultProfile.email,
            farmRole = prefs.getString(KEY_USER_ROLE, defaultProfile.farmRole) ?: defaultProfile.farmRole
        )
    }

    fun saveUserProfile(profile: UserProfile) {
        prefs.edit {
            putString(KEY_USER_NAME, profile.fullName.trim())
            putString(KEY_USER_EMAIL, profile.email.trim())
            putString(KEY_USER_ROLE, profile.farmRole.trim())
        }
    }

    fun saveAuthenticatedUser(name: String?, email: String) {
        val current = getUserProfile()
        val updatedName = name?.trim()?.takeIf { it.isNotEmpty() } ?: current.fullName
        val updatedEmail = email.trim().takeIf { it.isNotEmpty() } ?: current.email
        prefs.edit {
            putBoolean(KEY_LOGGED_IN, true)
            putString(KEY_USER_NAME, updatedName)
            putString(KEY_USER_EMAIL, updatedEmail)
        }
    }

    fun clearSession() {
        prefs.edit { putBoolean(KEY_LOGGED_IN, false) }
    }

    fun getNotificationSettings(): NotificationSettings {
        val defaults = NotificationSettings()
        return NotificationSettings(
            systemAlerts = prefs.getBoolean(KEY_NOTIF_SYSTEM, defaults.systemAlerts),
            cropReminders = prefs.getBoolean(KEY_NOTIF_CROP, defaults.cropReminders),
            weeklyReports = prefs.getBoolean(KEY_NOTIF_WEEKLY, defaults.weeklyReports),
            appUpdates = prefs.getBoolean(KEY_NOTIF_UPDATES, defaults.appUpdates)
        )
    }

    fun saveNotificationSettings(settings: NotificationSettings) {
        prefs.edit {
            putBoolean(KEY_NOTIF_SYSTEM, settings.systemAlerts)
            putBoolean(KEY_NOTIF_CROP, settings.cropReminders)
            putBoolean(KEY_NOTIF_WEEKLY, settings.weeklyReports)
            putBoolean(KEY_NOTIF_UPDATES, settings.appUpdates)
        }
    }

    fun getCustomDeviceSerials(): List<String> {
        val raw = prefs.getString(KEY_CUSTOM_DEVICES, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val value = array.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addCustomDeviceSerial(serial: String): List<String> {
        val normalized = serial.trim()
        if (normalized.isEmpty()) return getCustomDeviceSerials()
        val current = getCustomDeviceSerials()
        if (current.any { it.equals(normalized, ignoreCase = true) }) {
            return current
        }
        val updated = current + normalized
        val array = JSONArray()
        updated.forEach { array.put(it) }
        prefs.edit { putString(KEY_CUSTOM_DEVICES, array.toString()) }
        return updated
    }

    fun getDigitalTwinControls(): DigitalTwinControlState {
        val defaults = DigitalTwinControlState()
        return DigitalTwinControlState(
            growLightOn = prefs.getBoolean(KEY_DT_GROW_LIGHT, defaults.growLightOn),
            nutritionOn = prefs.getBoolean(KEY_DT_NUTRITION, defaults.nutritionOn),
            waterPumpOn = prefs.getBoolean(KEY_DT_WATER_PUMP, defaults.waterPumpOn),
            fanOn = prefs.getBoolean(KEY_DT_FAN, defaults.fanOn)
        )
    }

    fun saveDigitalTwinControls(state: DigitalTwinControlState) {
        prefs.edit {
            putBoolean(KEY_DT_GROW_LIGHT, state.growLightOn)
            putBoolean(KEY_DT_NUTRITION, state.nutritionOn)
            putBoolean(KEY_DT_WATER_PUMP, state.waterPumpOn)
            putBoolean(KEY_DT_FAN, state.fanOn)
        }
    }

    companion object {
        private const val PREFS_NAME = "agrisync_prefs"
        private const val KEY_DARK_MODE = "is_dark_mode"
        private const val KEY_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_NOTIF_SYSTEM = "notif_system_alerts"
        private const val KEY_NOTIF_CROP = "notif_crop_reminders"
        private const val KEY_NOTIF_WEEKLY = "notif_weekly_reports"
        private const val KEY_NOTIF_UPDATES = "notif_app_updates"
        private const val KEY_IOT_AUTO_MODE = "iot_auto_mode"
        private const val KEY_CUSTOM_DEVICES = "custom_device_serials"
        private const val KEY_DT_GROW_LIGHT = "dt_grow_light"
        private const val KEY_DT_NUTRITION = "dt_nutrition"
        private const val KEY_DT_WATER_PUMP = "dt_water_pump"
        private const val KEY_DT_FAN = "dt_fan"
        private const val KEY_WEATHER_CITY_ID = "weather_city_id"
        private const val KEY_WEATHER_CACHE_CITY_ID = "weather_cache_city_id"
        private const val KEY_WEATHER_CACHE_TEMP_C = "weather_cache_temp_c"
        private const val KEY_WEATHER_CACHE_APPARENT_C = "weather_cache_apparent_c"
        private const val KEY_WEATHER_CACHE_HUMIDITY = "weather_cache_humidity"
        private const val KEY_WEATHER_CACHE_WIND_KMH = "weather_cache_wind_kmh"
        private const val KEY_WEATHER_CACHE_CODE = "weather_cache_code"
        private const val KEY_WEATHER_CACHE_IS_DAY = "weather_cache_is_day"
        private const val KEY_WEATHER_CACHE_OBSERVED_TIME = "weather_cache_observed_time"
        private const val KEY_WEATHER_CACHE_FETCHED_AT = "weather_cache_fetched_at"
    }
}
