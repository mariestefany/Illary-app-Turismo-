package com.illary.app.data

import com.illary.app.data.api.ApiErrors
import com.illary.app.data.api.IllariApi
import com.illary.app.data.api.LoginRequestDto
import com.illary.app.data.api.RegistroRequestDto
import com.illary.app.data.api.SessionStore
import com.illary.app.data.api.mapearRolABackend
import com.illary.app.data.api.mapearRolDesdeBackend
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.model.Usuario
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.SharedFlow
import retrofit2.HttpException

@Singleton
class AuthRepository @Inject constructor(
    private val api: IllariApi,
    private val sessionStore: SessionStore,
) {
    val sesionExpirada: SharedFlow<Unit> = sessionStore.sesionExpirada

    @Volatile
    var usuarioIdActual: Int? = null
        private set

    suspend fun registrar(nombre: String, correo: String, clave: String, rol: Rol): Usuario {
        val response = api.registro(
            RegistroRequestDto(
                nombre = nombre.trim(),
                email = correo.trim().lowercase(),
                password = clave,
                rol = mapearRolABackend(rol),
            )
        )
        sessionStore.guardar(response.accessToken, response.usuario)
        usuarioIdActual = response.usuario.id
        return Usuario(
            nombre = response.usuario.nombre,
            email = response.usuario.email,
            rol = mapearRolDesdeBackend(response.usuario.rol),
        )
    }

    suspend fun entrar(correo: String, clave: String): Usuario {
        val response = api.login(
            LoginRequestDto(
                email = correo.trim().lowercase(),
                password = clave,
            )
        )
        sessionStore.guardar(response.accessToken, response.usuario)
        usuarioIdActual = response.usuario.id
        return Usuario(
            nombre = response.usuario.nombre,
            email = response.usuario.email,
            rol = mapearRolDesdeBackend(response.usuario.rol),
        )
    }

    suspend fun usuarioActual(): Usuario? {
        val guardada = sessionStore.leerSesion() ?: return null
        usuarioIdActual = guardada.id
        return try {
            val dto = api.me()
            sessionStore.actualizarUsuario(dto)
            usuarioIdActual = dto.id
            Usuario(dto.nombre, dto.email, mapearRolDesdeBackend(dto.rol))
        } catch (e: HttpException) {
            if (e.code() == 401) {
                sessionStore.limpiar()
                usuarioIdActual = null
                null
            } else {
                guardada.usuario
            }
        } catch (_: Exception) {
            // Sin conexión temporal: conserva sesión local hasta la siguiente petición
            guardada.usuario
        }
    }

    suspend fun salir() {
        usuarioIdActual = null
        sessionStore.limpiar()
    }

    fun mensajeDeError(error: Throwable): String = ApiErrors.mensajeDeError(error)
}
