package com.eventia.app.data.repository

import com.eventia.app.data.local.SessionManager
import com.eventia.app.data.remote.EventiaApi
import com.eventia.app.data.remote.LoginRequest
import com.eventia.app.data.remote.RegisterRequest
import com.eventia.app.data.remote.toDomain
import com.eventia.app.domain.model.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: EventiaApi,
    private val sessionManager: SessionManager
) {
    val currentUserFlow: Flow<User?> = sessionManager.currentUserFlow
    val tokenFlow: Flow<String?> = sessionManager.tokenFlow

    suspend fun login(email: String, password: String): Resource<User> {
        val result = safeApiCall(
            apiCall = { api.login(LoginRequest(email.trim(), password)) },
            mapper = { dto ->
                val user = dto.user.toDomain()
                Pair(dto.token, user)
            }
        )
        return when (result) {
            is Resource.Success -> {
                sessionManager.saveSession(result.data.first, result.data.second)
                Resource.Success(result.data.second)
            }
            is Resource.Error -> result
        }
    }

    suspend fun register(name: String, email: String, password: String): Resource<User> {
        val result = safeApiCall(
            apiCall = { api.register(RegisterRequest(name.trim(), email.trim(), password)) },
            mapper = { dto ->
                val user = dto.user.toDomain()
                Pair(dto.token, user)
            }
        )
        return when (result) {
            is Resource.Success -> {
                sessionManager.saveSession(result.data.first, result.data.second)
                Resource.Success(result.data.second)
            }
            is Resource.Error -> result
        }
    }

    suspend fun verifySession(): Boolean {
        val token = sessionManager.getToken() ?: return false
        if (token.isBlank()) return false

        val response = runCatching { api.getMe() }.getOrNull()
        return when {
            response != null && response.isSuccessful && response.body() != null -> {
                sessionManager.saveSession(token, response.body()!!.toDomain())
                true
            }
            response?.code() == 401 -> {
                sessionManager.clearSession()
                false
            }
            else -> true // Si hay error de red/offline, conservamos la sesión local
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}