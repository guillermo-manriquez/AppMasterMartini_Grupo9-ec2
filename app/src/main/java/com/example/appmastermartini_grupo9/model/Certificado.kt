package com.example.appmastermartini_grupo9.model

/**
 * Certificado de un curso terminado, emitido por ms-cursos al aprobar el quiz final.
 * [codigo] es el código público con el que cualquiera puede verificarlo (GET /api/certificados/{codigo}).
 */
data class Certificado(
    val codigo: String,
    val usuarioId: Long,
    val usuarioNombre: String,
    val cursoId: Int,
    val cursoTitulo: String,
    val chef: String,
    val horas: Int,
    val fechaEmision: String      // ISO del servidor, ej: "2026-12-02T19:00:00"
) {
    /** "2 de diciembre de 2026" (si la fecha viene mal, se muestra tal cual). */
    val fechaLegible: String get() = FormatoCertificado.fecha(fechaEmision)

    /** "1 hora" / "3 horas" */
    val horasTexto: String get() = if (horas == 1) "1 hora" else "$horas horas"
}

/** Formatos del certificado. Sin APIs de Android, para probarlo en la JVM. */
object FormatoCertificado {

    private val MESES = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )

    fun fecha(iso: String): String {
        val partes = iso.take(10).split("-")
        val anio = partes.getOrNull(0)?.toIntOrNull()
        val mes = partes.getOrNull(1)?.toIntOrNull()
        val dia = partes.getOrNull(2)?.toIntOrNull()
        if (anio == null || mes == null || dia == null || mes !in 1..12) return iso
        return "$dia de ${MESES[mes - 1]} de $anio"
    }

    /** Nombre del archivo PDF: "certificado-MM-ABCD-EFGH.pdf" (solo letras, números y guiones). */
    fun nombreArchivo(codigo: String): String =
        "certificado-" + codigo.replace(Regex("[^A-Za-z0-9-]"), "") + ".pdf"
}
