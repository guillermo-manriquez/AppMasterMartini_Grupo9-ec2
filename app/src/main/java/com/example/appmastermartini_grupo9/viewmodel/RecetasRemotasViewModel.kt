package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.model.RecetaFormulario
import com.example.appmastermartini_grupo9.model.ValidadorReceta
import com.example.appmastermartini_grupo9.repository.RecetaRepository
import com.example.appmastermartini_grupo9.repository.RecetaRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Todo lo que la pantalla "Recetario Martini" necesita para dibujarse. */
data class RecetasUiState(
    val cargando: Boolean = false,
    val recetas: List<RecetaDto> = emptyList(),
    val categoriaFiltro: String? = null,      // null = todas
    val error: String? = null,                // error al cargar la lista
    val mensaje: String? = null,              // avisos cortos (Snackbar)
    val guardando: Boolean = false,
    val guardadoExitoso: Boolean = false,     // la UI lo usa para cerrar el formulario
    val formulario: RecetaFormulario = RecetaFormulario()
)

/**
 * ViewModel del CRUD de recetas contra el microservicio ms-recetas.
 * La pantalla solo llama funciones y observa [uiState]; nunca habla con Retrofit directamente.
 */
class RecetasRemotasViewModel(
    private val repository: RecetaRepository = RecetaRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecetasUiState())
    val uiState: StateFlow<RecetasUiState> = _uiState.asStateFlow()

    // ------------------------------ LEER (GET) ------------------------------
    fun cargarRecetas() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.obtenerRecetas(_uiState.value.categoriaFiltro)
                .onSuccess { lista -> _uiState.update { it.copy(cargando = false, recetas = lista) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun filtrarPorCategoria(categoria: String?) {
        _uiState.update { it.copy(categoriaFiltro = categoria) }
        cargarRecetas()
    }

    // ------------------------------ FORMULARIO ------------------------------
    fun nuevoFormulario() {
        _uiState.update { it.copy(formulario = RecetaFormulario(), guardadoExitoso = false) }
    }

    fun editarReceta(receta: RecetaDto) {
        _uiState.update { it.copy(formulario = RecetaFormulario.desde(receta), guardadoExitoso = false) }
    }

    /** Actualiza un campo del formulario y borra los errores ya mostrados. */
    fun onFormularioChange(cambio: (RecetaFormulario) -> RecetaFormulario) {
        _uiState.update { it.copy(formulario = cambio(it.formulario).copy(errores = emptyMap())) }
    }

    fun validarFormulario(): Boolean {
        val errores = ValidadorReceta.validar(_uiState.value.formulario)
        _uiState.update { it.copy(formulario = it.formulario.copy(errores = errores)) }
        return errores.isEmpty()
    }

    // --------------------------- CREAR / ACTUALIZAR (POST / PUT) ---------------------------
    fun guardarReceta(autorNombre: String, autorId: Long? = null) {
        if (!validarFormulario()) return
        val form = _uiState.value.formulario
        val request = form.aRequest(autorNombre, autorId)

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            val resultado = if (form.id == null) {
                repository.crearReceta(request)
            } else {
                repository.actualizarReceta(form.id, request)
            }
            resultado
                .onSuccess {
                    val texto = if (form.esEdicion) "Receta actualizada" else "Receta publicada en el servidor"
                    _uiState.update { it.copy(guardando = false, guardadoExitoso = true, mensaje = texto) }
                    cargarRecetas() // refrescamos la lista con lo que quedó en la base de datos
                }
                .onFailure { e ->
                    _uiState.update { it.copy(guardando = false, mensaje = e.message) }
                }
        }
    }

    // ------------------------------ ELIMINAR (DELETE) ------------------------------
    fun eliminarReceta(id: Long) {
        viewModelScope.launch {
            repository.eliminarReceta(id)
                .onSuccess {
                    _uiState.update { estado ->
                        estado.copy(
                            recetas = estado.recetas.filterNot { it.id == id },
                            mensaje = "Receta eliminada"
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(mensaje = e.message) } }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun cierreFormularioProcesado() {
        _uiState.update { it.copy(guardadoExitoso = false) }
    }
}
