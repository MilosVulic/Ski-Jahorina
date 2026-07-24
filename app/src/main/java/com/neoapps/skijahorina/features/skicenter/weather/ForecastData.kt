package com.neoapps.skijahorina.features.skicenter.weather

import com.google.gson.annotations.SerializedName

/** OpenWeather `/data/2.5/forecast` response. */
data class ForecastData(
    val cod: String? = null,
    val message: Double? = null,
    val cnt: Int = 0,
    val list: List<WeatherDataForecast> = emptyList(),
    val city: City? = null,
)

data class WeatherDataForecast(
    val dt: Long = 0L,
    val main: MainWeather? = null,
    val weather: List<WeatherDescription> = emptyList(),
    val clouds: Clouds? = null,
    val wind: Wind? = null,
    val visibility: Int = 0,
    val pop: Double = 0.0,
    val rain: Rain? = null,
    val snow: Snow? = null,
    val sys: Sys? = null,
    @SerializedName("dt_txt") val dtTxt: String? = null,
)

data class MainWeather(
    val temp: Double = 0.0,
    @SerializedName("feels_like") val feelsLike: Double = 0.0,
    @SerializedName("temp_min") val tempMin: Double = 0.0,
    @SerializedName("temp_max") val tempMax: Double = 0.0,
    val pressure: Int = 0,
    @SerializedName("sea_level") val seaLevel: Int = 0,
    @SerializedName("grnd_level") val grndLevel: Int = 0,
    val humidity: Int = 0,
    @SerializedName("temp_kf") val tempKf: Double = 0.0,
)

data class WeatherDescription(
    val id: Int = 0,
    val main: String = "",
    val description: String = "",
    val icon: String = "",
)

data class Clouds(
    val all: Int = 0,
)

data class Wind(
    val speed: Double = 0.0,
    val deg: Int = 0,
    val gust: Double? = null,
)

data class Rain(
    @SerializedName("3h") val threeHour: Double? = null,
)

data class Snow(
    @SerializedName("3h") val threeHour: Double? = null,
)

data class Sys(
    val pod: String? = null,
)

data class City(
    val id: Int = 0,
    val name: String? = null,
    val coord: Coordinates? = null,
    val country: String? = null,
    val population: Int = 0,
    val timezone: Int = 0,
    val sunrise: Long = 0L,
    val sunset: Long = 0L,
)

data class Coordinates(
    val lat: Double = 0.0,
    val lon: Double = 0.0,
)
