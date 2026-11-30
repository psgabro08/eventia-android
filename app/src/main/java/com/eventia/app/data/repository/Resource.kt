package com.eventia.app.data.repository

import com.eventia.app.data.remote.ApiErrorDto
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

sealed class Resource<out T> {
    data class Success<T>(val data: T, val isFromCache: Boolean = false) : Resource<T>()
    data class Error(val message: String, val fieldErrors: Map<String, String> = emptyMap()) : Resource<Nothing>()
}

suspend fun <T, R> safeApiCall(
    apiCall: suspend () -> Response<T>,
    mapper: (T) -> R
): Resource<R> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Resource.Success(mapper(body))
            } else {
                Resource.Error("Respuesta vacía del servidor.")
            }
        } else {
            val errorJson = response.errorBody()?.string()
            val parsedError = runCatching {
                Gson().fromJson(errorJson, ApiErrorDto::class.java)
            }.getOrNull()

            val validationDetails = parsedError?.errors
                ?.values
                ?.flatten()
                ?.joinToString("\n")

            val message = when {
                !validationDetails.isNullOrBlank() -> validationDetails
                !parsedError?.message.isNullOrBlank() -> parsedError!!.message!!
                response.code() == 401 -> "Sesión expirada o credenciales incorrectas."
                response.code() == 404 -> "El recurso solicitado no existe."
                response.code() == 409 -> "Ya estás inscrito o no quedan cupos disponibles."
                response.code() == 422 -> "Datos inválidos. Revisa el correo y usa una contraseña más segura."
                else -> "Error del servidor (${response.code()})."
            }
            Resource.Error(message, parsedError?.fields ?: emptyMap())
        }
    } catch (e: IOException) {
        Resource.Error("Sin conexión a internet. Verifica tu red.")
    } catch (e: Exception) {
        Resource.Error("Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}")
    }
}