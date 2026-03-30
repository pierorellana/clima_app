package com.viamatica.climaapp.env.config

object ProdConfig : BaseConfig() {
    override val appName: String = "ClimaApp"
    override val serviceUrl: String = "https://api.open-meteo.com/v1/"
    override val weatherUrl: String = "https://api.open-meteo.com/v1/forecast"
    override val geocodingUrl: String = "https://geocoding-api.open-meteo.com/v1/search"
}