package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Preferencias de la app, notificaciones y privacidad (pantalla "Tu cuenta" del Perfil). */
data class ConfiguracionUiState(
    val unidadesPasteleria: String = "Métrico (g · ml · °C)",
    val idiomaApp: String = "Español (CL)",
    val respuestaHaptica: Boolean = true,
    val notifPushGeneral: Boolean = true,
    val notifForoComunidad: Boolean = true,
    val notifRecetasYCursos: Boolean = true,
    val notifCatalogoProductos: Boolean = false,
    val boletinCorreo: Boolean = true,
    val perfilPublicoComunidad: Boolean = true,
    val altaCalidadSoloWifi: Boolean = true
)

/** Preferencias en memoria (no se guardan al cerrar la app; el modo oscuro y la letra van en [EstadoViewModel]). */
class ConfiguracionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ConfiguracionUiState())
    val uiState: StateFlow<ConfiguracionUiState> = _uiState.asStateFlow()

    fun cambiarUnidadesPasteleria(unidades: String) = _uiState.update { it.copy(unidadesPasteleria = unidades) }

    fun cambiarIdiomaApp(idioma: String) = _uiState.update { it.copy(idiomaApp = idioma) }

    fun toggleRespuestaHaptica() = _uiState.update { it.copy(respuestaHaptica = !it.respuestaHaptica) }

    fun toggleNotifPushGeneral() = _uiState.update { it.copy(notifPushGeneral = !it.notifPushGeneral) }

    fun toggleNotifForoComunidad() = _uiState.update { it.copy(notifForoComunidad = !it.notifForoComunidad) }

    fun toggleNotifRecetasYCursos() = _uiState.update { it.copy(notifRecetasYCursos = !it.notifRecetasYCursos) }

    fun toggleNotifCatalogoProductos() = _uiState.update { it.copy(notifCatalogoProductos = !it.notifCatalogoProductos) }

    fun toggleBoletinCorreo() = _uiState.update { it.copy(boletinCorreo = !it.boletinCorreo) }

    fun togglePerfilPublicoComunidad() = _uiState.update { it.copy(perfilPublicoComunidad = !it.perfilPublicoComunidad) }

    fun toggleAltaCalidadSoloWifi() = _uiState.update { it.copy(altaCalidadSoloWifi = !it.altaCalidadSoloWifi) }
}
