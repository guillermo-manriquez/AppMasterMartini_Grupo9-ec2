package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.model.ValidadorAuth
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import com.example.appmastermartini_grupo9.repository.UsuarioRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Pasos del flujo: pedir correo -> ingresar código y nueva clave -> listo. */
enum class PasoRecuperacion { CORREO, CODIGO, LISTO }

data class RecuperarClaveUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.CORREO,
    val correo: String = "",
    val enviando: Boolean = false,
    val errores: Map<String, String> = emptyMap(), // por campo, desde ValidadorAuth
    val error: String? = null,                    // del servidor o de conexión
    val mensaje: String? = null                   // informativo (ej. "se generó un código")
)

/**
 * Recuperación de contraseña con ms-usuarios (M09).
 * 1) POST /api/usuarios/recuperar genera un código de 6 dígitos (se imprime en la consola del servidor).
 * 2) POST /api/usuarios/restablecer cambia la clave con ese código.
 */
class RecuperarClaveViewModel(
    private val repository: UsuarioRepository = UsuarioRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarClaveUiState())
    val uiState: StateFlow<RecuperarClaveUiState> = _uiState.asStateFlow()

    /** Abre el flujo desde el login, con el correo que el usuario ya hubiera escrito. */
    fun iniciar(correo: String = "") {
        _uiState.value = RecuperarClaveUiState(correo = correo.trim())
    }

    fun solicitarCodigo(correo: String) {
        val errores = ValidadorAuth.validarCorreoRecuperacion(correo)
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(errores = errores, error = null) }
            return
        }
        val correoLimpio = correo.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true, errores = emptyMap(), error = null, mensaje = null) }
            repository.solicitarRecuperacion(correoLimpio)
                .onSuccess { mensaje ->
                    _uiState.update {
                        it.copy(enviando = false, paso = PasoRecuperacion.CODIGO, correo = correoLimpio, mensaje = mensaje)
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(enviando = false, error = e.message) } }
        }
    }

    /** Pide otro código para el mismo correo (el anterior deja de servir). */
    fun reenviarCodigo() {
        solicitarCodigo(_uiState.value.correo)
    }

    fun restablecer(codigo: String, nuevaClave: String, confirmacion: String) {
        val errores = ValidadorAuth.validarRestablecer(codigo, nuevaClave, confirmacion)
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(errores = errores, error = null) }
            return
        }
        val correo = _uiState.value.correo
        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true, errores = emptyMap(), error = null, mensaje = null) }
            repository.restablecerClave(correo, codigo.trim(), nuevaClave)
                .onSuccess { mensaje ->
                    _uiState.update { it.copy(enviando = false, paso = PasoRecuperacion.LISTO, mensaje = mensaje) }
                }
                .onFailure { e -> _uiState.update { it.copy(enviando = false, error = e.message) } }
        }
    }

    /** "Cambiar correo": vuelve al primer paso. */
    fun volverAlCorreo() {
        _uiState.update { it.copy(paso = PasoRecuperacion.CORREO, errores = emptyMap(), error = null, mensaje = null) }
    }
}
