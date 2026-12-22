package com.illary.app.data

import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonParser
import com.google.maps.android.PolyUtil
import com.illary.app.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// Peticiones y respuestas de Google Routes API
data class Coordenada(val latitude: Double, val longitude: Double)
data class Ubicacion(val latLng: Coordenada)
data class Punto(val location: Ubicacion)
data class RutaRequest(
    val origin: Punto,
    val destination: Punto,
    val intermediates: List<Punto>? = null,
    val optimizeWaypointOrder: Boolean? = null,
    val travelMode: String = "DRIVE",
)
data class PolylineDto(val encodedPolyline: String?)
data class RutaDto(val distanceMeters: Int?, val duration: String?, val polyline: PolylineDto?)
data class RutaResponse(val routes: List<RutaDto>?)

interface RoutesApi {
    @POST("directions/v2:computeRoutes")
    suspend fun calcular(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Header("X-Goog-FieldMask") campos: String,
        @Body request: RutaRequest,
    ): RutaResponse
}

data class RutaOptima(val puntos: List<LatLng>, val km: Double, val minutos: Int)

@Singleton
class RutaRepository @Inject constructor() {

    private val api = Retrofit.Builder()
        .baseUrl("https://routes.googleapis.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RoutesApi::class.java)

    /** El primer punto es el origen, el último el destino; los intermedios se reordenan. */
    suspend fun rutaOptima(puntos: List<LatLng>): RutaOptima {
        val lista = puntos.map { Punto(Ubicacion(Coordenada(it.latitude, it.longitude))) }
        val intermedios = lista.drop(1).dropLast(1)

        val respuesta = try {
            api.calcular(
                apiKey = BuildConfig.MAPS_API_KEY,
                campos = "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline",
                request = RutaRequest(
                    origin = lista.first(),
                    destination = lista.last(),
                    intermediates = intermedios.ifEmpty { null },
                    optimizeWaypointOrder = if (intermedios.size > 1) true else null,
                ),
            )
        } catch (e: HttpException) {
            val detalle = runCatching {
                JsonParser.parseString(e.response()?.errorBody()?.string())
                    .asJsonObject.getAsJsonObject("error").get("message").asString
            }.getOrNull()
            error("Google respondió ${e.code()}: ${detalle ?: "sin detalle"}")
        }

        val ruta = respuesta.routes?.firstOrNull()
        val linea = ruta?.polyline?.encodedPolyline
            ?: error("No hay una ruta en auto entre esos puntos.")
        val segundos = ruta.duration?.removeSuffix("s")?.toDoubleOrNull() ?: 0.0

        return RutaOptima(
            puntos = PolyUtil.decode(linea),
            km = (ruta.distanceMeters ?: 0) / 1000.0,
            minutos = (segundos / 60).roundToInt(),
        )
    }
}