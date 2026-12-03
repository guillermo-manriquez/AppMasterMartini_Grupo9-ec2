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

enum class PasoRecuperacion { CORREO, CODIGO, LISTO }

data class RecuperarClaveUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.CORREO,
    val correo: String = "",
    val enviando: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val error: String? = null,
    val mensaje: String? = null
)

class RecuperarClaveViewModel(
    private val repository: UsuarioRepository = UsuarioRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarClaveUiState())
    val uiState: StateFlow<RecuperarClaveUiState> = _uiState.asStateFlow()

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

    fun volverAlCorreo() {
        _uiState.update { it.copy(paso = PasoRecuperacion.CORREO, errores = emptyMap(), error = null, mensaje = null) }
    }
}
