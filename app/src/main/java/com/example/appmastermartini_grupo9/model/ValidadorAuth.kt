package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.ui.utils.ValidacionesChile

/**
 * Reglas de validación del login y del registro, fuera de la pantalla para poder probarlas.
 * Igual que [ValidadorReceta]: devuelve un mapa campo -> mensaje; si está vacío, el formulario es válido.
 * Las claves del mapa son las constantes de este objeto.
 */
object ValidadorAuth {

    const val NOMBRE = "nombre"
    const val CORREO = "correo"
    const val CLAVE = "clave"
    const val CONFIRMACION = "confirmacion"
    const val TELEFONO = "telefono"
    const val DIRECCION = "direccion"
    const val RUT = "rut"
    const val CODIGO = "codigo"

    private const val CLAVE_MINIMA = 6

    fun validarLogin(correo: String, clave: String): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        errorCorreo(correo)?.let { errores[CORREO] = it }
        errorClave(clave, mensajeVacia = "Ingresa tu contraseña")?.let { errores[CLAVE] = it }
        return errores
    }

    fun validarRegistro(
        nombre: String,
        correo: String,
        clave: String,
        confirmacion: String,
        telefono: String,
        direccion: String,
        rut: String
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()

        val nombreLimpio = nombre.trim()
        when {
            nombreLimpio.isBlank() -> errores[NOMBRE] = "Ingresa tu nombre completo"
            nombreLimpio.count { it.isLetter() } < 2 -> errores[NOMBRE] = "Ingresa un nombre válido"
        }

        errorCorreo(correo)?.let { errores[CORREO] = it }
        errorClave(clave, mensajeVacia = "Crea una contraseña")?.let { errores[CLAVE] = it }

        when {
            confirmacion.isBlank() -> errores[CONFIRMACION] = "Confirma tu contraseña"
            confirmacion != clave -> errores[CONFIRMACION] = "Las contraseñas no coinciden"
        }

        when {
            telefono.isBlank() -> errores[TELEFONO] = "Ingresa tu teléfono de contacto"
            ValidacionesChile.normalizarTelefono(telefono) == null ->
                errores[TELEFONO] = "Ingresa un teléfono chileno de 9 dígitos"
        }

        when {
            direccion.isBlank() -> errores[DIRECCION] = "Ingresa tu dirección"
            direccion.none { it.isLetter() } -> errores[DIRECCION] = "Escribe el nombre de la calle o localidad"
        }

        when {
            rut.isBlank() -> errores[RUT] = "Ingresa tu RUT"
            ValidacionesChile.normalizarRut(rut) == null -> errores[RUT] = "Revisa el RUT y su dígito verificador"
        }

        return errores
    }

    /** Paso 1 de la recuperación de contraseña: solo el correo. */
    fun validarCorreoRecuperacion(correo: String): Map<String, String> =
        errorCorreo(correo)?.let { mapOf(CORREO to it) } ?: emptyMap()

    /** Paso 2: código de 6 dígitos y nueva clave (mismas reglas que el registro). */
    fun validarRestablecer(codigo: String, clave: String, confirmacion: String): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        val codigoLimpio = codigo.trim()
        when {
            codigoLimpio.isBlank() -> errores[CODIGO] = "Ingresa el código de 6 dígitos"
            !CODIGO_REGEX.matches(codigoLimpio) -> errores[CODIGO] = "El código tiene 6 dígitos"
        }
        errorClave(clave, mensajeVacia = "Crea una nueva contraseña")?.let { errores[CLAVE] = it }
        when {
            confirmacion.isBlank() -> errores[CONFIRMACION] = "Confirma tu contraseña"
            confirmacion != clave -> errores[CONFIRMACION] = "Las contraseñas no coinciden"
        }
        return errores
    }

    private val CODIGO_REGEX = Regex("\\d{6}")

    private fun errorCorreo(correo: String): String? {
        val limpio = correo.trim()
        return when {
            limpio.isBlank() -> "Ingresa tu correo electrónico"
            !ValidacionesChile.esCorreoValido(limpio) -> "Ingresa un correo válido (ej. usuario@dominio.cl)"
            else -> null
        }
    }

    private fun errorClave(clave: String, mensajeVacia: String): String? = when {
        clave.isBlank() -> mensajeVacia
        clave.length < CLAVE_MINIMA -> "La contraseña debe tener al menos 6 caracteres"
        else -> null
    }
}
