package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.data.remote.dto.PostreDto
import com.example.appmastermartini_grupo9.repository.PostresRepository
import com.example.appmastermartini_grupo9.repository.PostresRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostresUiState(
    val cargando: Boolean = false,
    val postres: List<PostreDto> = emptyList(),
    val busqueda: String = "",
    val error: String? = null,
    val detalle: PostreDto? = null,
    val cargandoDetalle: Boolean = false
) {
    /** Lista filtrada por el texto del buscador (sin distinguir mayúsculas). */
    val postresFiltrados: List<PostreDto>
        get() = if (busqueda.isBlank()) postres
        else postres.filter { it.strMeal.contains(busqueda.trim(), ignoreCase = true) }
}

/**
 * ViewModel de la API externa TheMealDB ("Postres del mundo").
 */
class PostresViewModel(
    private val repository: PostresRepository = PostresRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostresUiState())
    val uiState: StateFlow<PostresUiState> = _uiState.asStateFlow()

    fun cargarPostres() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.obtenerPostres()
                .onSuccess { lista -> _uiState.update { it.copy(cargando = false, postres = lista) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun onBusquedaChange(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
    }

    fun verDetalle(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoDetalle = true) }
            repository.obtenerDetalle(id)
                .onSuccess { postre -> _uiState.update { it.copy(cargandoDetalle = false, detalle = postre) } }
                .onFailure { e -> _uiState.update { it.copy(cargandoDetalle = false, error = e.message) } }
        }
    }

    fun cerrarDetalle() {
        _uiState.update { it.copy(detalle = null) }
    }
}
