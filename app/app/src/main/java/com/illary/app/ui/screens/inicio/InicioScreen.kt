package com.illary.app.ui.screens.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.illary.app.domain.model.UiState
import com.illary.app.ui.components.EmptyView
import com.illary.app.ui.components.ErrorView
import com.illary.app.ui.components.LoadingView
import com.illary.app.ui.components.LugarCard
import com.illary.app.ui.theme.Crema
import com.illary.app.ui.theme.DoradoSol
import com.illary.app.ui.theme.RosaPalo

private val TIPOS_LUGAR = listOf(
    null to "Todos",
    "atractivo" to "Atractivos",
    "restaurante" to "Restaurantes",
    "hospedaje" to "Hospedaje",
    "transporte" to "Transporte",
)

@Composable
fun InicioScreen(
    onLugarClick: (Int) -> Unit,
    viewModel: InicioViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val selectedTipo by viewModel.selectedTipo.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RosaPalo.copy(alpha = 0.45f), DoradoSol.copy(alpha = 0.25f), Crema)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column {
                Text("Illari · Puno", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Cada amanecer, un lugar nuevo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar atractivos o negocios...") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    trailingIcon = {
                        IconButton(onClick = viewModel::cargarLugares) {
                            Icon(Icons.Rounded.Search, contentDescription = "Buscar")
                        }
                    },
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(TIPOS_LUGAR) { (tipo, label) ->
                FilterChip(
                    selected = selectedTipo == tipo,
                    onClick = { viewModel.onTipoSelected(tipo) },
                    label = { Text(label) },
                )
            }
        }

        when (val state = uiState) {
            is UiState.Loading -> LoadingView()
            is UiState.Empty -> EmptyView("No se encontraron lugares con ese filtro.")
            is UiState.Error -> ErrorView(message = state.message, onRetry = viewModel::cargarLugares)
            is UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.data, key = { it.id }) { lugar ->
                        LugarCard(lugar = lugar, onClick = { onLugarClick(lugar.id) })
                    }
                }
            }
        }
    }
}
