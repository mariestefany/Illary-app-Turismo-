package com.illary.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illary.app.data.local.SessionDataStore
import com.illary.app.data.local.UserSession
import com.illary.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    sessionDataStore: SessionDataStore,
) : ViewModel() {

    val session: StateFlow<UserSession> = sessionDataStore.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSession())

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            _errorMessage.value = null
            authRepository.login(email, password)
                .onSuccess { onSuccess() }
                .onFailure { _errorMessage.value = it.message ?: "Error al iniciar sesión." }
            _loading.value = false
        }
    }

    fun registro(nombre: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            _errorMessage.value = null
            authRepository.registro(nombre, email, password)
                .onSuccess { onSuccess() }
                .onFailure { _errorMessage.value = it.message ?: "Error al registrarse." }
            _loading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
