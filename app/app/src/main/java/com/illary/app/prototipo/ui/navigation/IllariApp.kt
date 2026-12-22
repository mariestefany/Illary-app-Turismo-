package com.illary.app.prototipo.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.illary.app.prototipo.model.Rol
import com.illary.app.prototipo.ui.IllariViewModel
import com.illary.app.prototipo.ui.screens.admin.AdminScreen
import com.illary.app.prototipo.ui.screens.auth.BienvenidaScreen
import com.illary.app.prototipo.ui.screens.auth.LoginScreen
import com.illary.app.prototipo.ui.screens.auth.PedirScreen
import com.illary.app.prototipo.ui.screens.auth.RegistroScreen
import com.illary.app.prototipo.ui.screens.detalle.DetalleScreen
import com.illary.app.prototipo.ui.screens.historia.HistoriaScreen
import com.illary.app.prototipo.ui.screens.inicio.InicioScreen
import com.illary.app.prototipo.ui.screens.itinerario.ItinerarioScreen
import com.illary.app.prototipo.ui.screens.mapa.MapaScreen
import com.illary.app.prototipo.ui.screens.negocio.NegocioScreen
import com.illary.app.prototipo.ui.screens.perfil.PerfilScreen
import com.illary.app.prototipo.ui.screens.reservar.MisReservasScreen
import com.illary.app.prototipo.ui.screens.reservar.ReservarScreen
import com.illary.app.prototipo.ui.screens.resenas.ResenaScreen
import com.illary.app.prototipo.ui.screens.rutas.RutaDetalleScreen
import com.illary.app.prototipo.ui.screens.rutas.RutasScreen
import kotlinx.coroutines.delay

