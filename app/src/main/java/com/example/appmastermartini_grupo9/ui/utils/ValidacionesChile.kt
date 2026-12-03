package com.example.appmastermartini_grupo9.ui.utils

/**
 * Validaciones de datos chilenos usadas en el registro.
 * Están fuera de la pantalla para poder probarlas con pruebas unitarias.
 */
object ValidacionesChile {

    private val formatoTelefono = Regex("[+]?[0-9 ()-]+")
    private val numeroChileno = Regex("[2-9][0-9]{8}")
    private val formatoRut = Regex("(?:[0-9]{1,8}|[0-9]{1,3}(?:\\.[0-9]{3}){1,2})-?[0-9K]")

    /** Devuelve el teléfono como "+56XXXXXXXXX" o null si no es un número chileno válido. */
    fun normalizarTelefono(telefono: String): String? {
        val entrada = telefono.trim()
        if (!formatoTelefono.matches(entrada)) return null
        val digitos = entrada.filter { it in '0'..'9' }
        val nacional = when {
            digitos.length == 11 && digitos.startsWith("56") -> digitos.drop(2)
            !entrada.startsWith("+") -> digitos
            else -> return null
        }
        return if (numeroChileno.matches(nacional)) "+56$nacional" else null
    }

    /** Valida el dígito verificador (módulo 11) y devuelve "12345678-5", o null si es inválido. */
    fun normalizarRut(rut: String): String? {
        val entrada = rut.trim().uppercase()
        if (!formatoRut.matches(entrada)) return null
        val compacto = entrada.filterNot { it == '.' || it == '-' }
        val cuerpo = compacto.dropLast(1)
        if (cuerpo.length > 8 || cuerpo.all { it == '0' }) return null
        val suma = cuerpo.reversed().mapIndexed { indice, digito ->
            digito.digitToInt() * (2 + indice % 6)
        }.sum()
        val verificador = when (val resto = 11 - suma % 11) {
            11 -> '0'
            10 -> 'K'
            else -> resto.digitToChar()
        }
        return if (compacto.last() == verificador) "$cuerpo-$verificador" else null
    }

    /** Correo con formato básico usuario@dominio.ext (sin depender de android.util.Patterns). */
    fun esCorreoValido(correo: String): Boolean =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(correo.trim())
}
