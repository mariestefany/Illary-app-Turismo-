package com.illary.app.ui.screens.detalle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illary.app.data.repository.LugaresRepository
import com.illary.app.domain.model.Lugar
import com.illary.app.domain.model.UiState
import com.illary.app.ui.components.ErrorView
import com.illary.app.ui.components.LoadingView
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetalleViewModel @Inject constructor(
    private val repository: LugaresRepository,
) : ViewModel() {
    var state by mutableStateOf<UiState<Lugar>>(UiState.Loading)
        private set

    fun cargar(lugarId: Int) {
        viewModelScope.launch {
            state = UiState.Loading
            repository.detalleLugar(lugarId)
                .onSuccess { state = UiState.Success(it) }
                .onFailure { state = UiState.Error(it.message ?: "Error al cargar el detalle.") }
        }
    }
}

@Composable
fun DetalleScreen(
    lugarId: Int,
    onOpenHistoria: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: DetalleViewModel = hiltViewModel(),
) {
    LaunchedEffect(lugarId) { viewModel.cargar(lugarId) }

    when (val current = viewModel.state) {
        is UiState.Loading -> LoadingView()
        is UiState.Empty -> ErrorView("Lugar no encontrado.", onRetry = { viewModel.cargar(lugarId) })
        is UiState.Error -> ErrorView(current.message, onRetry = { viewModel.cargar(lugarId) })
        is UiState.Success -> {
            val lugar = current.data
            Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Text(lugar.nombre, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "${lugar.tipo.uppercase()} · ★ ${"%.1f".format(lugar.promedioPuntaje)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(lugar.descripcion, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Dirección: ${lugar.direccion}", style = MaterialTheme.typography.bodyMedium)
                if (lugar.horario.isNotBlank()) {
                    Text("Horario: ${lugar.horario}", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { onOpenHistoria(lugar.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Leer historia por capítulos")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver")
                }
            }
        }
    }
}
