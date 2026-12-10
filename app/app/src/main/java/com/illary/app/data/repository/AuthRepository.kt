package com.illary.app.data.repository

import com.illary.app.data.local.SessionDataStore
import com.illary.app.data.remote.api.IllariApi
import com.illary.app.data.remote.dto.LoginRequestDto
import com.illary.app.data.remote.dto.RegistroRequestDto
import com.illary.app.domain.model.Usuario
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: IllariApi,
    private val sessionDataStore: SessionDataStore,
) {
    suspend fun login(email: String, password: String): Result<Usuario> = runCatching {
        val response = api.login(LoginRequestDto(email = email.trim(), password = password))
        val user = response.usuario.toDomain()
        sessionDataStore.saveSession(response.accessToken, user.id, user.nombre, user.rol)
        user
    }

    suspend fun registro(nombre: String, email: String, password: String): Result<Usuario> = runCatching {
        val response = api.registro(
            RegistroRequestDto(nombre = nombre.trim(), email = email.trim(), password = password)
        )
        val user = response.usuario.toDomain()
        sessionDataStore.saveSession(response.accessToken, user.id, user.nombre, user.rol)
        user
    }

    suspend fun logout() {
        sessionDataStore.clearSession()
    }
}
