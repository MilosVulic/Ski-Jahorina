package com.neoapps.skijahorina.common.features

import com.google.gson.annotations.SerializedName

data class FeatureFlagsResponse(
    @SerializedName("appId") val appId: String,
    @SerializedName("fetchedAt") val fetchedAt: String? = null,
    @SerializedName("resorts") val resorts: List<FeatureFlagResortDto> = emptyList()
)

data class FeatureFlagResortDto(
    @SerializedName("resortId") val resortId: String,
    @SerializedName("features") val features: List<FeatureFlagDto> = emptyList()
)

data class FeatureFlagDto(
    @SerializedName("featureId") val featureId: String,
    @SerializedName("enabled") val enabled: Boolean = true
)
