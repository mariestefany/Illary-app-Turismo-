package com.illary.app.prototipo.ui.screens.mapa

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Ruta

/** Mapa de Google con ubicación GPS y cálculo de la ruta óptima. */
@Composable
fun MapaScreen(
    lugares: List<Lugar>,
    ruta: Ruta?,
    onQuitarRuta: () -> Unit,
    onVerDetalle: (Int) -> Unit,
    vm: MapaViewModel = viewModel(),
) {
    val context = LocalContext.current
    val publicados = lugares.filter { it.estado == "publicado" }
    val elegidos = vm.seleccion.mapNotNull { id -> publicados.firstOrNull { it.id == id } }
    var ultimo by remember { mutableStateOf<Int?>(null) }

    val permisos = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )
    var conPermiso by remember {
        mutableStateOf(permisos.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        })
    }
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuesta -> conPermiso = respuesta.values.any { it } }

    LaunchedEffect(Unit) { if (!conPermiso) pedirPermiso.launch(permisos) }
    LaunchedEffect(ruta?.id) { ruta?.let { vm.usar(it.lugarIds) } }

    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-15.8402, -70.0281), 13f)
    }

    Column(Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            cameraPositionState = camara,
            properties = MapProperties(isMyLocationEnabled = conPermiso),
        ) {
            publicados.forEach { lugar ->
                key(lugar.id) {
                    val orden = vm.seleccion.indexOf(lugar.id)
                    Marker(
                        state = rememberUpdatedMarkerState(LatLng(lugar.lat, lugar.lon)),
                        title = lugar.nombre,
                        icon = BitmapDescriptorFactory.defaultMarker(
                            if (orden >= 0) BitmapDescriptorFactory.HUE_VIOLET
                            else BitmapDescriptorFactory.HUE_RED
                        ),
                        onClick = {
                            vm.alternar(lugar.id)
                            ultimo = lugar.id
                            false
                        },
                    )
                }
            }
            vm.ruta?.let {
                Polyline(points = it.puntos, color = MaterialTheme.colorScheme.primary, width = 12f)
            }
        }

        Column(Modifier.padding(16.dp)) {
            Text(
                if (elegidos.isEmpty()) "Toca los lugares que quieres visitar."
                else elegidos.joinToString(" · ") { it.nombre }
            )
            vm.ruta?.let { Text("Distancia: %.1f km · %d min en auto".format(it.km, it.minutos)) }
            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    vm.usar(emptyList())
                    onQuitarRuta()
                }) { Text("Limpiar") }
                Button(
                    enabled = !vm.cargando,
                    onClick = { vm.calcular(elegidos.map { LatLng(it.lat, it.lon) }) },
                ) { Text(if (vm.cargando) "Calculando…" else "Ruta óptima") }
            }
            publicados.firstOrNull { it.id == ultimo }?.let {
                TextButton(onClick = { onVerDetalle(it.id) }) { Text("Ver detalle de ${it.nombre}") }
            }
        }
    }
}
