package com.illary.app.prototipo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illary.app.data.AuthRepository
import com.illary.app.data.CatalogoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.illary.app.prototipo.data.DatosDemo
import com.illary.app.prototipo.model.Capitulo
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Reserva
import com.illary.app.prototipo.model.Resena
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.model.Ruta
import com.illary.app.prototipo.model.Usuario
import com.illary.app.prototipo.ui.navigation.Destino
import com.illary.app.prototipo.ui.navigation.Tab
import java.time.LocalDate
import java.util.Locale

private const val DUENO_DEMO = 1

/**
 * Estado en memoria que replica la lógica del prototipo (el objeto `S`).
 * Cada función que devuelve String? devuelve el mensaje de error, o null si salió bien.
 */
@HiltViewModel
class IllariViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val catalogo: CatalogoRepository,
) : ViewModel() {

    private var cargando = false

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var tab by mutableStateOf(Tab.INICIO)
        private set

    var vista by mutableStateOf<Destino?>(Destino.Bienvenida)
        private set

    var rutaMapa by mutableStateOf<Ruta?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)

    val lugares = mutableStateListOf<Lugar>().apply { addAll(DatosDemo.lugares) }
    val reservas = mutableStateListOf<Reserva>()
    val resenas = mutableStateListOf<Resena>().apply { addAll(DatosDemo.resenas) }
    val paradas = mutableStateListOf<Int>()
    val rutas: List<Ruta> = DatosDemo.rutas

    // Lugares y reseñas de ejemplo: no pertenecen a ninguna cuenta real
    private val lugaresDemo = DatosDemo.lugares.map { it.copy(duenoId = 0) }

    private fun nuevoId() = Random.nextInt(1000, Int.MAX_VALUE)

    val rol: Rol
        get() = usuario?.rol ?: Rol.TURISTA

    val pestanas: List<Tab>
        get() = when (rol) {
            Rol.TURISTA -> listOf(Tab.INICIO, Tab.MAPA, Tab.RUTAS, Tab.ITINERARIO, Tab.PERFIL)
            Rol.RESPONSABLE -> listOf(Tab.INICIO, Tab.RESERVAS, Tab.NEGOCIO, Tab.PERFIL)
            Rol.ADMIN -> listOf(Tab.INICIO, Tab.ADMIN, Tab.PERFIL)
        }

    // Recupera la sesión guardada por Firebase al abrir la app
    init {
        viewModelScope.launch {
            runCatching { auth.usuarioActual() }.getOrNull()?.let {
                usuario = it
                vista = null
            }
        }
    }

    // Cada vez que cambia la cuenta, vuelve a escuchar sus datos en Firestore
    init {
        viewModelScope.launch {
            snapshotFlow { usuario }.collectLatest { actual ->
                val rolActual = actual?.rol ?: Rol.TURISTA
                reservas.clear()
                coroutineScope {
                    launch {
                        recibir(catalogo.observarLugares(rolActual)) {
                            lugares.clear()
                            lugares.addAll(lugaresDemo + it)
                        }
                    }
                    launch {
                        recibir(catalogo.observarResenas(rolActual)) {
                            resenas.clear()
                            resenas.addAll(DatosDemo.resenas + it)
                        }
                    }
                    launch {
                        recibir(catalogo.observarReservas(rolActual)) {
                            reservas.clear()
                            reservas.addAll(it)
                        }
                    }
                }
            }
        }
    }

    private suspend fun <T> recibir(datos: Flow<List<T>>, usar: (List<T>) -> Unit) {
        datos.catch { mensaje = "No se pudieron cargar los datos: ${it.localizedMessage}" }
            .collect { usar(it) }
    }

    private fun guardar(exito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { accion() }
                .onSuccess { mensaje = exito }
                .onFailure { mensaje = "No se pudo guardar: ${it.localizedMessage}" }
        }
    }

    // Navegación

    fun irTab(destino: Tab) {
        tab = destino
        vista = null
        mensaje = null
    }

    fun abrir(destino: Destino) {
        vista = destino
        mensaje = null
    }

    fun volver() {
        vista = if (vista is Destino.Registro || vista is Destino.Login) Destino.Bienvenida else null
    }

    fun explorar() {
        vista = null
        tab = Tab.INICIO
    }

    private fun pedirCuenta(): Boolean {
        if (usuario != null) return true
        vista = Destino.Pedir
        return false
    }

    // Cuenta

    fun registrar(nombre: String, correo: String, clave: String, rol: Rol, onError: (String?) -> Unit) {
        val n = nombre.trim()
        val e = correo.trim()

        val error = when {
            n.length < 2 -> "Escribe tu nombre (mínimo 2 letras)."
            !correoValido(e) -> "Escribe un correo válido, por ejemplo nombre@correo.com."
            clave.length < 6 -> "La contraseña necesita al menos 6 caracteres."
            else -> null
        }
        if (error != null) return onError(error)

        autenticar(onError) {
            usuario = auth.registrar(n, e, clave, rol)
            vista = null
            tab = if (rol == Rol.RESPONSABLE) Tab.NEGOCIO else Tab.INICIO
            mensaje = "Cuenta creada."
        }
    }

    fun entrar(correo: String, clave: String, onError: (String?) -> Unit) {
        val e = correo.trim()
        if (e.isEmpty() || clave.isEmpty()) return onError("Escribe tu correo y contraseña.")

        autenticar(onError) {
            usuario = auth.entrar(e, clave)
            vista = null
            tab = Tab.INICIO
            mensaje = "Sesión iniciada."
        }
    }

    private fun autenticar(onError: (String?) -> Unit, accion: suspend () -> Unit) {
        if (cargando) return
        cargando = true
        onError(null)
        viewModelScope.launch {
            runCatching { accion() }.onFailure { onError(auth.mensajeDeError(it)) }
            cargando = false
        }
    }

    fun salir() {
        auth.salir()
        usuario = null
        vista = Destino.Bienvenida
        tab = Tab.INICIO
    }

    private fun correoValido(e: String) =
        e.contains("@") && e.substringAfter("@").contains(".") && !e.contains(" ")

    // Lugares, historia y reseñas

    fun lugar(id: Int): Lugar? = lugares.firstOrNull { it.id == id }

    fun ruta(id: Int): Ruta? = rutas.firstOrNull { it.id == id }

    fun tieneHistoria(id: Int): Boolean = DatosDemo.capitulos.containsKey(id)

    fun capitulos(id: Int): List<Capitulo> = DatosDemo.capitulos[id].orEmpty()

    fun promedio(id: Int): String {
        val puntajes = resenas
            .filter { it.lugarId == id && it.estado == "publicado" }
            .map { it.puntaje }

        return if (puntajes.isEmpty()) "—" else String.format(Locale.US, "%.1f", puntajes.average())
    }

    fun terminarHistoria(id: Int) {
        vista = Destino.Detalle(id)
        mensaje = "Terminaste la historia."
    }

    fun escribirResena(id: Int) {
        if (pedirCuenta()) vista = Destino.Resena(id)
    }

    fun publicarResena(lugarId: Int, puntaje: Int, comentario: String): String? {
        val texto = comentario.trim()

        if (texto.length < 3) return "Escribe al menos 3 letras de comentario."
        val autor = usuario?.nombre ?: return "Inicia sesión para escribir una reseña."
        if (resenas.any { it.lugarId == lugarId && it.autor == autor }) {
            return "Ya registraste una reseña para este lugar."
        }

        val resena = Resena(nuevoId(), lugarId, autor, puntaje, texto, "publicado")
        guardar("Reseña publicada.") { catalogo.publicarResena(resena) }
        vista = Destino.Detalle(lugarId)
        return null
    }

    // Reservas

    fun reservar(id: Int) {
        if (pedirCuenta()) vista = Destino.Reservar(id)
    }

    fun enviarReserva(lugarId: Int, fecha: String, personas: Int, nota: String): String? {
        val f = fecha.trim()

        if (f.isEmpty()) return "Elige una fecha para continuar."
        if (runCatching { LocalDate.parse(f) }.isFailure) return "Escribe la fecha como AAAA-MM-DD."

        val reserva = Reserva(nuevoId(), lugarId, f, personas, nota.trim(), "pendiente")
        guardar("Solicitud enviada. El negocio debe confirmarla.") { catalogo.crearReserva(reserva) }
        vista = null
        tab = Tab.RESERVAS
        return null
    }

    fun reservasVisibles(): List<Reserva> =
        if (rol != Rol.RESPONSABLE) {
            reservas.toList()
        } else {
            reservas.filter { r -> lugar(r.lugarId)?.duenoId == DUENO_DEMO }
        }

    fun cambiarEstado(id: Int, estado: String) {
        guardar("Reserva $estado.") { catalogo.cambiarEstadoReserva(id, estado) }
    }

    // Itinerario y rutas

    fun agregarParada(lugarId: Int) {
        if (!pedirCuenta()) return

        if (lugarId in paradas) {
            mensaje = "Ese lugar ya está en tu itinerario."
        } else {
            paradas.add(lugarId)
            mensaje = "Agregado al itinerario."
        }
    }

    fun mover(indice: Int, delta: Int) {
        val j = indice + delta
        if (indice !in paradas.indices || j !in paradas.indices) return

        val temporal = paradas[indice]
        paradas[indice] = paradas[j]
        paradas[j] = temporal
    }

    fun quitarParada(indice: Int) {
        if (indice in paradas.indices) paradas.removeAt(indice)
    }

    fun usarRuta(id: Int) {
        if (!pedirCuenta()) return
        val ruta = ruta(id) ?: return

        paradas.clear()
        paradas.addAll(ruta.lugarIds)
        mensaje = "Ruta copiada a tu itinerario."
        vista = null
        tab = Tab.ITINERARIO
    }

    fun verRutaEnMapa(id: Int) {
        rutaMapa = ruta(id)
        vista = null
        tab = Tab.MAPA
    }

    fun quitarRutaDelMapa() {
        rutaMapa = null
    }

    // Negocio y administración

    fun misNegocios(): List<Lugar> = lugares.filter { it.duenoId == DUENO_DEMO }

    fun crearNegocio(nombre: String, tipo: String, descripcion: String): String? {
        val n = nombre.trim()
        if (n.isEmpty()) return "Escribe el nombre del negocio."

        val negocio =
            Lugar(
                id = nuevoId(),
                nombre = n,
                tipo = tipo,
                emoji = "📍",
                descripcion = descripcion.trim().ifEmpty { "Sin descripción." },
                estado = "pendiente",
                duenoId = DUENO_DEMO,
                x = 0.52f,
                y = 0.58f,
            )
        guardar("Enviado a revisión. Un admin debe aprobarlo.") { catalogo.crearLugar(negocio) }
        return null
    }

    fun aprobar(id: Int) {
        guardar("Negocio publicado.") { catalogo.aprobarLugar(id) }
    }

    fun ocultar(id: Int) {
        guardar("Reseña oculta.") { catalogo.ocultarResena(id) }
    }
}
