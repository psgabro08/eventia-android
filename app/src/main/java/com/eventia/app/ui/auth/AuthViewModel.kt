package com.eventia.app.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventia.app.data.repository.AuthRepository
import com.eventia.app.data.repository.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isAuthenticated: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun checkSession(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val isValid = authRepository.verifySession()
            onResult(isValid)
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Completa todos los campos.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap())
            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> {
                    uiState = uiState.copy(isLoading = false, isAuthenticated = true)
                }
                is Resource.Error -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldErrors
                    )
                }
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            uiState = uiState.copy(
                errorMessage = "Ingresa tu nombre, un correo válido y una contraseña de al menos 6 caracteres."
            )
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap())
            when (val result = authRepository.register(name, email, password)) {
                is Resource.Success -> {
                    uiState = uiState.copy(isLoading = false, isAuthenticated = true)
                }
                is Resource.Error -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldErrors
                    )
                }
            }
        }
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null, fieldErrors = emptyMap())
    }
}
