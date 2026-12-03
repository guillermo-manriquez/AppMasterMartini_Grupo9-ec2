package com.example.appmastermartini_grupo9.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.data.EstadoDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EstadoViewModel(
    application: Application,
    private val estadoDataStore: EstadoDataStore
) : AndroidViewModel(application) {

    constructor(application: Application) : this(application, EstadoDataStore(application))

    private val _activo = MutableStateFlow<Boolean?>(null)
    val activo: StateFlow<Boolean?> = _activo.asStateFlow()

    private val _mostrarMensaje = MutableStateFlow(false)
    val mostrarMensaje: StateFlow<Boolean> = _mostrarMensaje.asStateFlow()

    private val _sesionIniciada = MutableStateFlow<Boolean?>(null)
    val sesionIniciada: StateFlow<Boolean?> = _sesionIniciada.asStateFlow()

    private val _escalaFuente = MutableStateFlow(1.0f)
    val escalaFuente: StateFlow<Float> = _escalaFuente.asStateFlow()

    private val _onboardingFuenteMostrado = MutableStateFlow<Boolean?>(null)
    val onboardingFuenteMostrado: StateFlow<Boolean?> = _onboardingFuenteMostrado.asStateFlow()

    val usuarioGuardado = estadoDataStore.obtenerUsuarioGuardado()
    val usuarioIdGuardado = estadoDataStore.obtenerUsuarioId()
    val rolGuardado = estadoDataStore.obtenerRol()

    init {
        cargarEstado()
        cargarSesion()
        cargarAccesibilidadFuente()
    }

    fun cargarSesion() {
        viewModelScope.launch {
            estadoDataStore.obtenerSesionIniciada().collect { iniciada ->
                _sesionIniciada.value = iniciada ?: false
            }
        }
    }

    fun guardarSesion(
        iniciada: Boolean,
        nombre: String = "",
        correo: String = "",
        handle: String = "",
        usuarioId: Long? = null,
        rol: String? = null
    ) {
        viewModelScope.launch {
            estadoDataStore.guardarSesion(iniciada, nombre, correo, handle, usuarioId, rol)
            _sesionIniciada.value = iniciada
        }
    }

    fun cargarEstado() {
        viewModelScope.launch {
            estadoDataStore.obtenerEstado().collect { valorGuardado ->
                _activo.value = valorGuardado ?: false
            }
        }
    }

    fun alternarEstado() {
        viewModelScope.launch {
            val nuevoValor = !(_activo.value ?: false)

            estadoDataStore.guardarEstado(nuevoValor)

            _activo.value = nuevoValor

            _mostrarMensaje.value = true

            delay(2000)
            _mostrarMensaje.value = false
        }
    }

    private fun cargarAccesibilidadFuente() {
        viewModelScope.launch {
            estadoDataStore.obtenerEscalaFuente().collect { escala ->
                _escalaFuente.value = escala
            }
        }
        viewModelScope.launch {
            estadoDataStore.obtenerOnboardingFuenteMostrado().collect { mostrado ->
                _onboardingFuenteMostrado.value = mostrado ?: false
            }
        }
    }

    fun guardarEscalaFuente(escala: Float) {
        viewModelScope.launch {
            estadoDataStore.guardarEscalaFuente(escala)
            _escalaFuente.value = escala
        }
    }

    fun marcarOnboardingFuenteMostrado() {
        viewModelScope.launch {
            estadoDataStore.guardarOnboardingFuenteMostrado(true)
            _onboardingFuenteMostrado.value = true
        }
    }
}
