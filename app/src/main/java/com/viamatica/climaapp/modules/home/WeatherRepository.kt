package com.viamatica.climaapp.modules.home

import com.viamatica.climaapp.env.config.Environment
import com.viamatica.climaapp.shared.helpers.RetrofitProvider
import com.viamatica.climaapp.shared.models.CityLocation
import com.viamatica.climaapp.shared.models.WeatherResponse
import com.viamatica.climaapp.shared.services.WeatherApiService

class WeatherRepository {

    private val apiService: WeatherApiService by lazy {
        RetrofitProvider.create(Environment.config.serviceUrl) { null }
            .create(WeatherApiService::class.java)
    }

    suspend fun getWeather(lat: Double, lon: Double): WeatherResponse {
        return apiService.getWeather(url = Environment.config.weatherUrl, latitude = lat, longitude = lon)
    }

    suspend fun searchCity(name: String): List<CityLocation> {
        val response = apiService.searchCity(url = Environment.config.geocodingUrl, name = name)
        return response.results ?: emptyList()
    }
}
