package com.example.appmastermartini_grupo9.repository

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.data.remote.dto.CertificadoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionDto
import com.example.appmastermartini_grupo9.data.remote.dto.LeccionDto
import com.example.appmastermartini_grupo9.data.remote.dto.ResultadoQuizDto
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.EspecialidadCurso
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.LeccionCurso
import com.example.appmastermartini_grupo9.model.ModuloCurso
import com.example.appmastermartini_grupo9.model.PreguntaQuiz
import com.example.appmastermartini_grupo9.model.ResultadoQuiz
import java.util.Locale

/**
 * Conversión de los DTO de ms-cursos a los modelos que usa la UI.
 * El servidor manda datos "neutros" (precio en pesos, colores "#RRGGBB", nombre de la imagen)
 * y aquí se transforman a lo que necesita Compose (texto del precio, Long ARGB, id de drawable).
 */

fun CursoDto.aCurso(): CursoGastronomico {
    val leccionesApp = lecciones.sortedBy { it.numero }.map { it.aLeccion() }
    return CursoGastronomico(
        id = id.toInt(),
        moduloNumero = moduloNumero,
        especialidades = especialidades.mapNotNull { nombre ->
            EspecialidadCurso.entries.firstOrNull { it.name == nombre }
        }.toSet(),
        titulo = titulo,
        nivel = nivel,
        chef = chef,
        duracion = duracion.orEmpty(),
        leccionesCount = leccionesApp.size,
        insumoClave = insumoClave.orEmpty(),
        resumen = resumen,
        descripcionDetallada = descripcionDetallada ?: resumen,
        imagenRes = imagenCurso(imagen),
        esGratuito = precio == 0,
        precioTexto = textoPrecio(precio),
        precioOriginal = precioOriginal?.let { textoPrecio(it) },
        rating = rating?.toFloat() ?: 0f,
        reviewsCount = reviewsCount ?: 0,
        siglasBadge = siglasBadge ?: "MM",
        colorBadgeHex = colorArgb(colorBadge, 0xFF5C3828L),
        colorFondoCardHex = colorArgb(colorFondoCard, 0xFFFFF7F2L),
        descuentoBadge = descuentoBadge,
        lecciones = leccionesApp,
        modulos = modulos.sortedBy { it.numero }.map { ModuloCurso(it.numero, it.titulo) },
        preguntas = preguntas.sortedBy { it.numero }.map { PreguntaQuiz(it.id, it.numero, it.enunciado, it.opciones) }
    )
}

fun LeccionDto.aLeccion(): LeccionCurso = LeccionCurso(
    id = id.toInt(),
    numero = numero,
    titulo = titulo,
    duracionTexto = duracionTexto.orEmpty(),
    contenido = contenido.orEmpty(),
    videoRes = videoLeccion(video),
    modulo = modulo
)

fun InscripcionDto.aInscripcion(): InscripcionCurso = InscripcionCurso(
    id = id,
    cursoId = cursoId.toInt(),
    leccionesCompletadas = leccionesCompletadas.map { it.toInt() }.toSet(),
    terminada = terminada,
    fechaTermino = fechaTermino,
    quizDisponible = quizDisponible,
    quizAprobado = quizAprobado,
    quizPorcentaje = quizPorcentaje
)

fun ResultadoQuizDto.aResultado(): ResultadoQuiz = ResultadoQuiz(
    correctas = correctas,
    total = total,
    porcentaje = porcentaje,
    aprobado = aprobado,
    detalle = detalle,
    inscripcion = inscripcion.aInscripcion(),
    certificado = certificado?.aCertificado()
)

fun CertificadoDto.aCertificado(): Certificado = Certificado(
    codigo = codigo,
    usuarioId = usuarioId,
    usuarioNombre = usuarioNombre,
    cursoId = cursoId.toInt(),
    cursoTitulo = cursoTitulo,
    chef = chef,
    horas = horas,
    fechaEmision = fechaEmision
)

/** 0 -> "Gratis"; 7990 -> "$7.990 CLP" */
fun textoPrecio(pesos: Int): String =
    if (pesos == 0) "Gratis" else "$" + String.format(Locale.US, "%,d", pesos).replace(',', '.') + " CLP"

/** "#5C3828" -> 0xFF5C3828 (opaco). Si viene null o mal escrito, usa [porDefecto]. */
fun colorArgb(hex: String?, porDefecto: Long): Long {
    val limpio = hex?.removePrefix("#") ?: return porDefecto
    if (limpio.length != 6) return porDefecto
    return limpio.toLongOrNull(16)?.let { 0xFF000000L or it } ?: porDefecto
}

/**
 * Nombre de imagen que manda el servidor -> drawable de la app.
 * Es un mapa explícito (y no getIdentifier) para que el compilador valide que cada imagen existe.
 */
@DrawableRes
fun imagenCurso(nombre: String?): Int = when (nombre) {
    "curso_bombones_finitos" -> R.drawable.curso_bombones_finitos
    "curso_chocolateria_nueva" -> R.drawable.curso_chocolateria_nueva
    "curso_croissants_maxime" -> R.drawable.curso_croissants_maxime
    "curso_gelato_orasi" -> R.drawable.curso_gelato_orasi
    "curso_glaseado_mirall" -> R.drawable.curso_glaseado_mirall
    "curso_mousse_bravocrem" -> R.drawable.curso_mousse_bravocrem
    "receta_gelato" -> R.drawable.receta_gelato
    "receta_ricette_hero" -> R.drawable.receta_ricette_hero
    else -> R.drawable.receta_pasteleria // también es la imagen del curso 7
}

/** Nombre de video que manda el servidor -> recurso raw. 0 = la lección no tiene video. */
@RawRes
fun videoLeccion(nombre: String?): Int = when (nombre) {
    "video_don_saco_roto_1" -> R.raw.video_don_saco_roto_1
    "video_don_saco_roto_2" -> R.raw.video_don_saco_roto_2
    else -> 0
}
