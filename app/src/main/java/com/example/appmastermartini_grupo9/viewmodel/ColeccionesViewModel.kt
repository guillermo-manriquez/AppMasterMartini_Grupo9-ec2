package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appmastermartini_grupo9.model.CarpetaRecetas
import com.example.appmastermartini_grupo9.repository.ColeccionesRepository
import com.example.appmastermartini_grupo9.repository.ColeccionesRepositoryLocal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ColeccionesUiState(
    val recetasGuardadasIds: Set<Int> = emptySet(),
    val carpetas: List<CarpetaRecetas> = emptyList()
)

/**
 * Colecciones del usuario: recetas guardadas (Descubre, Perfil, Perfil de creador)
 * y carpetas personalizadas de recetas.
 */
class ColeccionesViewModel(
    repository: ColeccionesRepository = ColeccionesRepositoryLocal()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ColeccionesUiState(
            recetasGuardadasIds = repository.obtenerGuardadasIniciales(),
            carpetas = repository.obtenerCarpetasIniciales()
        )
    )
    val uiState: StateFlow<ColeccionesUiState> = _uiState.asStateFlow()

    fun toggleGuardarReceta(recetaId: Int) {
        _uiState.update { estado ->
            val actual = estado.recetasGuardadasIds
            estado.copy(recetasGuardadasIds = if (recetaId in actual) actual - recetaId else actual + recetaId)
        }
    }

    fun crearCarpeta(
        nombre: String,
        esPrivada: Boolean = false,
        esGrupo: Boolean = false,
        recetasInicialesIds: List<Int> = emptyList()
    ) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) return
        _uiState.update { estado ->
            val nuevaCarpeta = CarpetaRecetas(
                id = (estado.carpetas.maxOfOrNull { it.id } ?: 10) + 1,
                nombre = nombreLimpio,
                recetasOficialesIds = recetasInicialesIds,
                esPrivada = esPrivada,
                esGrupo = esGrupo,
                actualizadoHace = "Ahora"
            )
            // Las recetas de una carpeta nueva quedan también como guardadas
            estado.copy(
                carpetas = listOf(nuevaCarpeta) + estado.carpetas,
                recetasGuardadasIds = estado.recetasGuardadasIds + recetasInicialesIds
            )
        }
    }

    fun toggleRecetaEnCarpeta(carpetaId: Int, recetaId: Int) {
        _uiState.update { estado ->
            estado.copy(carpetas = estado.carpetas.map { carpeta ->
                if (carpeta.id == carpetaId) {
                    val ids = carpeta.recetasOficialesIds
                    carpeta.copy(
                        recetasOficialesIds = if (recetaId in ids) ids - recetaId else ids + recetaId,
                        actualizadoHace = "Ahora"
                    )
                } else {
                    carpeta
                }
            })
        }
    }

    fun eliminarCarpeta(carpetaId: Int) {
        _uiState.update { estado -> estado.copy(carpetas = estado.carpetas.filterNot { it.id == carpetaId }) }
    }

    /** Quita una receta de guardadas y de todas las carpetas (p. ej. al eliminar una receta propia). */
    fun olvidarReceta(recetaId: Int) {
        _uiState.update { estado ->
            estado.copy(
                recetasGuardadasIds = estado.recetasGuardadasIds - recetaId,
                carpetas = estado.carpetas.map { it.copy(recetasOficialesIds = it.recetasOficialesIds - recetaId) }
            )
        }
    }
}
