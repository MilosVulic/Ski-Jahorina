package com.neoapps.skijahorina.features.skicenter

import android.util.Log
import com.neoapps.skijahorina.BuildConfig
import com.neoapps.skijahorina.common.AppAnalytics
import com.neoapps.skijahorina.features.skicenter.data.ResortRefreshPolicy
import com.neoapps.skijahorina.features.skicenter.data.api.ResortBackendConfig
import com.neoapps.skijahorina.features.skicenter.data.api.ResortBackendFetcher
import com.neoapps.skijahorina.features.skicenter.data.legacy.LegacyJahorinaDataFetcher
import com.neoapps.skijahorina.features.skicenter.lifts.LiftInfo
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Fetches Jahorina resort data via Railway when configured,
 * with automatic fallback to on-device scraping / OpenWeather.
 */
object JahorinaDataFetcher {

    private const val TAG = "JahorinaApi"
    private const val FETCH_TIMEOUT_MS = 25_000L

    suspend fun refreshAll() {
        runCatching {
            if (ResortBackendConfig.isConfigured) {
                if (ResortBackendFetcher.refreshAll()) {
                    return
                }
                logDebug("Falling back to on-device refresh for all resort data")
                AppAnalytics.logDataFetchFailed("resort_api_fallback")
            }
            LegacyJahorinaDataFetcher.refreshAll()
        }.onFailure { e ->
            AppAnalytics.recordException(e, "refreshAll failed")
        }
    }

    suspend fun refreshLifts(force: Boolean = false): List<LiftInfo> {
        return runCatching {
            if (ResortBackendConfig.isConfigured) {
                val fromApi = withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                    ResortBackendFetcher.refreshLifts(force = force)
                }
                if (fromApi != null && fromApi.isNotEmpty()) {
                    return@runCatching fromApi
                }
                logDebug("Falling back to on-device lift scrape")
                AppAnalytics.logDataFetchFailed("lifts_api_fallback")
            }
            LegacyJahorinaDataFetcher.refreshLifts(force = force)
        }.getOrElse { e ->
            AppAnalytics.recordException(e, "refreshLifts failed")
            emptyList()
        }
    }

    suspend fun refreshWeather(force: Boolean = false): JahorinaWeatherData {
        val cached = JahorinaWeatherData.fromCache()
        if (!force && !ResortRefreshPolicy.isWeatherStale() && cached.hasData) {
            return cached
        }

        if (ResortBackendConfig.isConfigured) {
            val fromApi = runCatching {
                withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                    ResortBackendFetcher.refreshWeather(force = force)
                }
            }.onFailure { e ->
                AppAnalytics.recordException(e, "refreshWeather api failed")
            }.getOrNull()

            if (fromApi != null && fromApi.hasData) {
                logDebug("Weather from Railway API")
                return fromApi
            }
            logDebug("Railway weather unavailable; trying OpenWeather")
            AppAnalytics.logDataFetchFailed("weather_api_fallback")
        }

        val fromLegacy = runCatching {
            withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                LegacyJahorinaDataFetcher.refreshWeather(force = force)
            }
        }.onFailure { e ->
            AppAnalytics.recordException(e, "refreshWeather openweather failed")
        }.getOrNull()

        if (fromLegacy != null && fromLegacy.hasData) {
            logDebug("Weather from OpenWeather fallback")
            return fromLegacy
        }

        logDebug("Weather fetch produced no data; returning cache")
        AppAnalytics.logDataFetchFailed("weather_all_sources_empty")
        AppAnalytics.recordFailure(
            "Weather empty after all sources",
            mapOf(
                "resort_api_configured" to ResortBackendConfig.isConfigured.toString(),
                "openweather_key_set" to ResortBackendConfig.hasOpenWeatherKey.toString(),
            )
        )
        return cached
    }

    private fun logDebug(message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, message)
        }
    }
}
