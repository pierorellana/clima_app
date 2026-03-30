package com.viamatica.climaapp.shared.services

import com.viamatica.climaapp.shared.models.GeocodingResponse
import com.viamatica.climaapp.shared.models.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface WeatherApiService {

    @GET
    suspend fun getWeather(
        @Url url: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,precipitation",
        @Query("hourly") hourly: String = "temperature_2m,weather_code",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse

    @GET
    suspend fun searchCity(
        @Url url: String,
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "es"
    ): GeocodingResponse
}
