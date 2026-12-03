package com.example.appmastermartini_grupo9.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "preferencias_usuario")

class EstadoDataStore(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.dataStore)

    private val ESTADO_ACTIVADO = booleanPreferencesKey("modo_activado")

    private val SESION_INICIADA = booleanPreferencesKey("sesion_iniciada")
    private val NOMBRE_USUARIO = stringPreferencesKey("nombre_usuario")
    private val CORREO_USUARIO = stringPreferencesKey("correo_usuario")
    private val HANDLE_USUARIO = stringPreferencesKey("handle_usuario")
    private val ID_USUARIO_REMOTO = longPreferencesKey("id_usuario_remoto")
    private val ROL_USUARIO = stringPreferencesKey("rol_usuario")

    private val ESCALA_FUENTE = floatPreferencesKey("escala_fuente_accesibilidad")
    private val ONBOARDING_FUENTE_MOSTRADO = booleanPreferencesKey("onboarding_fuente_mostrado")

    suspend fun guardarEstado(valor: Boolean) {
        dataStore.edit { preferencias ->
            preferencias[ESTADO_ACTIVADO] = valor
        }
    }

    fun obtenerEstado(): Flow<Boolean?> {
        return dataStore.data.map { preferencias ->
            preferencias[ESTADO_ACTIVADO]
        }
    }

    suspend fun guardarSesion(
        iniciada: Boolean,
        nombre: String = "",
        correo: String = "",
        handle: String = "",
        usuarioId: Long? = null,
        rol: String? = null
    ) {
        dataStore.edit { preferencias ->
            preferencias[SESION_INICIADA] = iniciada
            if (iniciada) {
                if (nombre.isNotBlank()) preferencias[NOMBRE_USUARIO] = nombre
                if (correo.isNotBlank()) preferencias[CORREO_USUARIO] = correo
                if (handle.isNotBlank()) preferencias[HANDLE_USUARIO] = handle
                if (usuarioId != null) preferencias[ID_USUARIO_REMOTO] = usuarioId
                if (!rol.isNullOrBlank()) preferencias[ROL_USUARIO] = rol
            } else {
                preferencias.remove(NOMBRE_USUARIO)
                preferencias.remove(CORREO_USUARIO)
                preferencias.remove(HANDLE_USUARIO)
                preferencias.remove(ID_USUARIO_REMOTO)
                preferencias.remove(ROL_USUARIO)
            }
        }
    }

    fun obtenerUsuarioId(): Flow<Long?> {
        return dataStore.data.map { preferencias -> preferencias[ID_USUARIO_REMOTO] }
    }

    fun obtenerRol(): Flow<String?> {
        return dataStore.data.map { preferencias -> preferencias[ROL_USUARIO] }
    }

    fun obtenerSesionIniciada(): Flow<Boolean?> {
        return dataStore.data.map { preferencias ->
            preferencias[SESION_INICIADA]
        }
    }

    fun obtenerUsuarioGuardado(): Flow<Triple<String, String, String>> {
        return dataStore.data.map { preferencias ->
            Triple(
                preferencias[NOMBRE_USUARIO] ?: "",
                preferencias[CORREO_USUARIO] ?: "",
                preferencias[HANDLE_USUARIO] ?: ""
            )
        }
    }

    suspend fun guardarEscalaFuente(escala: Float) {
        dataStore.edit { preferencias ->
            preferencias[ESCALA_FUENTE] = escala
        }
    }

    fun obtenerEscalaFuente(): Flow<Float> {
        return dataStore.data.map { preferencias ->
            preferencias[ESCALA_FUENTE] ?: 1.0f
        }
    }

    suspend fun guardarOnboardingFuenteMostrado(mostrado: Boolean) {
        dataStore.edit { preferencias ->
            preferencias[ONBOARDING_FUENTE_MOSTRADO] = mostrado
        }
    }

    fun obtenerOnboardingFuenteMostrado(): Flow<Boolean?> {
        return dataStore.data.map { preferencias ->
            preferencias[ONBOARDING_FUENTE_MOSTRADO]
        }
    }
}
