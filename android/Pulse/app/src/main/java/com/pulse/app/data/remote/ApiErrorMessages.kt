package com.pulse.app.data.remote

import retrofit2.HttpException
import java.io.IOException
import org.json.JSONObject

object ApiErrorMessages {
    fun from(error: Throwable, fallback: String): String {
        if (error is IOException) {
            return "Connection problem. Check your internet connection and try again."
        }
        if (error is HttpException) {
            val serverMessage = try {
                val body = error.response()?.errorBody()?.string().orEmpty()
                val json = JSONObject(body)
                json.optString("error").ifBlank { json.optString("message") }
            } catch (_: Exception) { "" }
            val message = serverMessage.lowercase()
            return when {
                message.contains("insufficient") || message.contains("balance") ->
                    "Your wallet balance is too low. Add credits to continue."
                message.contains("active") && (message.contains("call") || error.code() == 409) ->
                    "A call is already in progress. End it before starting another."
                message.contains("listener") ->
                    "This listener is unavailable right now. Please try again."
                error.code() == 400 ->
                    "Some information is invalid. Please check and try again."
                error.code() == 401 ->
                    "Your session has expired. Please sign in again."
                error.code() == 409 ->
                    "This request conflicts with an existing call. Please try again."
                error.code() >= 500 ->
                    "Pulse is temporarily unavailable. Please try again shortly."
                else -> fallback
            }
        }
        return fallback
    }
}
