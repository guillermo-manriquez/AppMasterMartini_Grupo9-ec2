package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import com.example.appmastermartini_grupo9.repository.UsuarioRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdministracionUiState(
    val cargando: Boolean = false,
    val usuarios: List<UsuarioDto> = emptyList(),
    /** Usuario cuyo rol se está cambiando (para mostrar el progreso en su fila). */
    val cambiandoId: Long? = null,
    val error: String? = null,
    val mensaje: String? = null
)

/**
 * Panel de administración (solo ADMIN): lista las cuentas de ms-usuarios y cambia su rol
 * con PUT /api/usuarios/{id}/rol. El servidor decide en última instancia (403 si quien pide no es admin).
 */
class AdministracionViewModel(
    private val repository: UsuarioRepository = UsuarioRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdministracionUiState())
    val uiState: StateFlow<AdministracionUiState> = _uiState.asStateFlow()

    fun cargarUsuarios() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.listarUsuarios()
                .onSuccess { lista -> _uiState.update { it.copy(cargando = false, usuarios = lista.sortedBy { u -> u.id }) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    /**
     * Cambia el rol de [usuarioId]. [solicitanteId] es el id del admin con sesión (cabecera X-Usuario-Id)
     * y [rolSolicitante] su rol: si no puede cambiar roles ni siquiera se llama al servidor.
     */
    fun cambiarRol(usuarioId: Long, nuevoRol: Rol, solicitanteId: Long?, rolSolicitante: Rol) {
        if (!rolSolicitante.puedeCambiarRoles || solicitanteId == null) {
            _uiState.update { it.copy(mensaje = "Solo un administrador con sesión puede cambiar roles") }
            return
        }
        if (nuevoRol !in Rol.asignables) return
        viewModelScope.launch {
            _uiState.update { it.copy(cambiandoId = usuarioId) }
            repository.cambiarRol(usuarioId, nuevoRol, solicitanteId)
                .onSuccess { actualizado ->
                    _uiState.update { estado ->
                        estado.copy(
                            cambiandoId = null,
                            usuarios = estado.usuarios.map { if (it.id == actualizado.id) actualizado else it },
                            mensaje = "${actualizado.nombre} ahora es ${Rol.desdeTexto(actualizado.rol).etiqueta}"
                        )
                    }
                }
                // 403, 404, 409...: el mensaje viene del servidor (GlobalExceptionHandler de ms-usuarios)
                .onFailure { e -> _uiState.update { it.copy(cambiandoId = null, mensaje = e.message) } }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
