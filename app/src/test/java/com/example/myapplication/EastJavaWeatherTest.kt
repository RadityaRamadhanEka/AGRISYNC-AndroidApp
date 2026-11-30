package com.example.myapplication

import com.example.myapplication.data.EastJavaWeatherCatalog
import com.example.myapplication.data.OpenMeteoParser
import com.example.myapplication.data.WeatherCodeMapper
import com.example.myapplication.data.WeatherVisualType
import com.example.myapplication.data.WibTimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EastJavaWeatherTest {

    @Test
    fun buildForecastUrl_usesDotDecimalsAndJakartaTimezone() {
        val batu = EastJavaWeatherCatalog.findById("batu")
        val url = OpenMeteoParser.buildForecastUrl(batu)

        assertTrue(url.contains("latitude=-7.8671"))
        assertTrue(url.contains("longitude=112.5239"))
        assertTrue(url.contains("timezone=Asia%2FJakarta"))
        assertFalse(url.contains("latitude=-7,"))
    }

    @Test
    fun parseResponse_parsesRealisticOpenMeteoPayload() {
        val payload = """
            {
              "latitude": -7.25,
              "longitude": 112.75,
              "timezone": "Asia/Jakarta",
              "current_units": {
                "time": "iso8601",
                "interval": "seconds",
                "temperature_2m": "°C",
                "relative_humidity_2m": "%",
                "apparent_temperature": "°C",
                "is_day": "",
                "weather_code": "wmo code",
                "wind_speed_10m": "km/h"
              },
              "current": {
                "time": "2026-11-30T15:30",
                "interval": 900,
                "temperature_2m": 31.4,
                "relative_humidity_2m": 68,
                "apparent_temperature": 35.6,
                "is_day": 1,
                "weather_code": 2,
                "wind_speed_10m": 12.3
              }
            }
        """.trimIndent()

        val surabaya = EastJavaWeatherCatalog.findById("surabaya")
        val snapshot = OpenMeteoParser.parseResponse(payload, surabaya, fetchedAtEpochMs = 123456L)

        assertNotNull(snapshot)
        snapshot!!
        assertEquals("surabaya", snapshot.cityId)
        assertEquals("Surabaya", snapshot.cityName)
        assertEquals(31.4, snapshot.temperatureC, 0.001)
        assertEquals(31, snapshot.roundedTempC)
        assertEquals(36, snapshot.roundedApparentTempC)
        assertEquals(68, snapshot.humidityPercent)
        assertEquals(12.3, snapshot.windSpeedKmh, 0.001)
        assertEquals(2, snapshot.weatherCode)
        assertTrue(snapshot.isDay)
        assertEquals("15:30 WIB", snapshot.observedClockWib)
        assertEquals("Cerah Berawan", snapshot.conditionLabel)
        assertEquals("Berawan", snapshot.shortConditionLabel)
        assertEquals(WeatherVisualType.PARTLY_CLOUDY, snapshot.visualType)
        assertFalse(snapshot.isFromCache)
    }

    @Test
    fun parseResponse_returnsNullForMissingCurrentBlock() {
        val surabaya = EastJavaWeatherCatalog.defaultCity
        assertNull(OpenMeteoParser.parseResponse("""{"error":true}""", surabaya))
        assertNull(OpenMeteoParser.parseResponse("not json", surabaya))
    }

    @Test
    fun weatherCodeMapper_mapsAllMajorConditions() {
        assertEquals("Cerah", WeatherCodeMapper.labelFor(0, isDay = true))
        assertEquals(WeatherVisualType.CLEAR_DAY, WeatherCodeMapper.visualTypeFor(0, isDay = true))

        assertEquals("Cerah Malam", WeatherCodeMapper.labelFor(0, isDay = false))
        assertEquals(WeatherVisualType.CLEAR_NIGHT, WeatherCodeMapper.visualTypeFor(0, isDay = false))

        assertEquals("Cerah Berawan", WeatherCodeMapper.labelFor(1, isDay = true))
        assertEquals(WeatherVisualType.PARTLY_CLOUDY, WeatherCodeMapper.visualTypeFor(2, isDay = true))

        assertEquals("Mendung", WeatherCodeMapper.labelFor(3, isDay = true))
        assertEquals(WeatherVisualType.CLOUDY, WeatherCodeMapper.visualTypeFor(3, isDay = true))

        assertEquals("Berkabut", WeatherCodeMapper.labelFor(45, isDay = true))
        assertEquals(WeatherVisualType.FOG, WeatherCodeMapper.visualTypeFor(48, isDay = true))

        assertEquals("Gerimis", WeatherCodeMapper.labelFor(53, isDay = true))
        assertEquals("Hujan Ringan", WeatherCodeMapper.labelFor(61, isDay = true))
        assertEquals(WeatherVisualType.RAIN, WeatherCodeMapper.visualTypeFor(80, isDay = true))

        assertEquals("Badai Petir", WeatherCodeMapper.labelFor(95, isDay = true))
        assertEquals(WeatherVisualType.STORM, WeatherCodeMapper.visualTypeFor(99, isDay = true))

        assertEquals("Berawan", WeatherCodeMapper.labelFor(999, isDay = true))
        assertEquals(WeatherVisualType.CLOUDY, WeatherCodeMapper.visualTypeFor(999, isDay = true))
    }

    @Test
    fun wibTimeUtils_coversAllFourGreetingWindows() {
        assertEquals("Selamat Pagi,", WibTimeUtils.greetingForHour(4))
        assertEquals("Selamat Pagi,", WibTimeUtils.greetingForHour(10))
        assertEquals("Selamat Siang,", WibTimeUtils.greetingForHour(11))
        assertEquals("Selamat Siang,", WibTimeUtils.greetingForHour(14))
        assertEquals("Selamat Sore,", WibTimeUtils.greetingForHour(15))
        assertEquals("Selamat Sore,", WibTimeUtils.greetingForHour(17))
        assertEquals("Selamat Malam,", WibTimeUtils.greetingForHour(18))
        assertEquals("Selamat Malam,", WibTimeUtils.greetingForHour(3))
    }

    @Test
    fun catalogFindById_returnsMatchOrDefaultsToSurabaya() {
        assertEquals(10, EastJavaWeatherCatalog.cities.size)
        assertEquals("Malang", EastJavaWeatherCatalog.findById("malang").name)
        assertEquals("Kota Batu", EastJavaWeatherCatalog.findById("BATU").name)
        assertEquals("Surabaya", EastJavaWeatherCatalog.findById("tidak-ada").name)
        assertEquals("Surabaya", EastJavaWeatherCatalog.findById(null).name)
    }
}
