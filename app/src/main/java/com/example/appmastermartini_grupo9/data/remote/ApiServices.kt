package com.example.appmastermartini_grupo9.data.remote

import com.example.appmastermartini_grupo9.data.remote.dto.CambioRolRequest
import com.example.appmastermartini_grupo9.data.remote.dto.CertificadoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionDto
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionRequest
import com.example.appmastermartini_grupo9.data.remote.dto.LoginRequest
import com.example.appmastermartini_grupo9.data.remote.dto.MensajeDto
import com.example.appmastermartini_grupo9.data.remote.dto.PostresResponse
import com.example.appmastermartini_grupo9.data.remote.dto.QuizRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RecuperarClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RestablecerClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.ResultadoQuizDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * MICROSERVICIO PROPIO: ms-usuarios (Spring Boot, puerto 8081).
 * Perfiles de clientes y prospectos de Master Martini.
 */
interface UsuarioApiService {

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioDto>

    @POST("api/usuarios")
    suspend fun registrar(@Body request: UsuarioRequest): Response<UsuarioDto>

    @GET("api/usuarios")
    suspend fun listar(): Response<List<UsuarioDto>>

    @GET("api/usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Long): Response<UsuarioDto>

    /** Solo un ADMIN: 401 sin cabecera, 403 si quien pide no es admin, 404, 409 (su propio rol), 400. */
    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") solicitanteId: Long,
        @Body request: CambioRolRequest
    ): Response<UsuarioDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body request: UsuarioRequest): Response<UsuarioDto>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    // Responde 202 aunque el correo no exista; el código se imprime en la consola de ms-usuarios
    @POST("api/usuarios/recuperar")
    suspend fun recuperarClave(@Body request: RecuperarClaveRequest): Response<MensajeDto>

    @POST("api/usuarios/restablecer")
    suspend fun restablecerClave(@Body request: RestablecerClaveRequest): Response<MensajeDto>
}

/**
 * MICROSERVICIO PROPIO: ms-recetas (Spring Boot, puerto 8082).
 * CRUD completo de las recetas técnicas publicadas desde la app.
 */
interface RecetaApiService {

    @GET("api/recetas")
    suspend fun listar(@Query("categoria") categoria: String? = null): Response<List<RecetaDto>>

    @GET("api/recetas/{id}")
    suspend fun obtener(@Path("id") id: Long): Response<RecetaDto>

    @POST("api/recetas")
    suspend fun crear(@Body request: RecetaRequest): Response<RecetaDto>

    @PUT("api/recetas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body request: RecetaRequest): Response<RecetaDto>

    @DELETE("api/recetas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

/**
 * MICROSERVICIO PROPIO: ms-cursos (Spring Boot, puerto 8083).
 * Catálogo de cursos, inscripciones y progreso por lección.
 */
interface CursoApiService {

    // Catálogo completo; cada curso trae sus lecciones
    @GET("api/cursos")
    suspend fun listar(): Response<List<CursoDto>>

    @POST("api/cursos/{id}/inscripciones")
    suspend fun inscribir(@Path("id") cursoId: Long, @Body request: InscripcionRequest): Response<InscripcionDto>

    @GET("api/inscripciones")
    suspend fun inscripcionesDeUsuario(@Query("usuarioId") usuarioId: Long): Response<List<InscripcionDto>>

    // Marca la lección como completada; si era la última, la inscripción queda terminada
    @PUT("api/inscripciones/{id}/lecciones/{leccionId}")
    suspend fun completarLeccion(@Path("id") inscripcionId: Long, @Path("leccionId") leccionId: Long): Response<InscripcionDto>

    // Quiz final: se corrige en el servidor; al aprobar (>= 60%) el curso queda terminado
    @POST("api/inscripciones/{id}/quiz")
    suspend fun enviarQuiz(@Path("id") inscripcionId: Long, @Body request: QuizRequest): Response<ResultadoQuizDto>

    // Certificados del usuario (se emiten al terminar un curso), los más nuevos primero
    @GET("api/certificados")
    suspend fun certificadosDeUsuario(@Query("usuarioId") usuarioId: Long): Response<List<CertificadoDto>>
}

/**
 * API EXTERNA: TheMealDB (pública, gratuita, sin API key).
 * Se usa para mostrar postres internacionales como inspiración.
 * Solo se LEE información: no guardamos nada en nuestros microservicios.
 */
interface PostresApiService {

    // Lista de postres: https://www.themealdb.com/api/json/v1/1/filter.php?c=Dessert
    @GET("filter.php")
    suspend fun listarPorCategoria(@Query("c") categoria: String = "Dessert"): Response<PostresResponse>

    // Detalle con instrucciones: https://www.themealdb.com/api/json/v1/1/lookup.php?i=52768
    @GET("lookup.php")
    suspend fun obtenerDetalle(@Query("i") id: String): Response<PostresResponse>
}
