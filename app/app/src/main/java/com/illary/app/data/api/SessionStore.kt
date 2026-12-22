package com.illary.app.data.api

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.illariDataStore: DataStore<Preferences> by preferencesDataStore(name = "illari_session")

data class SesionGuardada(
    val token: String,
    val id: Int,
    val usuario: Usuario,
)

@Singleton
class SessionStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val keyToken = stringPreferencesKey("access_token")
    private val keyId = intPreferencesKey("user_id")
    private val keyNombre = stringPreferencesKey("user_nombre")
    private val keyEmail = stringPreferencesKey("user_email")
    private val keyRol = stringPreferencesKey("user_rol")

    @Volatile
    private var tokenEnMemoria: String? = null

    private val _sesionExpirada = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sesionExpirada: SharedFlow<Unit> = _sesionExpirada.asSharedFlow()

    fun tokenActual(): String? {
        tokenEnMemoria?.let { return it }
        val token = runBlocking { context.illariDataStore.data.first()[keyToken] }
        tokenEnMemoria = token
        return token
    }

    suspend fun leerSesion(): SesionGuardada? {
        val prefs = context.illariDataStore.data.first()
        val token = prefs[keyToken] ?: return null
        val id = prefs[keyId] ?: return null
        val email = prefs[keyEmail] ?: return null
        val nombre = prefs[keyNombre] ?: email.substringBefore("@")
        val rol = mapearRolDesdeBackend(prefs[keyRol])
        tokenEnMemoria = token
        return SesionGuardada(token, id, Usuario(nombre, email, rol))
    }

    suspend fun guardar(token: String, dto: UsuarioDto) {
        tokenEnMemoria = token
        context.illariDataStore.edit { prefs ->
            prefs[keyToken] = token
            prefs[keyId] = dto.id
            prefs[keyNombre] = dto.nombre
            prefs[keyEmail] = dto.email
            prefs[keyRol] = dto.rol
        }
    }

    suspend fun actualizarUsuario(dto: UsuarioDto) {
        context.illariDataStore.edit { prefs ->
            prefs[keyId] = dto.id
            prefs[keyNombre] = dto.nombre
            prefs[keyEmail] = dto.email
            prefs[keyRol] = dto.rol
        }
    }

    suspend fun limpiar() {
        tokenEnMemoria = null
        context.illariDataStore.edit { it.clear() }
    }

    fun notificarNoAutorizado() {
        if (tokenEnMemoria != null) {
            tokenEnMemoria = null
            runBlocking { context.illariDataStore.edit { it.clear() } }
            _sesionExpirada.tryEmit(Unit)
        }
    }
}

fun mapearRolDesdeBackend(rol: String?): Rol = when (rol?.lowercase()) {
    "admin" -> Rol.ADMIN
    "negocio", "responsable" -> Rol.RESPONSABLE
    else -> Rol.TURISTA
}

fun mapearRolABackend(rol: Rol): String = when (rol) {
    Rol.ADMIN -> "admin"
    Rol.RESPONSABLE -> "negocio"
    Rol.TURISTA -> "usuario"
}
