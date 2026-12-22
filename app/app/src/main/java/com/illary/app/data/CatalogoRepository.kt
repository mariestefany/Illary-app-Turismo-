package com.illary.app.data

import com.illary.app.data.api.IllariApi
import com.illary.app.data.api.ItinerarioCreateDto
import com.illary.app.data.api.NegocioRequestDto
import com.illary.app.data.api.ParadaCreateDto
import com.illary.app.data.api.ParadasReordenarDto
import com.illary.app.data.api.ResenaCreateDto
import com.illary.app.data.api.aModelo
import com.illary.app.prototipo.model.Capitulo
import com.illary.app.prototipo.model.Itinerario
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Parada
import com.illary.app.prototipo.model.Resena
import javax.inject.Inject
import javax.inject.Singleton

/** Repositorio del catálogo conectado a la API REST de Illari (FastAPI). */
@Singleton
class CatalogoRepository @Inject constructor(
    private val api: IllariApi,
    private val auth: AuthRepository,
) {
    suspend fun listarLugares(
        q: String? = null,
        tipo: String? = null,
        page: Int = 1,
        size: Int = 10,
    ): List<Lugar> {
        val tipoApi = when (tipo?.lowercase()) {
            null, "", "todos" -> null
            "hotel" -> "hospedaje"
            else -> tipo.lowercase()
        }
        val query = q?.trim()?.takeIf { it.isNotEmpty() }
        val userId = auth.usuarioIdActual
        return api.listarLugares(q = query, tipo = tipoApi, page = page, size = size)
            .map { it.aModelo(userId) }
    }

    suspend fun detalleLugar(id: Int): Lugar =
        api.detalleLugar(id).aModelo(auth.usuarioIdActual)

    suspend fun capitulosLugar(id: Int): List<Capitulo> =
        api.capitulosLugar(id).map { it.aModelo() }

    suspend fun listarResenasLugar(lugarId: Int): List<Resena> =
        api.listarResenasLugar(lugarId).map { it.aModelo() }

    suspend fun crearResena(lugarId: Int, puntaje: Int, comentario: String): Resena =
        api.crearResena(ResenaCreateDto(lugarId, puntaje, comentario.trim())).aModelo()

    suspend fun listarFavoritos(): List<Int> =
        api.listarFavoritos()

    suspend fun listarFavoritosLugares(): List<Lugar> =
        api.listarFavoritosLugares().map { it.aModelo(auth.usuarioIdActual) }

    suspend fun agregarFavorito(lugarId: Int) {
        api.agregarFavorito(lugarId)
    }

    suspend fun quitarFavorito(lugarId: Int) {
        api.quitarFavorito(lugarId)
    }

    suspend fun listarItinerarios(): List<Itinerario> =
        api.listarItinerarios().map { it.aModelo() }

    suspend fun crearItinerario(nombre: String, fecha: String): Itinerario =
        api.crearItinerario(ItinerarioCreateDto(nombre.trim(), fecha.trim())).aModelo()

    suspend fun eliminarItinerario(id: Int) {
        api.eliminarItinerario(id)
    }

    suspend fun agregarParada(itinerarioId: Int, lugarId: Int, horaSugerida: String = "09:00"): Parada =
        api.agregarParada(itinerarioId, ParadaCreateDto(lugarId, horaSugerida)).aModelo()

    suspend fun quitarParada(itinerarioId: Int, lugarId: Int) {
        api.quitarParada(itinerarioId, lugarId)
    }

    suspend fun reordenarParadas(itinerarioId: Int, lugarIds: List<Int>): List<Parada> =
        api.reordenarParadas(itinerarioId, ParadasReordenarDto(lugarIds)).map { it.aModelo() }

    suspend fun listarMisNegocios(): List<Lugar> =
        api.listarMisNegocios().map { it.aModelo(auth.usuarioIdActual) }

    suspend fun registrarNegocio(
        nombre: String,
        tipo: String,
        descripcion: String,
        direccion: String,
        horario: String,
        contacto: String,
    ): Lugar = api.registrarNegocio(
        NegocioRequestDto(
            nombre = nombre.trim(),
            tipo = if (tipo.lowercase() == "hotel") "hospedaje" else tipo.lowercase(),
            descripcion = descripcion.trim(),
            direccion = direccion.trim().ifBlank { "Puno, Perú" },
            horario = horario.trim(),
            contacto = contacto.trim(),
        )
    ).aModelo(auth.usuarioIdActual)

    suspend fun editarNegocio(
        id: Int,
        nombre: String,
        tipo: String,
        descripcion: String,
        direccion: String,
        horario: String,
        contacto: String,
    ): Lugar = api.editarNegocio(
        id = id,
        body = NegocioRequestDto(
            nombre = nombre.trim(),
            tipo = if (tipo.lowercase() == "hotel") "hospedaje" else tipo.lowercase(),
            descripcion = descripcion.trim(),
            direccion = direccion.trim().ifBlank { "Puno, Perú" },
            horario = horario.trim(),
            contacto = contacto.trim(),
        )
    ).aModelo(auth.usuarioIdActual)
}
