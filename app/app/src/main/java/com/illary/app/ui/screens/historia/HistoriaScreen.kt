package com.illary.app.ui.screens.historia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illary.app.data.repository.LugaresRepository
import com.illary.app.domain.model.Capitulo
import com.illary.app.domain.model.UiState
import com.illary.app.ui.components.EmptyView
import com.illary.app.ui.components.ErrorView
import com.illary.app.ui.components.LoadingView
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoriaViewModel @Inject constructor(
    private val repository: LugaresRepository,
) : ViewModel() {
    var state by mutableStateOf<UiState<List<Capitulo>>>(UiState.Loading)
        private set

    fun cargar(lugarId: Int) {
        viewModelScope.launch {
            state = UiState.Loading
            repository.capitulosLugar(lugarId)
                .onSuccess { state = if (it.isEmpty()) UiState.Empty else UiState.Success(it) }
                .onFailure { state = UiState.Error(it.message ?: "Error al cargar la historia.") }
        }
    }
}

@Composable
fun HistoriaScreen(
    lugarId: Int,
    onBack: () -> Unit,
    viewModel: HistoriaViewModel = hiltViewModel(),
) {
    LaunchedEffect(lugarId) { viewModel.cargar(lugarId) }
    var currentIndex by remember { mutableIntStateOf(0) }

    when (val current = viewModel.state) {
        is UiState.Loading -> LoadingView()
        is UiState.Empty -> EmptyView("Este lugar aún no tiene capítulos de historia.")
        is UiState.Error -> ErrorView(current.message, onRetry = { viewModel.cargar(lugarId) })
        is UiState.Success -> {
            val capitulos = current.data
            val capitulo = capitulos[currentIndex.coerceIn(0, capitulos.lastIndex)]
            Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / capitulos.size },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Capítulo ${capitulo.orden} de ${capitulos.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(capitulo.titulo, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Text(capitulo.texto, style = MaterialTheme.typography.bodyMedium)
                if (capitulo.consejoGuia.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)
                        ),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Consejo del guía", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(capitulo.consejoGuia, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex-- else onBack() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (currentIndex > 0) "Anterior" else "Cerrar")
                    }
                    Button(
                        onClick = {
                            if (currentIndex < capitulos.lastIndex) currentIndex++ else onBack()
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (currentIndex < capitulos.lastIndex) "Siguiente" else "Finalizar")
                    }
                }
            }
        }
    }
}
