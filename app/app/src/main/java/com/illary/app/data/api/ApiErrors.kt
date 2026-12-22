package com.illary.app.data.api

import com.google.gson.JsonParser
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException

object ApiErrors {
    fun mensajeDeError(error: Throwable): String = when (error) {
        is HttpException -> mensajeHttp(error)
        is UnknownHostException -> "No se pudo conectar al servidor. Revisa tu conexión a internet."
        is ConnectException -> "No se pudo conectar con el servidor de Illari. Verifica que esté activo."
        is SocketTimeoutException -> "El servidor tardó demasiado en responder. Intenta de nuevo."
        is IOException -> "Error de red. Revisa tu conexión e intenta nuevamente."
        else -> error.localizedMessage?.takeIf { it.isNotBlank() }
            ?: "Ocurrió un error inesperado. Intenta de nuevo."
    }

    private fun mensajeHttp(error: HttpException): String {
        val cuerpo = runCatching { error.response()?.errorBody()?.string() }.getOrNull()
        val detalle = extraerDetalle(cuerpo)

        return when (error.code()) {
            400 -> detalle ?: "Los datos enviados no son válidos."
            401 -> detalle ?: "Tu sesión expiró o las credenciales son incorrectas."
            403 -> detalle ?: "No tienes permiso para realizar esta acción."
            404 -> detalle ?: "No se encontró el recurso solicitado."
            409 -> detalle ?: "La operación entra en conflicto con un registro existente."
            422 -> detalle ?: "Revisa los campos ingresados: hay datos inválidos."
            in 500..599 -> "Error interno del servidor. Intenta más tarde."
            else -> detalle ?: "No se pudo completar la solicitud (código ${error.code()})."
        }
    }

    private fun extraerDetalle(cuerpo: String?): String? {
        if (cuerpo.isNullOrBlank()) return null
        return runCatching {
            val json = JsonParser.parseString(cuerpo).asJsonObject
            val detail = json.get("detail") ?: return@runCatching null
            when {
                detail.isJsonPrimitive -> detail.asString
                detail.isJsonArray && detail.asJsonArray.size() > 0 -> {
                    val primero = detail.asJsonArray.get(0).asJsonObject
                    val msg = primero.get("msg")?.asString
                    traducirPydantic(msg)
                }
                else -> null
            }
        }.getOrNull()
    }

    private fun traducirPydantic(msg: String?): String? {
        if (msg.isNullOrBlank()) return null
        val bajo = msg.lowercase()
        return when {
            "email" in bajo -> "Escribe un correo electrónico válido."
            "at least 6" in bajo -> "La contraseña debe tener al menos 6 caracteres."
            "at least 2" in bajo -> "El nombre debe tener al menos 2 caracteres."
            "at least 3" in bajo -> "Escribe al menos 3 caracteres."
            else -> msg
        }
    }
}
