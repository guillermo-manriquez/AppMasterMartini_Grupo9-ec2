package com.example.appmastermartini_grupo9.model

data class Certificado(
    val codigo: String,
    val usuarioId: Long,
    val usuarioNombre: String,
    val cursoId: Int,
    val cursoTitulo: String,
    val chef: String,
    val horas: Int,
    val fechaEmision: String
) {
    val fechaLegible: String get() = FormatoCertificado.fecha(fechaEmision)

    val horasTexto: String get() = if (horas == 1) "1 hora" else "$horas horas"
}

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

    fun nombreArchivo(codigo: String): String =
        "certificado-" + codigo.replace(Regex("[^A-Za-z0-9-]"), "") + ".pdf"
}
