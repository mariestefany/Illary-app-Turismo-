package com.illary.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Resena
import com.illary.app.prototipo.model.Reserva
import com.illary.app.prototipo.model.Rol
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

/** Negocios, reseñas y reservas guardados en Firestore. */
@Singleton
class CatalogoRepository @Inject constructor() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val lugares = db.collection("lugares")
    private val resenas = db.collection("resenas")
    private val reservas = db.collection("reservas")

    private val uid: String?
        get() = auth.currentUser?.uid

    private fun <T> escuchar(consulta: Query, convertir: (DocumentSnapshot) -> T): Flow<List<T>> =
        callbackFlow {
            val registro = consulta.addSnapshotListener { datos, error ->
                if (error != null) close(error)
                else trySend(datos!!.documents.map(convertir))
            }
            awaitClose { registro.remove() }
        }

    fun observarLugares(rol: Rol): Flow<List<Lugar>> {
        if (rol == Rol.ADMIN) return escuchar(lugares, ::aLugar)

        val publicados = escuchar(lugares.whereEqualTo("estado", "publicado"), ::aLugar)
        val usuario = uid ?: return publicados
        val propios = escuchar(lugares.whereEqualTo("duenoUid", usuario), ::aLugar)

        return combine(publicados, propios) { a, b -> (a + b).distinctBy { it.id } }
    }

    fun observarResenas(rol: Rol): Flow<List<Resena>> =
        if (rol == Rol.ADMIN) escuchar(resenas, ::aResena)
        else escuchar(resenas.whereEqualTo("estado", "publicado"), ::aResena)

    fun observarReservas(rol: Rol): Flow<List<Reserva>> {
        val usuario = uid ?: return flowOf(emptyList())
        val campo = if (rol == Rol.RESPONSABLE) "duenoUid" else "clienteUid"
        return escuchar(reservas.whereEqualTo(campo, usuario), ::aReserva)
    }

    suspend fun crearLugar(lugar: Lugar) {
        lugares.document(lugar.id.toString()).set(
            mapOf(
                "id" to lugar.id,
                "nombre" to lugar.nombre,
                "tipo" to lugar.tipo,
                "emoji" to lugar.emoji,
                "descripcion" to lugar.descripcion,
                "estado" to lugar.estado,
                "duenoUid" to uid,
                "x" to lugar.x.toDouble(),
                "y" to lugar.y.toDouble(),
            )
        ).await()
    }

    suspend fun aprobarLugar(id: Int) {
        lugares.document(id.toString()).update("estado", "publicado").await()
    }

    /** Un usuario solo puede dejar una reseña por lugar. */
    suspend fun publicarResena(resena: Resena) {
        val documento = resenas.document("${resena.lugarId}_$uid")
        documento.set(
            mapOf(
                "id" to resena.id,
                "lugarId" to resena.lugarId,
                "autor" to resena.autor,
                "puntaje" to resena.puntaje,
                "comentario" to resena.comentario,
                "estado" to resena.estado,
            )
        ).await()
    }

    suspend fun ocultarResena(id: Int) {
        resenas.whereEqualTo("id", id).get().await().documents.forEach {
            it.reference.update("estado", "oculto").await()
        }
    }

    suspend fun crearReserva(reserva: Reserva) {
        val lugar = lugares.whereEqualTo("id", reserva.lugarId)
            .whereEqualTo("estado", "publicado").get().await().documents.firstOrNull()

        reservas.document(reserva.id.toString()).set(
            mapOf(
                "id" to reserva.id,
                "lugarId" to reserva.lugarId,
                "fecha" to reserva.fecha,
                "personas" to reserva.personas,
                "nota" to reserva.nota,
                "estado" to reserva.estado,
                "clienteUid" to uid,
                "duenoUid" to lugar?.getString("duenoUid").orEmpty(),
            )
        ).await()
    }

    suspend fun cambiarEstadoReserva(id: Int, estado: String) {
        reservas.document(id.toString()).update("estado", estado).await()
    }

    private fun DocumentSnapshot.entero(campo: String) = getLong(campo)?.toInt() ?: 0

    private fun DocumentSnapshot.texto(campo: String) = getString(campo).orEmpty()

    // duenoId = 1 significa "es mío", igual que en las pantallas
    private fun aLugar(d: DocumentSnapshot) = Lugar(
        id = d.entero("id"),
        nombre = d.texto("nombre"),
        tipo = d.texto("tipo"),
        emoji = d.texto("emoji"),
        descripcion = d.texto("descripcion"),
        estado = d.texto("estado"),
        duenoId = if (uid != null && d.getString("duenoUid") == uid) 1 else 0,
        x = d.getDouble("x")?.toFloat() ?: 0.5f,
        y = d.getDouble("y")?.toFloat() ?: 0.5f,
    )

    private fun aResena(d: DocumentSnapshot) = Resena(
        d.entero("id"), d.entero("lugarId"), d.texto("autor"),
        d.entero("puntaje"), d.texto("comentario"), d.texto("estado"),
    )

    private fun aReserva(d: DocumentSnapshot) = Reserva(
        d.entero("id"), d.entero("lugarId"), d.texto("fecha"),
        d.entero("personas"), d.texto("nota"), d.texto("estado"),
    )
}
