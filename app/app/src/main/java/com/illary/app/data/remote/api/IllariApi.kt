package com.illary.app.data.remote.api

import com.illary.app.data.remote.dto.AuthResponseDto
import com.illary.app.data.remote.dto.CapituloDto
import com.illary.app.data.remote.dto.ItinerarioDto
import com.illary.app.data.remote.dto.LoginRequestDto
import com.illary.app.data.remote.dto.LugarDto
import com.illary.app.data.remote.dto.RegistroRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface IllariApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequestDto): AuthResponseDto

    @GET("lugares")
    suspend fun listarLugares(
        @Query("q") query: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("categoria") categoria: Int? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20,
    ): List<LugarDto>

    @GET("lugares/{id}")
    suspend fun detalleLugar(@Path("id") id: Int): LugarDto

    @GET("lugares/{id}/capitulos")
    suspend fun capitulosLugar(@Path("id") id: Int): List<CapituloDto>

    @GET("itinerarios")
    suspend fun listarItinerarios(): List<ItinerarioDto>

    @GET("favoritos")
    suspend fun listarFavoritos(): List<Int>

    @POST("favoritos/{lugarId}")
    suspend fun agregarFavorito(@Path("lugarId") lugarId: Int)

    @DELETE("favoritos/{lugarId}")
    suspend fun quitarFavorito(@Path("lugarId") lugarId: Int)
}
