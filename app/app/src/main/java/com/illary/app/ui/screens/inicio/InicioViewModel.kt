package com.illary.app.ui.screens.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illary.app.data.repository.LugaresRepository
import com.illary.app.domain.model.Lugar
import com.illary.app.domain.model.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val lugaresRepository: LugaresRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Lugar>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Lugar>>> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedTipo = MutableStateFlow<String?>(null)
    val selectedTipo: StateFlow<String?> = _selectedTipo.asStateFlow()

    init {
        cargarLugares()
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onTipoSelected(tipo: String?) {
        _selectedTipo.value = tipo
        cargarLugares()
    }

    fun cargarLugares() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val q = _query.value.trim().ifEmpty { null }
            lugaresRepository.listarLugares(query = q, tipo = _selectedTipo.value)
                .onSuccess { lista ->
                    _uiState.value = if (lista.isEmpty()) UiState.Empty else UiState.Success(lista)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(
                        error.message ?: "No se pudo conectar con el servidor de Illari."
                    )
                }
        }
    }
}
