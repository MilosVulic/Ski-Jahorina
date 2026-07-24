package com.neoapps.skijahorina.features.skicenter.weather

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neoapps.skijahorina.features.skicenter.JahorinaDataFetcher
import com.neoapps.skijahorina.features.skicenter.JahorinaWeatherData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val _weatherData = MutableLiveData<JahorinaWeatherData>()
    val weatherData: LiveData<JahorinaWeatherData> = _weatherData

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private var loadJob: Job? = null

    fun loadWeather(forceRefresh: Boolean = false) {
        if (loadJob?.isActive == true && !forceRefresh) return
        if (forceRefresh) {
            loadJob?.cancel()
        }

        loadJob = viewModelScope.launch {
            _isRefreshing.value = true
            val cached = JahorinaWeatherData.fromCache()
            if (cached.hasData) {
                _weatherData.value = cached
            }

            try {
                val fresh = JahorinaDataFetcher.refreshWeather(force = forceRefresh || !cached.hasData)
                _weatherData.value = when {
                    fresh.hasData -> fresh
                    cached.hasData -> cached
                    else -> fresh
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (cached.hasData) {
                    _weatherData.value = cached
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
