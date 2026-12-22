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
    val lat: Double = -15.8402, // Plaza de Armas de Puno
    val lon: Double = -70.0281,
    val categoriaId: Int = 1,
    val direccion: String = "",
    val horario: String = "",
    val contacto: String = "",
    val imagenUrl: String = "",
    val promedioPuntaje: Double = 0.0,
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

data class Parada(
    val itinerarioId: Int,
    val lugarId: Int,
    val orden: Int,
    val horaSugerida: String = "09:00",
    val lugarNombre: String = "",
    val lugarTipo: String = "",
)

data class Itinerario(
    val id: Int,
    val nombre: String,
    val fecha: String,
    val paradas: List<Parada> = emptyList(),
)
