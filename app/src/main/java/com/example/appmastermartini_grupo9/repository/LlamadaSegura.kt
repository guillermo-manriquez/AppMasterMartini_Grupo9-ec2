package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

/**
 * Funciones de apoyo para TODOS los repositorios.
 * Convierten una respuesta HTTP de Retrofit en un Result de Kotlin:
 *  - Result.success(datos)  -> el servidor respondió 2xx
 *  - Result.failure(error)  -> el servidor respondió error o no hubo conexión
 * Así el ViewModel nunca tiene que lidiar con códigos HTTP ni excepciones.
 */

const val MENSAJE_SIN_CONEXION =
    "No se pudo conectar con el servidor. Revisa que los microservicios estén encendidos."

/** Para respuestas que traen cuerpo (GET, POST, PUT). */
suspend fun <T> llamadaSegura(llamada: suspend () -> Response<T>): Result<T> {
    return try {
        val respuesta = llamada()
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) {
            Result.success(cuerpo)
        } else {
            Result.failure(Exception(mensajeDeError(respuesta)))
        }
    } catch (e: IOException) {
        Result.failure(Exception(MENSAJE_SIN_CONEXION))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Error inesperado"))
    }
}

/** Para respuestas sin cuerpo (DELETE devuelve 204 No Content). */
suspend fun llamadaSinCuerpo(llamada: suspend () -> Response<Unit>): Result<Unit> {
    return try {
        val respuesta = llamada()
        if (respuesta.isSuccessful) Result.success(Unit)
        else Result.failure(Exception(mensajeDeError(respuesta)))
    } catch (e: IOException) {
        Result.failure(Exception(MENSAJE_SIN_CONEXION))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Error inesperado"))
    }
}

/** Lee el JSON de error del microservicio ({"status":404,"mensaje":"..."}) y extrae el mensaje. */
fun mensajeDeError(respuesta: Response<*>): String {
    val texto = try {
        respuesta.errorBody()?.string()
    } catch (e: Exception) {
        null
    }
    val error = try {
        Gson().fromJson(texto, ErrorResponse::class.java)
    } catch (e: Exception) {
        null
    }
    val detalleCampos = error?.errores?.values?.joinToString(". ")
    return when {
        !detalleCampos.isNullOrBlank() -> detalleCampos
        !error?.mensaje.isNullOrBlank() -> error!!.mensaje!!
        else -> "Error del servidor (código ${respuesta.code()})"
    }
}
