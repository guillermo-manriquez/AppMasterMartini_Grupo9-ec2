package com.example.appmastermartini_grupo9.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reglas del login y del registro (antes estaban dentro de LoginRegistroScreen). */
class ValidadorAuthTest {

    // ---------- Login ----------

    @Test
    fun `login valido no tiene errores`() {
        assertTrue(ValidadorAuth.validarLogin("demo@mastermartini.cl", "Martini123").isEmpty())
    }

    @Test
    fun `login acepta correo con espacios alrededor`() {
        assertTrue(ValidadorAuth.validarLogin("  demo@mastermartini.cl ", "Martini123").isEmpty())
    }

    @Test
    fun `login correo vacio`() {
        assertEquals(
            "Ingresa tu correo electrónico",
            ValidadorAuth.validarLogin("  ", "Martini123")[ValidadorAuth.CORREO]
        )
    }

    @Test
    fun `login correo con formato invalido`() {
        val mensaje = "Ingresa un correo válido (ej. usuario@dominio.cl)"
        assertEquals(mensaje, ValidadorAuth.validarLogin("demo", "Martini123")[ValidadorAuth.CORREO])
        assertEquals(mensaje, ValidadorAuth.validarLogin("demo@dominio", "Martini123")[ValidadorAuth.CORREO])
        assertEquals(mensaje, ValidadorAuth.validarLogin("@dominio.cl", "Martini123")[ValidadorAuth.CORREO])
    }

    @Test
    fun `login clave vacia`() {
        assertEquals(
            "Ingresa tu contraseña",
            ValidadorAuth.validarLogin("demo@mastermartini.cl", "")[ValidadorAuth.CLAVE]
        )
    }

    @Test
    fun `login clave corta y limite de 6`() {
        assertEquals(
            "La contraseña debe tener al menos 6 caracteres",
            ValidadorAuth.validarLogin("demo@mastermartini.cl", "12345")[ValidadorAuth.CLAVE]
        )
        assertFalse(ValidadorAuth.validarLogin("demo@mastermartini.cl", "123456").containsKey(ValidadorAuth.CLAVE))
    }

    @Test
    fun `login con ambos campos vacios marca los dos`() {
        assertEquals(setOf(ValidadorAuth.CORREO, ValidadorAuth.CLAVE), ValidadorAuth.validarLogin("", "").keys)
    }

    // ---------- Registro ----------

    private fun registro(
        nombre: String = "Ana Pérez",
        correo: String = "ana@mastermartini.cl",
        clave: String = "Martini123",
        confirmacion: String = "Martini123",
        telefono: String = "9 1234 5678",
        direccion: String = "Av. Providencia 123",
        rut: String = "12.345.678-5"
    ) = ValidadorAuth.validarRegistro(nombre, correo, clave, confirmacion, telefono, direccion, rut)

    @Test
    fun `registro valido no tiene errores`() {
        assertTrue(registro().isEmpty())
    }

    @Test
    fun `registro nombre vacio o sin letras suficientes`() {
        assertEquals("Ingresa tu nombre completo", registro(nombre = " ")[ValidadorAuth.NOMBRE])
        assertEquals("Ingresa un nombre válido", registro(nombre = "A1")[ValidadorAuth.NOMBRE])
        assertFalse(registro(nombre = "Al").containsKey(ValidadorAuth.NOMBRE))
    }

    @Test
    fun `registro correo vacio o invalido`() {
        assertEquals("Ingresa tu correo electrónico", registro(correo = "")[ValidadorAuth.CORREO])
        assertEquals(
            "Ingresa un correo válido (ej. usuario@dominio.cl)",
            registro(correo = "ana@")[ValidadorAuth.CORREO]
        )
    }

    @Test
    fun `registro clave vacia usa mensaje propio`() {
        assertEquals("Crea una contraseña", registro(clave = "", confirmacion = "")[ValidadorAuth.CLAVE])
    }

    @Test
    fun `registro clave corta`() {
        assertEquals(
            "La contraseña debe tener al menos 6 caracteres",
            registro(clave = "abc", confirmacion = "abc")[ValidadorAuth.CLAVE]
        )
    }

