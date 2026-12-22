package com.illary.app.prototipo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.illary.app.prototipo.data.DatosDemo
import com.illary.app.prototipo.model.Capitulo
import com.illary.app.prototipo.model.Itinerario
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Parada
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
@OptIn(FlowPreview::class)
@HiltViewModel
class IllariViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val catalogo: CatalogoRepository,
) : ViewModel() {

    private companion object {
        const val PAGE_SIZE = 10
    }

    var autenticadoCargando by mutableStateOf(false)
        private set

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var tab by mutableStateOf(Tab.INICIO)
        private set

    var vista by mutableStateOf<Destino?>(Destino.Bienvenida)
        private set

    var rutaMapa by mutableStateOf<Ruta?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)

    // Búsqueda con debounce y paginación en Inicio
    var consultaInicio by mutableStateOf("")
        private set
    var tipoInicio by mutableStateOf("todos")
        private set
    var cargandoLugares by mutableStateOf(false)
        private set
    var cargandoMasLugares by mutableStateOf(false)
        private set
    var hayMasLugares by mutableStateOf(false)
        private set
    var errorLugares by mutableStateOf<String?>(null)
        private set
    private var paginaInicio = 1

    private val consultaFlow = MutableStateFlow("")
    private val tipoFlow = MutableStateFlow("todos")
    private val recargarLugaresFlow = MutableStateFlow(0)

    val lugares = mutableStateListOf<Lugar>().apply { addAll(DatosDemo.lugares) }
    val favoritos = mutableStateListOf<Int>()
    val favoritosLugares = mutableStateListOf<Lugar>()
    val misNegociosLista = mutableStateListOf<Lugar>()
    val reservas = mutableStateListOf<Reserva>()
    val resenas = mutableStateListOf<Resena>().apply { addAll(DatosDemo.resenas) }
    val itinerarios = mutableStateListOf<Itinerario>()
    val paradas = mutableStateListOf<Int>()
    val rutas: List<Ruta> = DatosDemo.rutas
    val capitulosCache = mutableStateMapOf<Int, List<Capitulo>>()

    var cargandoFavoritos by mutableStateOf(false)
        private set
    var cargandoNegocios by mutableStateOf(false)
        private set
    var guardandoNegocio by mutableStateOf(false)
        private set
    var errorNegocios by mutableStateOf<String?>(null)
        private set

    var itinerarioActivoId by mutableStateOf<Int?>(null)
        private set
    var cargandoItinerarios by mutableStateOf(false)
        private set
    var errorItinerarios by mutableStateOf<String?>(null)
        private set

    var cargandoResenas by mutableStateOf(false)
        private set
    var enviandoResena by mutableStateOf(false)
        private set
    var errorResenas by mutableStateOf<String?>(null)
        private set

    private fun nuevoId() = Random.nextInt(1000, Int.MAX_VALUE)

    val rol: Rol
        get() = usuario?.rol ?: Rol.TURISTA

    val pestanas: List<Tab>
        get() = when (rol) {
            Rol.TURISTA -> listOf(Tab.INICIO, Tab.MAPA, Tab.RUTAS, Tab.ITINERARIO, Tab.PERFIL)
            Rol.RESPONSABLE -> listOf(Tab.INICIO, Tab.RESERVAS, Tab.NEGOCIO, Tab.PERFIL)
            Rol.ADMIN -> listOf(Tab.INICIO, Tab.ADMIN, Tab.PERFIL)
        }

    // Recupera la sesión guardada en DataStore y escucha expiración por 401
    init {
        viewModelScope.launch {
            runCatching { auth.usuarioActual() }.getOrNull()?.let {
                usuario = it
                vista = null
            }
        }
        viewModelScope.launch {
            auth.sesionExpirada.collect {
                usuario = null
                favoritos.clear()
                favoritosLugares.clear()
                misNegociosLista.clear()
                itinerarios.clear()
                itinerarioActivoId = null
                paradas.clear()
                reservas.clear()
                vista = Destino.Login
                tab = Tab.INICIO
                mensaje = "Tu sesión expiró. Inicia sesión nuevamente."
            }
        }
    }

    // Búsqueda al escribir con debounce en Inicio
    init {
        viewModelScope.launch {
            combine(
                consultaFlow.debounce(350).distinctUntilChanged(),
                tipoFlow,
                recargarLugaresFlow,
            ) { q, tipo, _ -> q to tipo }.collectLatest { (q, tipo) ->
                cargarLugares(q = q, tipo = tipo, pagina = 1, anexar = false)
            }
        }
    }

    // Al cambiar la cuenta, carga favoritos, itinerarios y negocios (según rol)
    init {
        viewModelScope.launch {
            snapshotFlow { usuario }.collectLatest { actual ->
                if (actual == null) {
                    favoritos.clear()
                    favoritosLugares.clear()
                    misNegociosLista.clear()
                    itinerarios.clear()
                    itinerarioActivoId = null
                    paradas.clear()
                } else {
                    cargarFavoritos()
                    cargarItinerarios()
                    if (actual.rol == Rol.RESPONSABLE || actual.rol == Rol.ADMIN) {
                        cargarMisNegocios()
                    } else {
                        misNegociosLista.clear()
                    }
                }
            }
        }
    }

    fun cambiarConsultaInicio(texto: String) {
        consultaInicio = texto
        consultaFlow.value = texto
    }

    fun cambiarTipoInicio(tipo: String) {
        tipoInicio = tipo
        tipoFlow.value = tipo
    }

    fun reintentarLugares() {
        recargarLugaresFlow.value += 1
    }

    fun cargarMasLugares() {
        if (cargandoLugares || cargandoMasLugares || !hayMasLugares) return
        viewModelScope.launch {
            cargarLugares(q = consultaInicio, tipo = tipoInicio, pagina = paginaInicio + 1, anexar = true)
        }
    }

    private suspend fun cargarLugares(q: String, tipo: String, pagina: Int, anexar: Boolean) {
        if (anexar) cargandoMasLugares = true else cargandoLugares = true
        errorLugares = null
        runCatching { catalogo.listarLugares(q = q, tipo = tipo, page = pagina, size = PAGE_SIZE) }
            .onSuccess { lista ->
                if (anexar) {
                    val existentes = lugares.map { it.id }.toSet()
                    lugares.addAll(lista.filter { it.id !in existentes })
                } else {
                    lugares.clear()
                    lugares.addAll(lista)
                }
                paginaInicio = pagina
                hayMasLugares = lista.size >= PAGE_SIZE
            }
            .onFailure { error ->
                errorLugares = auth.mensajeDeError(error)
                if (!anexar && lugares.isEmpty()) {
                    lugares.addAll(DatosDemo.lugares)
                }
            }
        cargandoLugares = false
        cargandoMasLugares = false
    }

    fun cargarFavoritos() {
        if (usuario == null) return
        cargandoFavoritos = true
        viewModelScope.launch {
            runCatching { catalogo.listarFavoritosLugares() }
                .onSuccess { lista ->
                    favoritosLugares.clear()
                    favoritosLugares.addAll(lista)
                    favoritos.clear()
                    favoritos.addAll(lista.map { it.id })
                }
                .onFailure {
                    runCatching { catalogo.listarFavoritos() }
                        .onSuccess { ids ->
                            favoritos.clear()
                            favoritos.addAll(ids)
                        }
                }
            cargandoFavoritos = false
        }
    }

    fun esFavorito(lugarId: Int): Boolean = lugarId in favoritos

    fun alternarFavorito(lugarId: Int) {
        if (!pedirCuenta()) return
        val eraFavorito = lugarId in favoritos
        val lugarCache = lugar(lugarId)
        if (eraFavorito) {
            favoritos.remove(lugarId)
            favoritosLugares.removeAll { it.id == lugarId }
        } else {
            favoritos.add(lugarId)
            if (lugarCache != null && favoritosLugares.none { it.id == lugarId }) {
                favoritosLugares.add(lugarCache)
            }
        }

        viewModelScope.launch {
            val resultado = runCatching {
                if (eraFavorito) catalogo.quitarFavorito(lugarId) else catalogo.agregarFavorito(lugarId)
            }
            resultado
                .onSuccess {
                    mensaje = if (eraFavorito) "Quitado de favoritos." else "Guardado en favoritos."
                }
                .onFailure { error ->
                    if (eraFavorito) {
                        if (lugarId !in favoritos) favoritos.add(lugarId)
                        if (lugarCache != null && favoritosLugares.none { it.id == lugarId }) {
                            favoritosLugares.add(lugarCache)
                        }
                    } else {
                        favoritos.remove(lugarId)
                        favoritosLugares.removeAll { it.id == lugarId }
                    }
                    mensaje = auth.mensajeDeError(error)
                }
        }
    }

    private fun guardar(exito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { accion() }
                .onSuccess { mensaje = exito }
                .onFailure { mensaje = auth.mensajeDeError(it) }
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
        if (destino is Destino.Detalle) {
            cargarResenasLugar(destino.id)
            cargarCapitulosLugar(destino.id)
        } else if (destino is Destino.Historia) {
            cargarCapitulosLugar(destino.id)
        }
    }

    fun cargarResenasLugar(lugarId: Int) {
        cargandoResenas = true
        errorResenas = null
        viewModelScope.launch {
            runCatching { catalogo.listarResenasLugar(lugarId) }
                .onSuccess { lista ->
                    resenas.removeAll { it.lugarId == lugarId }
                    resenas.addAll(lista.filter { it.estado == "publicado" })
                }
                .onFailure { error ->
                    errorResenas = auth.mensajeDeError(error)
                }
            cargandoResenas = false
        }
    }

    private fun cargarCapitulosLugar(lugarId: Int) {
        if (capitulosCache.containsKey(lugarId)) return
        viewModelScope.launch {
            runCatching { catalogo.capitulosLugar(lugarId) }
                .onSuccess { if (it.isNotEmpty()) capitulosCache[lugarId] = it }
        }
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
        val error = when {
            e.isEmpty() || clave.isEmpty() -> "Escribe tu correo y contraseña."
            !correoValido(e) -> "Escribe un correo válido, por ejemplo nombre@correo.com."
            clave.length < 6 -> "La contraseña debe tener al menos 6 caracteres."
            else -> null
        }
        if (error != null) return onError(error)

        autenticar(onError) {
            usuario = auth.entrar(e, clave)
            vista = null
            tab = Tab.INICIO
            mensaje = "Sesión iniciada."
        }
    }

    private fun autenticar(onError: (String?) -> Unit, accion: suspend () -> Unit) {
        if (autenticadoCargando) return
        autenticadoCargando = true
        onError(null)
        viewModelScope.launch {
            runCatching { accion() }.onFailure { onError(auth.mensajeDeError(it)) }
            autenticadoCargando = false
        }
    }

    fun salir() {
        viewModelScope.launch {
            auth.salir()
        }
        usuario = null
        vista = Destino.Bienvenida
        tab = Tab.INICIO
    }

    private fun correoValido(e: String) =
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(e)

    // Lugares, historia y reseñas

    fun lugar(id: Int): Lugar? =
        lugares.firstOrNull { it.id == id }
            ?: favoritosLugares.firstOrNull { it.id == id }
            ?: misNegociosLista.firstOrNull { it.id == id }

    fun ruta(id: Int): Ruta? = rutas.firstOrNull { it.id == id }

    fun tieneHistoria(id: Int): Boolean =
        capitulosCache[id]?.isNotEmpty() == true || DatosDemo.capitulos.containsKey(id)

    fun capitulos(id: Int): List<Capitulo> =
        capitulosCache[id]?.takeIf { it.isNotEmpty() } ?: DatosDemo.capitulos[id].orEmpty()

    fun promedio(id: Int): String {
        val lugarApi = lugar(id)?.promedioPuntaje ?: 0.0
        val puntajes = resenas
            .filter { it.lugarId == id && it.estado == "publicado" }
            .map { it.puntaje }

        return when {
            puntajes.isNotEmpty() -> String.format(Locale.US, "%.1f", puntajes.average())
            lugarApi > 0.0 -> String.format(Locale.US, "%.1f", lugarApi)
            else -> "—"
        }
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
        if (usuario == null) {
            vista = Destino.Pedir
            return "Inicia sesión para escribir una reseña."
        }
        publicarResenaEnApi(
            lugarId = lugarId,
            puntaje = puntaje,
            comentario = texto,
            onError = { mensaje = it },
            onExito = { vista = Destino.Detalle(lugarId) },
        )
        return null
    }

    fun publicarResenaEnApi(
        lugarId: Int,
        puntaje: Int,
        comentario: String,
        onError: (String?) -> Unit,
        onExito: () -> Unit = {},
    ) {
        val texto = comentario.trim()
        if (texto.length < 3) {
            onError("Escribe al menos 3 letras de comentario.")
            return
        }
        if (usuario == null) {
            vista = Destino.Pedir
            return
        }
        if (enviandoResena) return
        enviandoResena = true
        onError(null)
        viewModelScope.launch {
            runCatching { catalogo.crearResena(lugarId, puntaje, texto) }
                .onSuccess { nueva ->
                    resenas.removeAll { it.id == nueva.id }
                    resenas.add(0, nueva)
                    mensaje = "Reseña publicada."
                    onExito()
                }
                .onFailure { error ->
                    onError(auth.mensajeDeError(error))
                }
            enviandoResena = false
        }
    }

    // Reservas (opcional — sin cambios en backend)

    fun reservar(id: Int) {
        if (pedirCuenta()) vista = Destino.Reservar(id)
    }

    fun enviarReserva(lugarId: Int, fecha: String, personas: Int, nota: String): String? {
        val f = fecha.trim()
        if (f.isEmpty()) return "Elige una fecha para continuar."
        if (runCatching { LocalDate.parse(f) }.isFailure) return "Escribe la fecha como AAAA-MM-DD."
        reservas.add(Reserva(nuevoId(), lugarId, f, personas, nota.trim(), "pendiente"))
        mensaje = "Solicitud enviada. El negocio debe confirmarla."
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
        val idx = reservas.indexOfFirst { it.id == id }
        if (idx >= 0) reservas[idx] = reservas[idx].copy(estado = estado)
        mensaje = "Reserva $estado."
    }

    // Itinerario y rutas

    fun itinerarioActivo(): Itinerario? =
        itinerarios.firstOrNull { it.id == itinerarioActivoId } ?: itinerarios.firstOrNull()

    private fun sincronizarParadasActivas() {
        val activo = itinerarioActivo()
        itinerarioActivoId = activo?.id
        paradas.clear()
        if (activo != null) {
            paradas.addAll(activo.paradas.sortedBy { it.orden }.map { it.lugarId })
        }
    }

    fun cargarItinerarios() {
        if (usuario == null) return
        cargandoItinerarios = true
        errorItinerarios = null
        viewModelScope.launch {
            runCatching { catalogo.listarItinerarios() }
                .onSuccess { lista ->
                    itinerarios.clear()
                    itinerarios.addAll(lista)
                    sincronizarParadasActivas()
                }
                .onFailure { error ->
                    errorItinerarios = auth.mensajeDeError(error)
                }
            cargandoItinerarios = false
        }
    }

    fun seleccionarItinerario(id: Int) {
        itinerarioActivoId = id
        sincronizarParadasActivas()
    }

    fun crearItinerario(nombre: String, fecha: String): String? {
        if (!pedirCuenta()) return null
        val n = nombre.trim()
        val f = fecha.trim()
        if (n.length < 2) return "Escribe un nombre de al menos 2 caracteres."
        if (runCatching { LocalDate.parse(f) }.isFailure) return "Escribe la fecha como AAAA-MM-DD."

        viewModelScope.launch {
            runCatching { catalogo.crearItinerario(n, f) }
                .onSuccess { nuevo ->
                    itinerarios.add(0, nuevo)
                    itinerarioActivoId = nuevo.id
                    sincronizarParadasActivas()
                    mensaje = "Itinerario creado."
                }
                .onFailure { mensaje = auth.mensajeDeError(it) }
        }
        return null
    }

    fun eliminarItinerario(id: Int) {
        if (!pedirCuenta()) return
        viewModelScope.launch {
            runCatching { catalogo.eliminarItinerario(id) }
                .onSuccess {
                    itinerarios.removeAll { it.id == id }
                    itinerarioActivoId = itinerarios.firstOrNull()?.id
                    sincronizarParadasActivas()
                    mensaje = "Itinerario eliminado."
                }
                .onFailure { mensaje = auth.mensajeDeError(it) }
        }
    }

    fun agregarParada(lugarId: Int) {
        if (!pedirCuenta()) return
        val existente = itinerarioActivo()
        if (existente != null && existente.paradas.any { it.lugarId == lugarId }) {
            mensaje = "Ese lugar ya está en tu itinerario."
            return
        }
        viewModelScope.launch {
            runCatching {
                val destino = existente ?: catalogo.crearItinerario(
                    nombre = "Mi día en Puno",
                    fecha = LocalDate.now().toString(),
                ).also {
                    itinerarios.add(0, it)
                    itinerarioActivoId = it.id
                }
                val hora = "${9 + destino.paradas.size * 2}:00"
                val parada = catalogo.agregarParada(destino.id, lugarId, hora)
                val idx = itinerarios.indexOfFirst { it.id == destino.id }
                if (idx >= 0) {
                    val actualizado = itinerarios[idx].copy(paradas = itinerarios[idx].paradas + parada)
                    itinerarios[idx] = actualizado
                }
                sincronizarParadasActivas()
            }
                .onSuccess { mensaje = "Agregado al itinerario." }
                .onFailure { mensaje = auth.mensajeDeError(it) }
        }
    }

    fun mover(indice: Int, delta: Int) {
        val activo = itinerarioActivo() ?: return
        val j = indice + delta
        if (indice !in paradas.indices || j !in paradas.indices) return

        val backup = paradas.toList()
        val temporal = paradas[indice]
        paradas[indice] = paradas[j]
        paradas[j] = temporal
        val nuevoOrden = paradas.toList()

        viewModelScope.launch {
            runCatching { catalogo.reordenarParadas(activo.id, nuevoOrden) }
                .onSuccess { actualizadas ->
                    val idx = itinerarios.indexOfFirst { it.id == activo.id }
                    if (idx >= 0) itinerarios[idx] = itinerarios[idx].copy(paradas = actualizadas)
                    sincronizarParadasActivas()
                }
                .onFailure {
                    paradas.clear()
                    paradas.addAll(backup)
                    mensaje = auth.mensajeDeError(it)
                }
        }
    }

    fun quitarParada(indice: Int) {
        val activo = itinerarioActivo() ?: return
        if (indice !in paradas.indices) return
        val lugarId = paradas[indice]

        viewModelScope.launch {
            runCatching { catalogo.quitarParada(activo.id, lugarId) }
                .onSuccess {
                    val idx = itinerarios.indexOfFirst { it.id == activo.id }
                    if (idx >= 0) {
                        val restantes = itinerarios[idx].paradas
                            .filterNot { it.lugarId == lugarId }
                            .sortedBy { it.orden }
                            .mapIndexed { i, p -> p.copy(orden = i + 1) }
                        itinerarios[idx] = itinerarios[idx].copy(paradas = restantes)
                    }
                    sincronizarParadasActivas()
                    mensaje = "Parada quitada."
                }
                .onFailure { mensaje = auth.mensajeDeError(it) }
        }
    }

    fun usarRuta(id: Int) {
        if (!pedirCuenta()) return
        val ruta = ruta(id) ?: return
        viewModelScope.launch {
            runCatching {
                val nuevo = catalogo.crearItinerario(ruta.nombre, LocalDate.now().toString())
                val agregadas = mutableListOf<Parada>()
                ruta.lugarIds.forEachIndexed { idx, lugarId ->
                    runCatching {
                        agregadas.add(catalogo.agregarParada(nuevo.id, lugarId, "${9 + idx * 2}:00"))
                    }
                }
                itinerarios.add(0, nuevo.copy(paradas = agregadas))
                itinerarioActivoId = nuevo.id
                sincronizarParadasActivas()
                vista = null
                tab = Tab.ITINERARIO
                mensaje = "Ruta copiada a tu itinerario."
            }.onFailure {
                mensaje = auth.mensajeDeError(it)
            }
        }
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

    fun misNegocios(): List<Lugar> = misNegociosLista.toList()

    fun cargarMisNegocios() {
        if (usuario == null || (rol != Rol.RESPONSABLE && rol != Rol.ADMIN)) return
        cargandoNegocios = true
        errorNegocios = null
        viewModelScope.launch {
            runCatching { catalogo.listarMisNegocios() }
                .onSuccess { lista ->
                    misNegociosLista.clear()
                    misNegociosLista.addAll(lista)
                }
                .onFailure { error ->
                    errorNegocios = auth.mensajeDeError(error)
                }
            cargandoNegocios = false
        }
    }

    fun crearNegocio(
        nombre: String,
        tipo: String,
        descripcion: String,
        direccion: String = "Puno, Perú",
        horario: String = "",
        contacto: String = "",
        onError: (String?) -> Unit = {},
        onExito: () -> Unit = {},
    ) {
        val n = nombre.trim()
        val d = descripcion.trim()
        if (n.length < 2) {
            onError("Escribe el nombre del negocio (mínimo 2 caracteres).")
            return
        }
        if (d.length < 3) {
            onError("Escribe una descripción (mínimo 3 caracteres).")
            return
        }
        if (guardandoNegocio) return
        guardandoNegocio = true
        onError(null)
        viewModelScope.launch {
            runCatching {
                catalogo.registrarNegocio(n, tipo, d, direccion, horario, contacto)
            }
                .onSuccess { nuevo ->
                    misNegociosLista.add(0, nuevo)
                    mensaje = "Negocio enviado a revisión. Estado: ${nuevo.estado}."
                    onExito()
                }
                .onFailure { onError(auth.mensajeDeError(it)) }
            guardandoNegocio = false
        }
    }

    fun editarNegocio(
        id: Int,
        nombre: String,
        tipo: String,
        descripcion: String,
        direccion: String,
        horario: String,
        contacto: String,
        onError: (String?) -> Unit,
        onExito: () -> Unit,
    ) {
        val n = nombre.trim()
        val d = descripcion.trim()
        if (n.length < 2) {
            onError("Escribe el nombre del negocio (mínimo 2 caracteres).")
            return
        }
        if (d.length < 3) {
            onError("Escribe una descripción (mínimo 3 caracteres).")
            return
        }
        if (guardandoNegocio) return
        guardandoNegocio = true
        onError(null)
        viewModelScope.launch {
            runCatching {
                catalogo.editarNegocio(id, n, tipo, d, direccion, horario, contacto)
            }
                .onSuccess { actualizado ->
                    val idx = misNegociosLista.indexOfFirst { it.id == id }
                    if (idx >= 0) misNegociosLista[idx] = actualizado
                    mensaje = "Cambios guardados. Estado: ${actualizado.estado}."
                    onExito()
                }
                .onFailure { onError(auth.mensajeDeError(it)) }
            guardandoNegocio = false
        }
    }

    fun aprobar(id: Int) {
        val idx = lugares.indexOfFirst { it.id == id }
        if (idx >= 0) lugares[idx] = lugares[idx].copy(estado = "publicado")
        mensaje = "Negocio publicado."
    }

    fun ocultar(id: Int) {
        val idx = resenas.indexOfFirst { it.id == id }
        if (idx >= 0) resenas[idx] = resenas[idx].copy(estado = "oculto")
        mensaje = "Reseña oculta."
    }
}
