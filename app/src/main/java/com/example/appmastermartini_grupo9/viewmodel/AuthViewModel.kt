package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioRequest
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import com.example.appmastermartini_grupo9.repository.UsuarioRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val cargando: Boolean = false,
    val usuarioAutenticado: UsuarioDto? = null, // se llena tras login/registro exitoso
    val error: String? = null,
    val mensaje: String? = null,
    val cuentaEliminada: Boolean = false
)

/**
 * ViewModel de autenticación y cuenta, conectado al microservicio ms-usuarios.
 * Login (POST /login), registro (POST), edición (PUT) y eliminación (DELETE).
 */
class AuthViewModel(
    private val repository: UsuarioRepository = UsuarioRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(correo: String, clave: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.login(correo, clave)
                .onSuccess { usuario -> _uiState.update { it.copy(cargando = false, usuarioAutenticado = usuario) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun registrar(
        nombre: String,
        correo: String,
        clave: String,
        telefono: String,
        rut: String,
        tipoNegocio: String
    ) {
        val request = UsuarioRequest(
            nombre = nombre.trim(),
            handle = null, // el servidor genera un @handle único a partir del nombre
            correo = correo.trim(),
            clave = clave,
            telefono = telefono,
            rut = rut,
            tipoNegocio = tipoNegocio,
            tamanoNegocio = "Micro",
            intereses = tipoNegocio
        )
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.registrar(request)
                .onSuccess { usuario -> _uiState.update { it.copy(cargando = false, usuarioAutenticado = usuario) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    /** PUT: actualiza nombre, correo, teléfono y tipo de negocio. La clave no se cambia (va null). */
    fun actualizarCuenta(id: Long, nombre: String, correo: String, telefono: String, tipoNegocio: String) {
        val request = UsuarioRequest(
            nombre = nombre.trim(),
            correo = correo.trim(),
            telefono = telefono.trim().ifBlank { null },
            tipoNegocio = tipoNegocio.trim().ifBlank { null }
        )
        viewModelScope.launch {
            repository.actualizar(id, request)
                .onSuccess { usuario ->
                    _uiState.update { it.copy(usuarioAutenticado = usuario, mensaje = "Datos guardados en el servidor") }
                }
                .onFailure { e -> _uiState.update { it.copy(mensaje = e.message) } }
        }
    }

    /** DELETE: borra el perfil del usuario en la base de datos. */
    fun eliminarCuenta(id: Long) {
        viewModelScope.launch {
            repository.eliminar(id)
                .onSuccess {
                    _uiState.update { it.copy(usuarioAutenticado = null, cuentaEliminada = true, mensaje = "Cuenta eliminada") }
                }
                .onFailure { e -> _uiState.update { it.copy(mensaje = e.message) } }
        }
    }

    /** La UI llama esto después de navegar al Home, para no repetir la navegación. */
    fun autenticacionProcesada() {
        _uiState.update { it.copy(usuarioAutenticado = null) }
    }

    fun errorMostrado() {
        _uiState.update { it.copy(error = null) }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
