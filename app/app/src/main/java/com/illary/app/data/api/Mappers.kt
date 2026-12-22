package com.illary.app.data.api

import com.illary.app.BuildConfig
import com.illary.app.prototipo.model.Capitulo
import com.illary.app.prototipo.model.Itinerario
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Parada
import com.illary.app.prototipo.model.Resena

fun resolverUrlImagen(url: String?): String {
    val limpia = url?.trim().orEmpty()
    if (limpia.isEmpty()) return ""
    if (limpia.startsWith("http://") || limpia.startsWith("https://")) return limpia
    val base = BuildConfig.BASE_URL.trimEnd('/')
    return "$base/${limpia.trimStart('/')}"
}

fun emojiPorTipo(tipo: String): String = when (tipo.lowercase()) {
    "atractivo" -> "🏞️"
    "restaurante" -> "🍽️"
    "hospedaje", "hotel" -> "🏨"
    "transporte" -> "🚤"
    "servicio" -> "🧭"
    else -> "📍"
}

fun LugarDto.aModelo(usuarioActualId: Int? = null): Lugar = Lugar(
    id = id,
    nombre = nombre,
    tipo = tipo,
    emoji = emojiPorTipo(tipo),
    descripcion = descripcion,
    estado = estado,
    duenoId = if (usuarioActualId != null && duenoId == usuarioActualId) 1 else (duenoId ?: 0),
    x = 0.5f,
    y = 0.5f,
    lat = lat,
    lon = lng,
    categoriaId = categoriaId,
    direccion = direccion,
    horario = horario,
    contacto = contacto,
    imagenUrl = resolverUrlImagen(imagenUrl),
    promedioPuntaje = promedioPuntaje,
)

fun CapituloDto.aModelo(): Capitulo = Capitulo(
    titulo = titulo,
    texto = texto,
    consejo = consejoGuia,
)

fun ResenaDto.aModelo(): Resena = Resena(
    id = id,
    lugarId = lugarId,
    autor = autorNombre.ifBlank { "Viajero #$usuarioId" },
    puntaje = puntaje,
    comentario = comentario,
    estado = estado,
)

fun ParadaDto.aModelo(): Parada = Parada(
    itinerarioId = itinerarioId,
    lugarId = lugarId,
    orden = orden,
    horaSugerida = horaSugerida,
    lugarNombre = lugarNombre,
    lugarTipo = lugarTipo,
)

fun ItinerarioDto.aModelo(): Itinerario = Itinerario(
    id = id,
    nombre = nombre,
    fecha = fecha,
    paradas = paradas.map { it.aModelo() }.sortedBy { it.orden },
)
