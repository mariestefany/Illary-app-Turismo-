package com.illary.app.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class RegistroRequestDto(
    val nombre: String,
    val email: String,
    val password: String,
    val rol: String = "usuario",
)

data class LoginRequestDto(
    val email: String,
    val password: String,
)

data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String,
)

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
    val direccion: String = "",
    val horario: String = "",
    val contacto: String = "",
    @SerializedName("imagen_url") val imagenUrl: String = "",
    val estado: String = "publicado",
    @SerializedName("dueno_id") val duenoId: Int? = null,
    @SerializedName("es_muestra") val esMuestra: Boolean = true,
    @SerializedName("promedio_puntaje") val promedioPuntaje: Double = 0.0,
)

data class CapituloDto(
    val id: Int,
    @SerializedName("lugar_id") val lugarId: Int,
    val orden: Int,
    val titulo: String,
    val texto: String,
    @SerializedName("imagen_url") val imagenUrl: String = "",
    @SerializedName("consejo_guia") val consejoGuia: String = "",
)

data class OkDto(
    val ok: Boolean = true,
)

data class ResenaCreateDto(
    @SerializedName("lugar_id") val lugarId: Int,
    val puntaje: Int,
    val comentario: String,
)

data class ResenaDto(
    val id: Int,
    @SerializedName("usuario_id") val usuarioId: Int,
    @SerializedName("lugar_id") val lugarId: Int,
    val puntaje: Int,
    val comentario: String,
    val estado: String,
    @SerializedName("autor_nombre") val autorNombre: String = "",
)

data class ItinerarioCreateDto(
    val nombre: String,
    val fecha: String,
)

data class ParadaCreateDto(
    @SerializedName("lugar_id") val lugarId: Int,
    @SerializedName("hora_sugerida") val horaSugerida: String = "09:00",
)

data class ParadasReordenarDto(
    @SerializedName("lugar_ids") val lugarIds: List<Int>,
)

data class ParadaDto(
    @SerializedName("itinerario_id") val itinerarioId: Int,
    @SerializedName("lugar_id") val lugarId: Int,
    val orden: Int,
    @SerializedName("hora_sugerida") val horaSugerida: String = "09:00",
    @SerializedName("lugar_nombre") val lugarNombre: String = "",
    @SerializedName("lugar_tipo") val lugarTipo: String = "",
)

data class ItinerarioDto(
    val id: Int,
    @SerializedName("usuario_id") val usuarioId: Int,
    val nombre: String,
    val fecha: String,
    val paradas: List<ParadaDto> = emptyList(),
)

data class NegocioRequestDto(
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val direccion: String = "Puno, Perú",
    val horario: String = "",
    val contacto: String = "",
    val lat: Double = -15.8402,
    val lng: Double = -70.0281,
    @SerializedName("categoria_id") val categoriaId: Int? = null,
)

interface IllariApi {
    @POST("auth/registro")
    suspend fun registro(@Body body: RegistroRequestDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @GET("auth/me")
    suspend fun me(): UsuarioDto

    @GET("lugares")
    suspend fun listarLugares(
        @Query("q") q: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("categoria") categoria: Int? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10,
    ): List<LugarDto>

    @GET("lugares/{id}")
    suspend fun detalleLugar(@Path("id") id: Int): LugarDto

    @GET("lugares/{id}/capitulos")
    suspend fun capitulosLugar(@Path("id") id: Int): List<CapituloDto>

    @GET("lugares/{id}/resenas")
    suspend fun listarResenasLugar(@Path("id") id: Int): List<ResenaDto>

    @POST("resenas")
    suspend fun crearResena(@Body body: ResenaCreateDto): ResenaDto

    @GET("favoritos")
    suspend fun listarFavoritos(): List<Int>

    @GET("favoritos/lugares")
    suspend fun listarFavoritosLugares(): List<LugarDto>

    @POST("favoritos/{lugarId}")
    suspend fun agregarFavorito(@Path("lugarId") lugarId: Int): OkDto

    @DELETE("favoritos/{lugarId}")
    suspend fun quitarFavorito(@Path("lugarId") lugarId: Int): Response<Unit>

    @GET("itinerarios")
    suspend fun listarItinerarios(): List<ItinerarioDto>

    @POST("itinerarios")
    suspend fun crearItinerario(@Body body: ItinerarioCreateDto): ItinerarioDto

    @DELETE("itinerarios/{id}")
    suspend fun eliminarItinerario(@Path("id") id: Int): Response<Unit>

    @POST("itinerarios/{id}/paradas")
    suspend fun agregarParada(@Path("id") id: Int, @Body body: ParadaCreateDto): ParadaDto

    @DELETE("itinerarios/{id}/paradas/{lugarId}")
    suspend fun quitarParada(@Path("id") id: Int, @Path("lugarId") lugarId: Int): Response<Unit>

    @PUT("itinerarios/{id}/paradas/reordenar")
    suspend fun reordenarParadas(@Path("id") id: Int, @Body body: ParadasReordenarDto): List<ParadaDto>

    @GET("negocios/mios")
    suspend fun listarMisNegocios(): List<LugarDto>

    @POST("negocios")
    suspend fun registrarNegocio(@Body body: NegocioRequestDto): LugarDto

    @PUT("negocios/{id}")
    suspend fun editarNegocio(@Path("id") id: Int, @Body body: NegocioRequestDto): LugarDto

    @GET("health")
    suspend fun health(): Response<Unit>
}
