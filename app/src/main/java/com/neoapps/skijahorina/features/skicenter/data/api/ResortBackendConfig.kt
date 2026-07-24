package com.neoapps.skijahorina.features.skicenter.data.api

import com.neoapps.skijahorina.BuildConfig

object ResortBackendConfig {

    const val RESORT_SLUG = "jahorina"
    const val API_KEY_HEADER = "X-Api-Key"

    val isEnabled: Boolean
        get() = BuildConfig.RESORT_API_ENABLED && BuildConfig.RESORT_API_BASE_URL.isNotBlank()

    val hasApiKey: Boolean
        get() = apiKey.isNotEmpty()

    /** True only when URL + key are present; empty key must not hit Railway (401). */
    val isConfigured: Boolean
        get() = isEnabled && hasApiKey

    val baseUrl: String
        get() {
            val url = BuildConfig.RESORT_API_BASE_URL.trim()
            return if (url.endsWith("/")) url else "$url/"
        }

    val apiKey: String
        get() = BuildConfig.RESORT_API_KEY.trim()

    /** OpenWeather fallback is usable when its key was baked into the build. */
    val hasOpenWeatherKey: Boolean
        get() = BuildConfig.OPENWEATHER_API_KEY.trim().isNotEmpty()
}
