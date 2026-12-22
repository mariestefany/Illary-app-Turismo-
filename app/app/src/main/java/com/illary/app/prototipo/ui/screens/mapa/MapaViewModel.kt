package com.illary.app.prototipo.ui.screens.mapa

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.illary.app.data.RutaOptima
import com.illary.app.data.RutaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class MapaViewModel @Inject constructor(
    private val repositorio: RutaRepository,
) : ViewModel() {

    var seleccion by mutableStateOf<List<Int>>(emptyList())
        private set
    var ruta by mutableStateOf<RutaOptima?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var calculo: Job? = null

    fun alternar(id: Int) = usar(if (id in seleccion) seleccion - id else seleccion + id)

    fun usar(ids: List<Int>) {
        calculo?.cancel()
        cargando = false
        seleccion = ids
        ruta = null
        error = null
    }

    fun calcular(puntos: List<LatLng>) {
        if (puntos.size < 2) {
            error = "Toca al menos 2 lugares del mapa."
            return
        }
        cargando = true
        error = null
        calculo = viewModelScope.launch {
            try {
                ruta = repositorio.rutaOptima(puntos)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "No se pudo calcular la ruta: ${e.localizedMessage}"
            }
            cargando = false
        }
    }
}
