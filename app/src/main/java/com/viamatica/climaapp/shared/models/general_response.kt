package com.viamatica.climaapp.shared.models

data class GeneralResponse<T>(
    val data: T? = null,
    val message: String = "",
    val error: Boolean = false
)