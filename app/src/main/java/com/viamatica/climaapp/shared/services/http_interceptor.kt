package com.viamatica.climaapp.shared.services

import com.viamatica.climaapp.shared.models.ApiException
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class ApiInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = tokenProvider().orEmpty()

        val requestBuilder = originalRequest.newBuilder()

        val isMultipart = originalRequest.body?.contentType()?.type == "multipart"

        if (!isMultipart) {
            requestBuilder.header("Content-Type", "application/json")
        }

        if (token.isNotBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val request = requestBuilder.build()

        return try {
            val response = chain.proceed(request)
            val responseBody = response.peekBody(Long.MAX_VALUE).string()

            when (response.code) {
                200, 201 -> response

                400, 401, 404 -> {
                    throw ApiException(
                        extractMessage(responseBody)
                    )
                }

                else -> {
                    if (!response.isSuccessful) {
                        throw ApiException(
                            extractMessage(responseBody)
                        )
                    }
                    response
                }
            }
        } catch (e: SSLHandshakeException) {
            throw ApiException(
                "No se pudo establecer una conexión segura con el servidor. Verifique su conexión o contacte al soporte técnico."
            )
        } catch (e: SocketTimeoutException) {
            throw ApiException(
                "La conexión tardó demasiado y se agotó el tiempo. Por favor, intente nuevamente más tarde."
            )
        } catch (e: UnknownHostException) {
            throw ApiException(
                "Verifique su conexión a internet y vuelva a intentar."
            )
        } catch (e: ConnectException) {
            throw ApiException(
                "Verifique su conexión a internet y vuelva a intentar."
            )
        } catch (e: SocketException) {
            throw ApiException(
                "Verifique su conexión a internet y vuelva a intentar."
            )
        } catch (e: Exception) {
            if (e is ApiException) throw e

            throw ApiException(
                "Ocurrió un problema inesperado. Por favor, intente nuevamente más tarde."
            )
        }
    }

    private fun extractMessage(responseBody: String?): String {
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
}