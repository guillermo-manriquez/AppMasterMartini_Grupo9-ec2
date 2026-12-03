package com.example.appmastermartini_grupo9.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Formatos del certificado (M14): fecha legible, horas y nombre del PDF. */
class CertificadoTest {

    private fun certificado(horas: Int = 3, fecha: String = "2026-12-02T19:00:00", codigo: String = "MM-ABCD-EFGH") =
        Certificado(codigo, 7, "Valentina Soto", 1, "Bombonería", "Chef Matteo", horas, fecha)

    @Test
    fun `fecha ISO se muestra en espanol`() {
        assertEquals("2 de diciembre de 2026", certificado().fechaLegible)
        assertEquals("15 de enero de 2027", certificado(fecha = "2027-01-15T08:00:00").fechaLegible)
    }

    @Test
    fun `fecha mal formada se muestra tal cual`() {
        assertEquals("ayer", certificado(fecha = "ayer").fechaLegible)
        assertEquals("2026-13-01", certificado(fecha = "2026-13-01").fechaLegible)
    }

    @Test
    fun `horas en singular y plural`() {
        assertEquals("1 hora", certificado(horas = 1).horasTexto)
        assertEquals("6 horas", certificado(horas = 6).horasTexto)
    }

    @Test
    fun `nombre del archivo PDF solo con caracteres seguros`() {
        assertEquals("certificado-MM-ABCD-EFGH.pdf", FormatoCertificado.nombreArchivo("MM-ABCD-EFGH"))
        assertEquals("certificado-MM-ABCDEFGH.pdf", FormatoCertificado.nombreArchivo("MM-AB/CD..EF GH"))
    }
}
