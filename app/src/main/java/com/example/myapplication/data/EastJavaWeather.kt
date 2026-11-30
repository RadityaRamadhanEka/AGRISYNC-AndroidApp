package com.example.myapplication.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class EastJavaCity(
    val id: String,
    val name: String,
    val regionNote: String,
    val latitude: Double,
    val longitude: Double
)

enum class WeatherVisualType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    STORM
}

data class WeatherSnapshot(
    val cityId: String,
    val cityName: String,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val observedTimeIso: String,
    val fetchedAtEpochMs: Long,
    val isFromCache: Boolean = false
) {
    val roundedTempC: Int
        get() = temperatureC.roundToInt()

    val roundedApparentTempC: Int
        get() = apparentTemperatureC.roundToInt()

    val conditionLabel: String
        get() = WeatherCodeMapper.labelFor(weatherCode, isDay)

    val shortConditionLabel: String
        get() = WeatherCodeMapper.shortLabelFor(weatherCode, isDay)

    val visualType: WeatherVisualType
        get() = WeatherCodeMapper.visualTypeFor(weatherCode, isDay)

    val observedClockWib: String
        get() {
            val tIndex = observedTimeIso.indexOf('T')
            if (tIndex == -1 || tIndex + 5 >= observedTimeIso.length) return "WIB"
            val clock = observedTimeIso.substring(tIndex + 1, tIndex + 6)
            return if (clock.length == 5 && clock[2] == ':') "$clock WIB" else "WIB"
        }
}

object EastJavaWeatherCatalog {
    val cities: List<EastJavaCity> = listOf(
        EastJavaCity("surabaya", "Surabaya", "Ibu Kota Jawa Timur", -7.2575, 112.7521),
        EastJavaCity("malang", "Malang", "Dataran Tinggi & Hortikultura", -7.9666, 112.6326),
        EastJavaCity("batu", "Kota Batu", "Sentra Sayur & Buah", -7.8671, 112.5239),
        EastJavaCity("sidoarjo", "Sidoarjo", "Delta Brantas", -7.4478, 112.7183),
        EastJavaCity("kediri", "Kediri", "Sentra Pangan & Cabai", -7.8480, 112.0178),
        EastJavaCity("blitar", "Blitar", "Pertanian & Perkebunan", -8.0955, 112.1609),
        EastJavaCity("jember", "Jember", "Tapal Kuda & Agribisnis", -8.1845, 113.6681),
        EastJavaCity("banyuwangi", "Banyuwangi", "Ujung Timur Jawa Timur", -8.2191, 114.3691),
        EastJavaCity("pasuruan", "Pasuruan", "Lahan Subur & Dataran", -7.6453, 112.9075),
        EastJavaCity("gresik", "Gresik", "Pesisir Utara Jawa Timur", -7.1566, 112.6555)
    )

    val defaultCity: EastJavaCity = cities.first()

    fun findById(id: String?): EastJavaCity =
        cities.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: defaultCity
}

object WeatherCodeMapper {
    fun labelFor(code: Int, isDay: Boolean): String = when (code) {
        0 -> if (isDay) "Cerah" else "Cerah Malam"
        1, 2 -> "Cerah Berawan"
        3 -> "Mendung"
        45, 48 -> "Berkabut"
        51, 53, 55, 56, 57 -> "Gerimis"
        61, 80 -> "Hujan Ringan"
        63, 66, 81 -> "Hujan Sedang"
        65, 67, 82 -> "Hujan Deras"
        95, 96, 99 -> "Badai Petir"
        else -> "Berawan"
    }

    fun shortLabelFor(code: Int, isDay: Boolean): String = when (code) {
        0 -> "Cerah"
        1, 2 -> "Berawan"
        3 -> "Mendung"
        45, 48 -> "Kabut"
        51, 53, 55, 56, 57 -> "Gerimis"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Hujan"
        95, 96, 99 -> "Badai"
        else -> "Berawan"
    }

    fun visualTypeFor(code: Int, isDay: Boolean): WeatherVisualType = when (code) {
        0 -> if (isDay) WeatherVisualType.CLEAR_DAY else WeatherVisualType.CLEAR_NIGHT
        1, 2 -> WeatherVisualType.PARTLY_CLOUDY
        3 -> WeatherVisualType.CLOUDY
        45, 48 -> WeatherVisualType.FOG
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherVisualType.RAIN
        95, 96, 99 -> WeatherVisualType.STORM
        else -> WeatherVisualType.CLOUDY
    }
}

