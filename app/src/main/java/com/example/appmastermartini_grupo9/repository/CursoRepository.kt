package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.ResultadoQuiz

/**
 * Contrato del repositorio de cursos. El ViewModel depende de esta interfaz:
 * en la app se usa [CursoRepositoryRemoto] (ms-cursos) y en las pruebas un mock.
 */
interface CursoRepository {
    suspend fun obtenerCursos(): Result<List<CursoGastronomico>>
    suspend fun obtenerInscripciones(usuarioId: Long): Result<List<InscripcionCurso>>
    suspend fun inscribir(cursoId: Int, usuarioId: Long): Result<InscripcionCurso>
    suspend fun completarLeccion(inscripcionId: Long, leccionId: Int): Result<InscripcionCurso>
    /**
     * [respuestas]: índice de la opción elegida en cada pregunta, en orden por número.
     * [usuarioNombre]: nombre que se imprime en el certificado si el quiz termina el curso.
     */
    suspend fun enviarQuiz(inscripcionId: Long, respuestas: List<Int>, usuarioNombre: String? = null): Result<ResultadoQuiz>
    suspend fun obtenerCertificados(usuarioId: Long): Result<List<Certificado>>
}
