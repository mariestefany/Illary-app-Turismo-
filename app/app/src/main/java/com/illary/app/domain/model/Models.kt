package com.illary.app.domain.model

data class Usuario(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String,
)

data class Lugar(
    val id: Int,
    val tipo: String,
    val nombre: String,
    val descripcion: String,
    val categoriaId: Int,
    val lat: Double,
    val lng: Double,
    val direccion: String,
    val horario: String,
    val contacto: String,
    val imagenUrl: String,
    val estado: String,
    val esMuestra: Boolean,
    val promedioPuntaje: Double,
)

data class Capitulo(
    val id: Int,
    val lugarId: Int,
    val orden: Int,
    val titulo: String,
    val texto: String,
    val imagenUrl: String,
    val consejoGuia: String,
)

data class Itinerario(
    val id: Int,
    val usuarioId: Int,
    val nombre: String,
    val fecha: String,
)