/** Raíz de la app. Llámala dentro de tu tema desde MainActivity. */
@Composable
fun IllariApp(vm: IllariViewModel = viewModel()) {
    val vista = vm.vista
    val sinBarra = vista is Destino.Bienvenida || vista is Destino.Registro || vista is Destino.Login

    BackHandler(enabled = vista != null && vista !is Destino.Bienvenida) { vm.volver() }

    Scaffold(
        bottomBar = { if (!sinBarra) BarraInferior(vm) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Contenido(vm)

            vm.mensaje?.let { texto ->
                LaunchedEffect(texto) {
                    delay(2600)
                    vm.mensaje = null
                }
                Aviso(texto, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

@Composable
private fun BarraInferior(vm: IllariViewModel) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        vm.pestanas.forEach { pestana ->
            NavigationBarItem(
                selected = vm.vista == null && vm.tab == pestana,
                onClick = { vm.irTab(pestana) },
                icon = { Text(pestana.icono) },
                label = { Text(pestana.etiqueta) },
            )
        }
    }
}

@Composable
private fun Aviso(texto: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.padding(16.dp),
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 4.dp,
        color = MaterialTheme.colorScheme.inverseSurface,
    ) {
        Text(
            text = texto,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            color = MaterialTheme.colorScheme.inverseOnSurface,
        )
    }
}

@Composable
private fun Contenido(vm: IllariViewModel) {
    when (val destino = vm.vista) {
        null -> ContenidoTab(vm)

        Destino.Bienvenida -> BienvenidaScreen(
            onCrear = { vm.abrir(Destino.Registro) },
            onIngresar = { vm.abrir(Destino.Login) },
            onExplorar = vm::explorar,
        )

        Destino.Pedir -> PedirScreen(
            onCrear = { vm.abrir(Destino.Registro) },
            onIngresar = { vm.abrir(Destino.Login) },
            onAhoraNo = vm::explorar,
        )

        Destino.Registro -> RegistroScreen(
            onVolver = { vm.abrir(Destino.Bienvenida) },
            onIrALogin = { vm.abrir(Destino.Login) },
            cargando = vm.autenticadoCargando,
            onRegistrar = vm::registrar,
        )

        Destino.Login -> LoginScreen(
            onVolver = { vm.abrir(Destino.Bienvenida) },
            onIrARegistro = { vm.abrir(Destino.Registro) },
            cargando = vm.autenticadoCargando,
            onEntrar = vm::entrar,
        )

        is Destino.Detalle -> vm.lugar(destino.id)?.let { lugar ->
            DetalleScreen(
                lugar = lugar,
                resenas = vm.resenas.filter { it.lugarId == lugar.id },
                promedio = vm.promedio(lugar.id),
                tieneHistoria = vm.tieneHistoria(lugar.id),
                esFavorito = vm.esFavorito(lugar.id),
                estaAutenticado = vm.usuario != null,
                cargandoResenas = vm.cargandoResenas,
                enviandoResena = vm.enviandoResena,
                errorResenas = vm.errorResenas,
                onVolver = vm::volver,
                onToggleFavorito = { vm.alternarFavorito(lugar.id) },
                onHistoria = { vm.abrir(Destino.Historia(lugar.id)) },
                onReservar = { vm.reservar(lugar.id) },
                onItinerario = { vm.agregarParada(lugar.id) },
                onReintentarResenas = { vm.cargarResenasLugar(lugar.id) },
                onPublicarResena = { puntaje, comentario, onError, onExito ->
                    vm.publicarResenaEnApi(lugar.id, puntaje, comentario, onError, onExito)
                },
                onEscribirResena = { vm.escribirResena(lugar.id) },
            )
        }

        is Destino.Reservar -> vm.lugar(destino.id)?.let { lugar ->
            ReservarScreen(
                lugar = lugar,
                onVolver = { vm.abrir(Destino.Detalle(lugar.id)) },
                onEnviar = { fecha, personas, nota -> vm.enviarReserva(lugar.id, fecha, personas, nota) },
            )
        }

        is Destino.Resena -> vm.lugar(destino.id)?.let { lugar ->
            ResenaScreen(
                lugar = lugar,
                onVolver = { vm.abrir(Destino.Detalle(lugar.id)) },
                onPublicar = { puntaje, comentario -> vm.publicarResena(lugar.id, puntaje, comentario) },
            )
        }

        is Destino.Historia -> vm.lugar(destino.id)?.let { lugar ->
            HistoriaScreen(
                lugar = lugar,
                capitulos = vm.capitulos(lugar.id),
                onVolver = { vm.abrir(Destino.Detalle(lugar.id)) },
                onTerminar = { vm.terminarHistoria(lugar.id) },
            )
        }

        is Destino.RutaDetalle -> vm.ruta(destino.id)?.let { ruta ->
            RutaDetalleScreen(
                ruta = ruta,
                lugares = vm.lugares,
                tieneHistoria = vm::tieneHistoria,
                onVolver = vm::volver,
                onLugar = { vm.abrir(Destino.Detalle(it)) },
                onVerEnMapa = { vm.verRutaEnMapa(ruta.id) },
                onUsar = { vm.usarRuta(ruta.id) },
            )
        }
    }
}

@Composable
private fun ContenidoTab(vm: IllariViewModel) {
    val usuario = vm.usuario
    val tab = vm.tab

    if (usuario == null && tab in setOf(Tab.PERFIL, Tab.ITINERARIO, Tab.RESERVAS)) {
        PedirScreen(
            onCrear = { vm.abrir(Destino.Registro) },
            onIngresar = { vm.abrir(Destino.Login) },
            onAhoraNo = vm::explorar,
        )
        return
    }

    when (tab) {
        Tab.INICIO -> InicioScreen(
            lugares = vm.lugares,
            rutas = vm.rutas,
            consulta = vm.consultaInicio,
            tipo = vm.tipoInicio,
            cargando = vm.cargandoLugares,
            cargandoMas = vm.cargandoMasLugares,
            hayMas = vm.hayMasLugares,
            error = vm.errorLugares,
            onConsultaChange = vm::cambiarConsultaInicio,
            onTipoChange = vm::cambiarTipoInicio,
            onReintentar = vm::reintentarLugares,
            onCargarMas = vm::cargarMasLugares,
            promedio = vm::promedio,
            tieneHistoria = vm::tieneHistoria,
            onLugar = { vm.abrir(Destino.Detalle(it)) },
            onRuta = { vm.abrir(Destino.RutaDetalle(it)) },
        )

        Tab.MAPA -> MapaScreen(
            lugares = vm.lugares,
            ruta = vm.rutaMapa,
            onQuitarRuta = vm::quitarRutaDelMapa,
            onVerDetalle = { vm.abrir(Destino.Detalle(it)) },
        )

        Tab.RUTAS -> RutasScreen(
            rutas = vm.rutas,
            onRuta = { vm.abrir(Destino.RutaDetalle(it)) },
        )

        Tab.ITINERARIO -> ItinerarioScreen(
            itinerarios = vm.itinerarios,
            itinerarioActivo = vm.itinerarioActivo(),
            lugares = vm.lugares,
            cargando = vm.cargandoItinerarios,
            error = vm.errorItinerarios,
            onReintentar = vm::cargarItinerarios,
            onSeleccionar = vm::seleccionarItinerario,
            onCrear = vm::crearItinerario,
            onEliminar = vm::eliminarItinerario,
            onSubir = { vm.mover(it, -1) },
            onBajar = { vm.mover(it, 1) },
            onQuitar = vm::quitarParada,
        )

        Tab.RESERVAS -> MisReservasScreen(
            reservas = vm.reservasVisibles(),
            lugares = vm.lugares,
            esResponsable = vm.rol == Rol.RESPONSABLE,
            onEstado = vm::cambiarEstado,
        )

        Tab.PERFIL -> usuario?.let {
            PerfilScreen(
                usuario = it,
                favoritos = vm.favoritosLugares,
                cargandoFavoritos = vm.cargandoFavoritos,
                onLugar = { id -> vm.abrir(Destino.Detalle(id)) },
                onQuitarFavorito = vm::alternarFavorito,
                onMisReservas = { vm.irTab(Tab.RESERVAS) },
                onMiNegocio = { vm.irTab(Tab.NEGOCIO) },
                onAdmin = { vm.irTab(Tab.ADMIN) },
                onSalir = vm::salir,
            )
        }

        Tab.NEGOCIO -> NegocioScreen(
            misNegocios = vm.misNegocios(),
            cargando = vm.cargandoNegocios,
            guardando = vm.guardandoNegocio,
            errorCarga = vm.errorNegocios,
            onReintentar = vm::cargarMisNegocios,
            onCrear = vm::crearNegocio,
            onEditar = vm::editarNegocio,
        )

        Tab.ADMIN -> AdminScreen(
            lugares = vm.lugares,
            resenas = vm.resenas,
            onAprobar = vm::aprobar,
            onOcultar = vm::ocultar,
        )
    }
}
