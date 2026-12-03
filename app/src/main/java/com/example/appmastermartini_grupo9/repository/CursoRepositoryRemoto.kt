package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.CursoApiService
import com.example.appmastermartini_grupo9.data.remote.RetrofitClient
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionRequest
import com.example.appmastermartini_grupo9.data.remote.dto.QuizRequest
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.ResultadoQuiz

class CursoRepositoryRemoto(
    private val api: CursoApiService = RetrofitClient.cursoApi
) : CursoRepository {

    override suspend fun obtenerCursos(): Result<List<CursoGastronomico>> =
        llamadaSegura { api.listar() }.map { lista -> lista.map { it.aCurso() } }

    override suspend fun obtenerInscripciones(usuarioId: Long): Result<List<InscripcionCurso>> =
        llamadaSegura { api.inscripcionesDeUsuario(usuarioId) }.map { lista -> lista.map { it.aInscripcion() } }

    override suspend fun inscribir(cursoId: Int, usuarioId: Long): Result<InscripcionCurso> =
        llamadaSegura { api.inscribir(cursoId.toLong(), InscripcionRequest(usuarioId)) }.map { it.aInscripcion() }

    override suspend fun completarLeccion(inscripcionId: Long, leccionId: Int): Result<InscripcionCurso> =
        llamadaSegura { api.completarLeccion(inscripcionId, leccionId.toLong()) }.map { it.aInscripcion() }

    override suspend fun enviarQuiz(inscripcionId: Long, respuestas: List<Int>, usuarioNombre: String?): Result<ResultadoQuiz> =
        llamadaSegura { api.enviarQuiz(inscripcionId, QuizRequest(respuestas, usuarioNombre)) }.map { it.aResultado() }

    override suspend fun obtenerCertificados(usuarioId: Long): Result<List<Certificado>> =
        llamadaSegura { api.certificadosDeUsuario(usuarioId) }.map { lista -> lista.map { it.aCertificado() } }
}