    @Test
    fun `registro confirmacion vacia o distinta`() {
        assertEquals("Confirma tu contraseña", registro(confirmacion = "")[ValidadorAuth.CONFIRMACION])
        assertEquals("Las contraseñas no coinciden", registro(confirmacion = "Martini124")[ValidadorAuth.CONFIRMACION])
    }

    @Test
    fun `registro telefono vacio o no chileno`() {
        assertEquals("Ingresa tu teléfono de contacto", registro(telefono = "")[ValidadorAuth.TELEFONO])
        assertEquals("Ingresa un teléfono chileno de 9 dígitos", registro(telefono = "12345")[ValidadorAuth.TELEFONO])
        assertFalse(registro(telefono = "+56 9 1234 5678").containsKey(ValidadorAuth.TELEFONO))
    }

    @Test
    fun `registro direccion vacia o sin letras`() {
        assertEquals("Ingresa tu dirección", registro(direccion = " ")[ValidadorAuth.DIRECCION])
        assertEquals("Escribe el nombre de la calle o localidad", registro(direccion = "1234")[ValidadorAuth.DIRECCION])
    }

    @Test
    fun `registro rut vacio o con digito verificador malo`() {
        assertEquals("Ingresa tu RUT", registro(rut = "")[ValidadorAuth.RUT])
        assertEquals("Revisa el RUT y su dígito verificador", registro(rut = "12.345.678-9")[ValidadorAuth.RUT])
        assertFalse(registro(rut = "10.000.013-k").containsKey(ValidadorAuth.RUT))
    }

    @Test
    fun `registro vacio marca todos los campos`() {
        val errores = registro("", "", "", "", "", "", "")
        assertEquals(
            setOf(
                ValidadorAuth.NOMBRE, ValidadorAuth.CORREO, ValidadorAuth.CLAVE, ValidadorAuth.CONFIRMACION,
                ValidadorAuth.TELEFONO, ValidadorAuth.DIRECCION, ValidadorAuth.RUT
            ),
            errores.keys
        )
    }

    // ---------- Recuperación de contraseña (M09) ----------

    @Test
    fun `recuperacion valida solo el correo`() {
        assertTrue(ValidadorAuth.validarCorreoRecuperacion(" demo@mastermartini.cl ").isEmpty())
        assertEquals("Ingresa tu correo electrónico", ValidadorAuth.validarCorreoRecuperacion(" ")[ValidadorAuth.CORREO])
        assertEquals(
            "Ingresa un correo válido (ej. usuario@dominio.cl)",
            ValidadorAuth.validarCorreoRecuperacion("demo@")[ValidadorAuth.CORREO]
        )
    }

    @Test
    fun `restablecer exige codigo de 6 digitos`() {
        assertEquals("Ingresa el código de 6 dígitos", ValidadorAuth.validarRestablecer("", "secreta1", "secreta1")[ValidadorAuth.CODIGO])
        assertEquals("El código tiene 6 dígitos", ValidadorAuth.validarRestablecer("12345", "secreta1", "secreta1")[ValidadorAuth.CODIGO])
        assertEquals("El código tiene 6 dígitos", ValidadorAuth.validarRestablecer("12a456", "secreta1", "secreta1")[ValidadorAuth.CODIGO])
        assertTrue(ValidadorAuth.validarRestablecer(" 123456 ", "secreta1", "secreta1").isEmpty())
    }

    @Test
    fun `restablecer usa las mismas reglas de clave que el registro`() {
        val corta = ValidadorAuth.validarRestablecer("123456", "abc", "abc")
        assertEquals("La contraseña debe tener al menos 6 caracteres", corta[ValidadorAuth.CLAVE])
        val distinta = ValidadorAuth.validarRestablecer("123456", "secreta1", "secreta2")
        assertEquals("Las contraseñas no coinciden", distinta[ValidadorAuth.CONFIRMACION])
        assertEquals(
            setOf(ValidadorAuth.CODIGO, ValidadorAuth.CLAVE, ValidadorAuth.CONFIRMACION),
            ValidadorAuth.validarRestablecer("", "", "").keys
        )
    }
}