object WibTimeUtils {
    private val wibTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")
    private val dayNames = mapOf(
        Calendar.SUNDAY to "Minggu",
        Calendar.MONDAY to "Senin",
        Calendar.TUESDAY to "Selasa",
        Calendar.WEDNESDAY to "Rabu",
        Calendar.THURSDAY to "Kamis",
        Calendar.FRIDAY to "Jumat",
        Calendar.SATURDAY to "Sabtu"
    )
    private val monthNames = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun greetingForHour(hourOfDay: Int): String = when (hourOfDay) {
        in 4..10 -> "Selamat Pagi,"
        in 11..14 -> "Selamat Siang,"
        in 15..17 -> "Selamat Sore,"
        else -> "Selamat Malam,"
    }

    fun currentWibGreeting(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(wibTimeZone).apply { timeInMillis = nowMs }
        return greetingForHour(cal.get(Calendar.HOUR_OF_DAY))
    }

    fun currentWibDateLabel(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(wibTimeZone).apply { timeInMillis = nowMs }
        val dayName = dayNames[cal.get(Calendar.DAY_OF_WEEK)] ?: "Hari ini"
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val monthIdx = cal.get(Calendar.MONTH).coerceIn(0, monthNames.lastIndex)
        return "$dayName, $dayOfMonth ${monthNames[monthIdx]}"
    }
}

object OpenMeteoParser {
    private val currentObjectStartRegex = Regex(""""current"\s*:\s*\{""")

    fun buildForecastUrl(city: EastJavaCity): String {
        val lat = String.format(Locale.US, "%.4f", city.latitude)
        val lon = String.format(Locale.US, "%.4f", city.longitude)
        return "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&timezone=Asia%2FJakarta"
    }

    fun parseResponse(
        json: String,
        city: EastJavaCity,
        fetchedAtEpochMs: Long = System.currentTimeMillis()
    ): WeatherSnapshot? {
        val currentBlock = extractCurrentBlock(json) ?: return null
        val temperatureC = extractDoubleField(currentBlock, "temperature_2m") ?: return null
        val apparentTemperatureC = extractDoubleField(currentBlock, "apparent_temperature") ?: temperatureC
        val humidityPercent = (extractDoubleField(currentBlock, "relative_humidity_2m") ?: 70.0)
            .roundToInt()
            .coerceIn(0, 100)
        val windSpeedKmh = extractDoubleField(currentBlock, "wind_speed_10m") ?: 0.0
        val weatherCode = extractIntField(currentBlock, "weather_code") ?: 0
        val isDayInt = extractIntField(currentBlock, "is_day") ?: 1
        val observedTimeIso = extractStringField(currentBlock, "time").orEmpty()

        return WeatherSnapshot(
            cityId = city.id,
            cityName = city.name,
            temperatureC = temperatureC,
            apparentTemperatureC = apparentTemperatureC,
            humidityPercent = humidityPercent,
            windSpeedKmh = windSpeedKmh,
            weatherCode = weatherCode,
            isDay = isDayInt != 0,
            observedTimeIso = observedTimeIso,
            fetchedAtEpochMs = fetchedAtEpochMs,
            isFromCache = false
        )
    }

    private fun extractCurrentBlock(json: String): String? {
        val match = currentObjectStartRegex.find(json) ?: return null
        val openBraceIndex = match.range.last
        var depth = 0
        var inString = false
        var escaped = false

        for (i in openBraceIndex until json.length) {
            val ch = json[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inString) {
                escaped = true
                continue
            }
            if (ch == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (ch == '{') depth++
                else if (ch == '}') {
                    depth--
                    if (depth == 0) {
                        return json.substring(openBraceIndex, i + 1)
                    }
                }
            }
        }
        return null
    }

    private fun extractDoubleField(block: String, key: String): Double? {
        val regex = Regex(""""${Regex.escape(key)}"\s*:\s*(-?\d+(?:\.\d+)?)""")
        return regex.find(block)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    }

    private fun extractIntField(block: String, key: String): Int? {
        val regex = Regex(""""${Regex.escape(key)}"\s*:\s*(-?\d+)""")
        return regex.find(block)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun extractStringField(block: String, key: String): String? {
        val regex = Regex(""""${Regex.escape(key)}"\s*:\s*"([^"]*)"""")
        return regex.find(block)?.groupValues?.getOrNull(1)
    }
}

object EastJavaWeatherRepository {
    suspend fun fetchCurrentWeather(city: EastJavaCity): Result<WeatherSnapshot> =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(OpenMeteoParser.buildForecastUrl(city))
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "AgriSync-Android/1.0")
                }

                val statusCode = connection.responseCode
                if (statusCode !in 200..299) {
                    return@withContext Result.failure(
                        IllegalStateException("HTTP $statusCode dari Open-Meteo")
                    )
                }

                val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8))
                    .use { it.readText() }
                val snapshot = OpenMeteoParser.parseResponse(body, city)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Format respons cuaca tidak valid")
                    )

                Result.success(snapshot)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                connection?.disconnect()
            }
        }
}
