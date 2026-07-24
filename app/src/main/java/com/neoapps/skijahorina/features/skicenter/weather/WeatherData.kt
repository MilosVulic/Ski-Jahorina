package com.neoapps.skijahorina.features.skicenter.weather

import com.google.gson.annotations.SerializedName

/** OpenWeather `/data/2.5/weather` current conditions. */
data class WeatherData(
    val weather: List<Weather> = emptyList(),
    val main: Main? = null,
    val wind: WindWeather? = null,
    val rain: RainWeather? = null,
    val snow: SnowWeather? = null,
    val dt: Long = 0L,
    val name: String? = null,
)

data class Weather(
    val id: Int = 0,
    val main: String = "",
    val description: String = "",
    val icon: String = "",
)

data class Main(
    val temp: Double = 0.0,
    @SerializedName("feels_like") val feelsLike: Double = 0.0,
    @SerializedName("temp_min") val tempMin: Double = 0.0,
    @SerializedName("temp_max") val tempMax: Double = 0.0,
    val pressure: Int = 0,
    val humidity: Int = 0,
)

data class WindWeather(
    val speed: Double = 0.0,
    val deg: Int = 0,
    val gust: Double? = null,
)

data class RainWeather(
    @SerializedName("1h") val oneHour: Double? = null,
    @SerializedName("3h") val threeHour: Double? = null,
)

data class SnowWeather(
    @SerializedName("1h") val oneHour: Double? = null,
    @SerializedName("3h") val threeHour: Double? = null,
)
