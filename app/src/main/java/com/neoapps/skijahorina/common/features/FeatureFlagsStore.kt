package com.neoapps.skijahorina.common.features

import com.google.gson.Gson
import com.neoapps.skijahorina.common.PreferenceProvider
import java.time.LocalDate
import java.time.ZoneId

object FeatureFlagsStore {

    private val gson = Gson()
    private val zoneId: ZoneId = ZoneId.of("Europe/Belgrade")

    fun save(config: FeatureFlagsResponse) {
        PreferenceProvider.featureFlagsJson = gson.toJson(config)
        PreferenceProvider.featureFlagsFetchedAtDate = LocalDate.now(zoneId).toString()
    }

    /** Default ON when missing — matches backend seed and offline-first UX. */
    fun isEnabled(resortId: String, featureId: String): Boolean {
        val resort = cached()?.resorts?.firstOrNull { it.resortId == resortId } ?: return true
        val feature = resort.features.firstOrNull { it.featureId == featureId } ?: return true
        return feature.enabled
    }

    /**
     * Stale when never fetched, or when today is on/after fetchDate + 7 calendar days
     * (Europe/Belgrade). Entering the app after 2 days does not refresh.
     */
    fun isCacheStale(): Boolean {
        val dateStr = PreferenceProvider.featureFlagsFetchedAtDate
        if (dateStr.isBlank() || PreferenceProvider.featureFlagsJson.isBlank()) return true
        return try {
            val fetched = LocalDate.parse(dateStr)
            val today = LocalDate.now(zoneId)
            !today.isBefore(fetched.plusDays(7))
        } catch (_: Exception) {
            true
        }
    }

    private fun cached(): FeatureFlagsResponse? {
        val json = PreferenceProvider.featureFlagsJson
        if (json.isBlank()) return null
        return try {
            gson.fromJson(json, FeatureFlagsResponse::class.java)
        } catch (_: Exception) {
            null
        }
    }
}
