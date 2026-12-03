package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appmastermartini_grupo9.model.UsuarioErrores
import com.example.appmastermartini_grupo9.model.UsuarioUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UsuarioViewModel : ViewModel() {

    private val _estado = MutableStateFlow(UsuarioUiState())
    val estado: StateFlow<UsuarioUiState> = _estado.asStateFlow()

    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(nombre = valor, errores = it.errores.copy(nombre = null))
        }
    }

    fun onHandleChange(valor: String) {
        val limpio = valor.trim().removePrefix("@").replace(" ", "").lowercase()
        _estado.update {
            it.copy(handle = limpio, errores = it.errores.copy(handle = null))
        }
    }

    fun onCorreoChange(valor: String) {
        _estado.update {
            it.copy(correo = valor, errores = it.errores.copy(correo = null))
        }
    }

    fun onClaveChange(valor: String) {
        _estado.update {
            it.copy(clave = valor, errores = it.errores.copy(clave = null))
        }
    }

    fun onConfirmarClaveChange(valor: String) {
        _estado.update {
            it.copy(confirmarClave = valor)
        }
    }

    fun onTelefonoChange(valor: String) {
        _estado.update {
            it.copy(telefono = valor)
        }
    }

    fun onDireccionChange(valor: String) {
        _estado.update {
            it.copy(direccion = valor, errores = it.errores.copy(direccion = null))
        }
    }

    fun onRutChange(valor: String) {
        _estado.update { it.copy(rut = valor) }
    }

    fun onAceptarTerminosChange(valor: Boolean) {
        _estado.update {
            it.copy(aceptaTerminos = valor)
        }
    }

    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value

        val errores = UsuarioErrores(
            nombre = if (estadoActual.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!estadoActual.correo.contains("@")) "Correo inválido" else null,
            clave = if (estadoActual.clave.length < 6) "Debe tener al menos 6 caracteres" else null,
            direccion = if (estadoActual.direccion.isBlank()) "Campo obligatorio" else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.direccion
        ).isNotEmpty() || !estadoActual.aceptaTerminos

        _estado.update { it.copy(errores = errores) }

        return !hayErrores
    }
}
