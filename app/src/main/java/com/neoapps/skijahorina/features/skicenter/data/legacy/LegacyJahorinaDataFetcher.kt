package com.neoapps.skijahorina.features.skicenter.data.legacy

import com.neoapps.skijahorina.BuildConfig
import com.neoapps.skijahorina.common.AppAnalytics
import com.neoapps.skijahorina.common.RetrofitClient
import com.neoapps.skijahorina.features.skicenter.JahorinaWeatherData
import com.neoapps.skijahorina.features.skicenter.applyLiftsToCache
import com.neoapps.skijahorina.features.skicenter.applyWeatherToCache
import com.neoapps.skijahorina.features.skicenter.data.ResortRefreshPolicy
import com.neoapps.skijahorina.features.skicenter.lifts.LiftInfo
import com.neoapps.skijahorina.features.skicenter.weather.ForecastDay
import com.neoapps.skijahorina.features.skicenter.weather.WeatherDataForecast
import com.neoapps.skijahorina.features.skicenter.weather.encodeForecastDays
import com.neoapps.skijahorina.features.skicenter.weather.parseCachedLifts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * On-device scraping — same path older APKs use, and fallback when Railway API is unavailable.
 */
object LegacyJahorinaDataFetcher {

    private const val PEAKVISOR_URL =
        "https://peakvisor.com/ski/bosnia-and-herzegovina/republika-srpska/jahorina/live"
    private const val LATITUDE = 43.738
    private const val LONGITUDE = 18.563

    suspend fun refreshAll() = coroutineScope {
        val liftsJob = async { refreshLifts() }
        val weatherJob = async { refreshWeather() }
        liftsJob.await()
        weatherJob.await()
    }

    suspend fun refreshLifts(force: Boolean = false): List<LiftInfo> = withContext(Dispatchers.IO) {
        if (!force && !ResortRefreshPolicy.isLiftsStale()) {
            return@withContext parseCachedLifts()
        }
        try {
            val parsedLifts = parseLiftData()
            applyLiftsToCache(parsedLifts)
            parsedLifts
        } catch (e: Exception) {
            AppAnalytics.recordException(e, "PeakVisor lift scrape failed", mapOf("resort" to "jahorina"))
            AppAnalytics.logDataFetchFailed("lifts_scrape")
            parseCachedLifts()
        }
    }

    suspend fun refreshWeather(force: Boolean = false): JahorinaWeatherData = withContext(Dispatchers.IO) {
        val cached = JahorinaWeatherData.fromCache()
        if (!force && !ResortRefreshPolicy.isWeatherStale() && cached.hasData) {
            return@withContext cached
        }

        val apiKey = BuildConfig.OPENWEATHER_API_KEY
        if (apiKey.isBlank()) {
            AppAnalytics.logDataFetchFailed("weather_openweather_missing_key")
            return@withContext cached
        }

        try {
            val weatherService = RetrofitClient.weatherApiService
            val currentResponse = weatherService
                .getWeatherByCoordinates(LATITUDE, LONGITUDE, "metric", apiKey)
                .execute()
            val forecastResponse = weatherService
                .getForecastByCoordinates(LATITUDE, LONGITUDE, "metric", apiKey)
                .execute()

            val weatherData = currentResponse.body()
            if (!currentResponse.isSuccessful || weatherData?.main == null) {
                val code = currentResponse.code().takeIf { it > 0 } ?: -1
                AppAnalytics.logDataFetchFailed("weather_openweather", code)
                AppAnalytics.recordFailure(
                    "OpenWeather current HTTP $code",
                    mapOf("source" to "weather_openweather", "resort" to "jahorina")
                )
                return@withContext cached
            }

            val forecastBody = forecastResponse.body()
            if (!forecastResponse.isSuccessful || forecastBody == null || forecastBody.list.isEmpty()) {
                val code = forecastResponse.code().takeIf { it > 0 } ?: -1
                AppAnalytics.logDataFetchFailed("weather_openweather_forecast", code)
            }

            val temperature = weatherData.main!!.temp.roundToInt().toString() + "°"
            val wind = (weatherData.wind?.speed ?: 0.0).roundToInt().toString() + " m/s"
            val snowCm = (weatherData.snow?.oneHour ?: weatherData.snow?.threeHour ?: 0.0).roundToInt()
            val snow = "$snowCm cm"
            val weatherImage = weatherData.weather.firstOrNull()?.let { weather ->
                "owm:${weather.id}:${weather.icon}"
            }.orEmpty()

            val forecastDays = if (forecastBody != null && forecastBody.list.isNotEmpty()) {
                buildForecastDays(forecastBody.list)
            } else {
                emptyList()
            }
            val forecastPipe = encodeForecastDays(forecastDays)
            val result = JahorinaWeatherData(
                temperature = temperature,
                wind = wind,
                snow = snow,
                weatherImage = weatherImage,
                forecast = forecastDays
            )
            applyWeatherToCache(result, forecastPipe)
            result
        } catch (e: Exception) {
            AppAnalytics.recordException(e, "OpenWeather fetch failed", mapOf("resort" to "jahorina"))
            AppAnalytics.logDataFetchFailed("weather_openweather")
            cached
        }
    }

    private fun parseLiftData(): List<LiftInfo> {
        val doc = Jsoup.connect(PEAKVISOR_URL).get()
        return PeakVisorLiftParser.parse(doc.html())
    }

    private fun buildForecastDays(
        forecastEntries: List<WeatherDataForecast>
    ): List<ForecastDay> {
        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.")
        val dayFormatter = DateTimeFormatter.ofPattern("EEE")

        val usable = forecastEntries.filter { it.main != null && it.weather.isNotEmpty() }
        if (usable.isEmpty()) return emptyList()

        val groupedByDate = usable.groupBy { data ->
            Instant.ofEpochSecond(data.dt)
                .atZone(ZoneId.of("UTC"))
                .format(dateFormatter)
        }

        val days = groupedByDate.map { (dateLabel, entries) ->
            val minTemp = entries.minOf { it.main!!.tempMin }.roundToInt().toString() + "°"
            val maxTemp = entries.maxOf { it.main!!.tempMax }.roundToInt().toString() + "°"
            val maxWindSpeed = entries.maxOf { it.wind?.speed ?: 0.0 }.roundToInt().toString() + "m/s"
            val representative = entries.first().weather.first()
            val instant = Instant.ofEpochSecond(entries.first().dt)
            val dayName = dayFormatter.format(instant.atZone(ZoneId.of("UTC")))

            ForecastDay(
                day = dayName,
                date = dateLabel,
                maxTemp = maxTemp,
                minTemp = minTemp,
                windSpeed = maxWindSpeed,
                image = "owm:${representative.id}:${representative.icon}"
            )
        }

        return if (days.size > 5) days.drop(1).take(5) else days
    }
}
