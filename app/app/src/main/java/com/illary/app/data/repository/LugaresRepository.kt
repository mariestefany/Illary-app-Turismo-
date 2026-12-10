package com.illary.app.data.repository

import com.illary.app.data.remote.api.IllariApi
import com.illary.app.domain.model.Capitulo
import com.illary.app.domain.model.Lugar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LugaresRepository @Inject constructor(
    private val api: IllariApi,
) {
    suspend fun listarLugares(
        query: String? = null,
        tipo: String? = null,
        categoria: Int? = null,
    ): Result<List<Lugar>> = runCatching {
        api.listarLugares(query = query, tipo = tipo, categoria = categoria).map { it.toDomain() }
    }

    suspend fun detalleLugar(id: Int): Result<Lugar> = runCatching {
        api.detalleLugar(id).toDomain()
    }

    suspend fun capitulosLugar(id: Int): Result<List<Capitulo>> = runCatching {
        api.capitulosLugar(id).map { it.toDomain() }
    }
}
