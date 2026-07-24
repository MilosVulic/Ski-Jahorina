package com.neoapps.skijahorina.common.features

import android.util.Log
import com.neoapps.skijahorina.BuildConfig
import com.neoapps.skijahorina.features.skicenter.data.api.ResortApiService
import com.neoapps.skijahorina.features.skicenter.data.api.ResortBackendConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object FeatureFlagsFetcher {

    private const val TAG = "FeatureFlags"

    private val api: ResortApiService by lazy {
        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            clientBuilder.addInterceptor(
                HttpLoggingInterceptor { message -> Log.d(TAG, message) }
                    .setLevel(HttpLoggingInterceptor.Level.BASIC)
            )
        }

        if (ResortBackendConfig.apiKey.isNotEmpty()) {
            clientBuilder.addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(ResortBackendConfig.API_KEY_HEADER, ResortBackendConfig.apiKey)
                    .build()
                chain.proceed(request)
            }
        }

        Retrofit.Builder()
            .baseUrl(ResortBackendConfig.baseUrl)
            .client(clientBuilder.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ResortApiService::class.java)
    }

    suspend fun refreshIfNeeded(force: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        if (!ResortBackendConfig.isConfigured) return@withContext false
        if (!force && !FeatureFlagsStore.isCacheStale()) return@withContext true

        try {
            val response = api.getFeatureFlags(FeatureAppIds.SKI_JAHORINA)
            if (!response.isSuccessful) {
                logDebug("Feature flags HTTP ${response.code()}")
                return@withContext false
            }
            val body = response.body() ?: return@withContext false
            if (body.resorts.isEmpty()) return@withContext false
            FeatureFlagsStore.save(body)
            logDebug("Feature flags cached (${body.resorts.size} resorts)")
            true
        } catch (e: Exception) {
            logDebug("Feature flags error: ${e.message}")
            false
        }
    }

    private fun logDebug(message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, message)
        }
    }
}
