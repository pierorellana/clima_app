package com.viamatica.climaapp.modules.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viamatica.climaapp.shared.models.CityLocation
import com.viamatica.climaapp.shared.models.WeatherResponse
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val weather: WeatherResponse,
        val city: CityLocation
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(
    private val repository: WeatherRepository = WeatherRepository()
) : ViewModel() {

    var uiState by mutableStateOf<HomeUiState>(HomeUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    init {
        // Default location (Guayaquil)
        fetchWeather(CityLocation(0, "Guayaquil", -2.1962, -79.8862, "EC", null))
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun searchCity() {
        if (searchQuery.isBlank()) return

        viewModelScope.launch {
            uiState = HomeUiState.Loading
            try {
                val cities = repository.searchCity(searchQuery)
                if (cities.isNotEmpty()) {
                    fetchWeather(cities.first())
                } else {
                    uiState = HomeUiState.Error("Ciudad no encontrada")
                }
            } catch (e: Exception) {
                uiState = HomeUiState.Error(e.message ?: "Error al buscar ciudad")
            }
        }
    }

    private fun fetchWeather(city: CityLocation) {
        viewModelScope.launch {
            uiState = HomeUiState.Loading
            try {
                val weather = repository.getWeather(city.latitude, city.longitude)
                uiState = HomeUiState.Success(weather, city)
            } catch (e: Exception) {
                uiState = HomeUiState.Error(e.message ?: "Error al cargar el clima")
            }
        }
    }
}
