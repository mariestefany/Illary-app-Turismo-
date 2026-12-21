package com.illary.app.prototipo.model

enum class Rol { TURISTA, RESPONSABLE, ADMIN }

data class Usuario(
    val nombre: String,
    val email: String,
    val rol: Rol,
)

/**
 * Un lugar del mapa: atractivo, restaurante u hotel.
 * x e y van de 0 a 1 y ubican el punto en el mapa de ejemplo (Canvas).
 * estado: "publicado" o "pendiente" (esperando aprobación del administrador).
 */
data class Lugar(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val emoji: String,
    val descripcion: String,
    val estado: String = "publicado",
    val duenoId: Int = 0,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
)

/** estado: "publicado" u "oculto". */
data class Resena(
    val id: Int,
    val lugarId: Int,
    val autor: String,
    val puntaje: Int,
    val comentario: String,
    val estado: String = "publicado",
)

/** estado: "pendiente", "confirmada" o "rechazada". */
data class Reserva(
    val id: Int,
    val lugarId: Int,
    val fecha: String,
    val personas: Int,
    val nota: String,
    val estado: String = "pendiente",
)

data class Ruta(
    val id: Int,
    val nombre: String,
    val emoji: String,
    val duracion: String,
    val descripcion: String,
    val lugarIds: List<Int>,
)

data class Capitulo(
    val titulo: String,
    val texto: String,
    val consejo: String,
)
