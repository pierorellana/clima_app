package com.viamatica.climaapp.shared.models

import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response

suspend fun <T> safeApiCall(
    apiCall: suspend () -> Response<GeneralResponse<T>>
): GeneralResponse<T> {
    return try {
        val response = apiCall()

        if (response.isSuccessful) {
            response.body() ?: GeneralResponse(
                data = null,
                message = "Respuesta vacía del servidor.",
                error = true
            )
        } else {
            val errorBody = response.errorBody()?.string()
            GeneralResponse(
                data = null,
                message = extractMessageFromErrorBody(errorBody),
                error = true
            )
        }
    } catch (e: ApiException) {
        GeneralResponse(
            data = null,
            message = e.message ?: "Ocurrió un problema inesperado.",
            error = true
        )
    } catch (e: Exception) {
        GeneralResponse(
            data = null,
            message = "Ocurrió un problema inesperado. Por favor, intente nuevamente más tarde.",
            error = true
        )
    }
}

private fun extractMessageFromErrorBody(responseBody: String?): String {
    val defaultMessage =
        "Hubo un problema al procesar la información. Intente nuevamente más tarde."

    if (responseBody.isNullOrBlank()) return defaultMessage

    return try {
        val json = JSONObject(responseBody)
        val message = json.opt("message")

        when (message) {
            is JSONArray -> {
                if (message.length() > 0) {
                    message.optString(0, defaultMessage)
                } else {
                    defaultMessage
                }
            }
            is String -> {
                if (message.isNotBlank()) message else defaultMessage
            }
            else -> defaultMessage
        }
    } catch (_: Exception) {
        defaultMessage
    }
}