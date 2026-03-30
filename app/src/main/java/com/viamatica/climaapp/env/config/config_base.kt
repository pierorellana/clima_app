package com.viamatica.climaapp.env.config

abstract class BaseConfig {
    abstract val appName: String
    abstract val serviceUrl: String
    abstract val weatherUrl: String
    abstract val geocodingUrl: String
}
