package com.illary.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.illary.app.domain.model.Capitulo
import com.illary.app.domain.model.Itinerario
import com.illary.app.domain.model.Lugar
import com.illary.app.domain.model.Usuario

data class LoginRequestDto(
    val email: String,
    val password: String,
)

data class RegistroRequestDto(
    val nombre: String,
    val email: String,
    val password: String,
)

data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String,
) {
    fun toDomain() = Usuario(id = id, nombre = nombre, email = email, rol = rol)
}

data class AuthResponseDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    val usuario: UsuarioDto,
)

data class LugarDto(
    val id: Int,
    val tipo: String,
    val nombre: String,
    val descripcion: String,
    @SerializedName("categoria_id") val categoriaId: Int,
    val lat: Double,
    val lng: Double,
    val direccion: String,
    val horario: String,
    val contacto: String,
    @SerializedName("imagen_url") val imagenUrl: String,
    val estado: String,
    @SerializedName("es_muestra") val esMuestra: Boolean,
    @SerializedName("promedio_puntaje") val promedioPuntaje: Double,
) {
    fun toDomain() = Lugar(
        id = id,
        tipo = tipo,
        nombre = nombre,
        descripcion = descripcion,
        categoriaId = categoriaId,
        lat = lat,
        lng = lng,
        direccion = direccion,
        horario = horario,
        contacto = contacto,
        imagenUrl = imagenUrl,
        estado = estado,
        esMuestra = esMuestra,
        promedioPuntaje = promedioPuntaje,
    )
}

data class CapituloDto(
    val id: Int,
    @SerializedName("lugar_id") val lugarId: Int,
    val orden: Int,
    val titulo: String,
    val texto: String,
    @SerializedName("imagen_url") val imagenUrl: String,
    @SerializedName("consejo_guia") val consejoGuia: String,
) {
    fun toDomain() = Capitulo(
        id = id,
        lugarId = lugarId,
        orden = orden,
        titulo = titulo,
        texto = texto,
        imagenUrl = imagenUrl,
        consejoGuia = consejoGuia,
    )
}

data class ItinerarioDto(
    val id: Int,
    @SerializedName("usuario_id") val usuarioId: Int,
    val nombre: String,
    val fecha: String,
) {
    fun toDomain() = Itinerario(id = id, usuarioId = usuarioId, nombre = nombre, fecha = fecha)
}
