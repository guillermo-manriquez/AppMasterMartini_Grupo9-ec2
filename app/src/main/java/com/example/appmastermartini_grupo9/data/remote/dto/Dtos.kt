package com.example.appmastermartini_grupo9.data.remote.dto

/*
 * DTO = Data Transfer Object.
 * Son las clases que representan el JSON que viaja entre la app y los servidores.
 * Gson convierte automáticamente JSON <-> estas clases (los nombres deben coincidir).
 */

// ============================ ms-recetas ============================

/** Respuesta del microservicio: una receta guardada en la base de datos. */
data class RecetaDto(
    val id: Long,
    val titulo: String,
    val descripcion: String? = null,
    val categoria: String,
    val porciones: Int,
    val tiempoMinutos: Int,
    val dificultad: String? = null,
    val ingredientes: String,          // un ingrediente por línea
    val pasos: String,                 // un paso por línea
    val productoMartini: String? = null,
    val autorNombre: String? = null,
    val autorId: Long? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

/** Cuerpo que la app envía para crear (POST) o actualizar (PUT) una receta. */
data class RecetaRequest(
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val porciones: Int,
    val tiempoMinutos: Int,
    val dificultad: String,
    val ingredientes: String,
    val pasos: String,
    val productoMartini: String,
    val autorNombre: String,
    val autorId: Long? = null
)

// ============================ ms-usuarios ============================

/** Respuesta del microservicio: perfil del usuario (nunca incluye la clave). */
data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val handle: String? = null,
    val correo: String,
    val telefono: String? = null,
    val rut: String? = null,
    val tipoNegocio: String? = null,
    val tamanoNegocio: String? = null,
    val intereses: String? = null,
    val fechaRegistro: String? = null,
    /** "CLIENTE" | "CHEF" | "ADMIN" (M07). Se convierte con Rol.desdeTexto. */
    val rol: String? = null
)

/** Cuerpo para registrar (POST) o actualizar (PUT) un usuario. */
data class UsuarioRequest(
    val nombre: String,
    val handle: String? = null,
    val correo: String,
    val clave: String? = null,
    val telefono: String? = null,
    val rut: String? = null,
    val tipoNegocio: String? = null,
    val tamanoNegocio: String? = null,
    val intereses: String? = null
)

/** PUT /api/usuarios/{id}/rol (solo ADMIN, cabecera X-Usuario-Id). */
data class CambioRolRequest(
    val rol: String
)

data class LoginRequest(
    val correo: String,
    val clave: String
)

/** POST /api/usuarios/recuperar: pide un código de recuperación (se imprime en la consola del servidor). */
data class RecuperarClaveRequest(
    val correo: String
)

/** POST /api/usuarios/restablecer: cambia la clave con el código de 6 dígitos. */
data class RestablecerClaveRequest(
    val correo: String,
    val codigo: String,
    val nuevaClave: String
)

/** Respuesta con solo un mensaje ({"mensaje":"..."}). */
data class MensajeDto(
    val mensaje: String? = null
)

/** Formato de error que devuelven los microservicios (GlobalExceptionHandler). */
data class ErrorResponse(
    val status: Int? = null,
    val mensaje: String? = null,
    val errores: Map<String, String>? = null
)

// ============================ ms-cursos ============================

/** Respuesta de ms-cursos: un curso con todas sus lecciones. */
data class CursoDto(
    val id: Long,
    val moduloNumero: Int,
    val titulo: String,
    val especialidades: List<String> = emptyList(),   // nombres de EspecialidadCurso
    val nivel: String,
    val chef: String,
    val duracion: String? = null,
    val insumoClave: String? = null,
    val resumen: String,
    val descripcionDetallada: String? = null,
    val imagen: String? = null,                        // nombre del drawable (ej: "curso_bombones_finitos")
    val precio: Int = 0,                               // pesos chilenos; 0 = gratis
    val precioOriginal: Int? = null,
    val esGratuito: Boolean = true,
    val rating: Double? = null,
    val reviewsCount: Int? = null,
    val siglasBadge: String? = null,
    val colorBadge: String? = null,                    // "#RRGGBB"
    val colorFondoCard: String? = null,
    val descuentoBadge: String? = null,
    val leccionesCount: Int = 0,
    val lecciones: List<LeccionDto> = emptyList(),
    val modulos: List<ModuloDto> = emptyList(),
    val preguntas: List<PreguntaDto> = emptyList()     // quiz final, SIN la respuesta correcta
)

data class ModuloDto(
    val numero: Int,
    val titulo: String
)

data class PreguntaDto(
    val id: Long,
    val numero: Int,
    val enunciado: String,
    val opciones: List<String> = emptyList()
)

data class LeccionDto(
    val id: Long,
    val numero: Int,
    val titulo: String,
    val duracionTexto: String? = null,
    val contenido: String? = null,
    val modulo: Int = 1,
    val video: String? = null                          // nombre del recurso raw (ej: "video_don_saco_roto_1")
)

/** Cuerpo de POST /api/cursos/{id}/inscripciones. */
data class InscripcionRequest(
    val usuarioId: Long
)

/** Respuesta de ms-cursos: inscripción de un usuario con su progreso. */
data class InscripcionDto(
    val id: Long,
    val usuarioId: Long,
    val cursoId: Long,
    val cursoTitulo: String? = null,
    val fechaInscripcion: String? = null,
    val leccionesCompletadas: List<Long> = emptyList(),
    val totalLecciones: Int = 0,
    val porcentaje: Int = 0,
    val terminada: Boolean = false,
    val fechaTermino: String? = null,
    val quizDisponible: Boolean = false,               // ya completó todas las lecciones
    val quizAprobado: Boolean = false,
    val quizPorcentaje: Int? = null                    // mejor resultado; null si no lo ha rendido
)

/**
 * Cuerpo de POST /api/inscripciones/{id}/quiz: índice de la opción elegida en cada pregunta, en orden.
 * [usuarioNombre] es el nombre que se imprime en el certificado si el quiz termina el curso.
 */
data class QuizRequest(
    val respuestas: List<Int>,
    val usuarioNombre: String? = null
)

/** Resultado del quiz corregido en el servidor. */
data class ResultadoQuizDto(
    val correctas: Int,
    val total: Int,
    val porcentaje: Int,
    val aprobado: Boolean,
    val detalle: List<Boolean> = emptyList(),
    val inscripcion: InscripcionDto,
    val certificado: CertificadoDto? = null            // solo si el curso quedó terminado
)

/** Certificado de un curso terminado (GET /api/certificados?usuarioId= y /api/certificados/{codigo}). */
data class CertificadoDto(
    val codigo: String,
    val usuarioId: Long,
    val usuarioNombre: String,
    val cursoId: Long,
    val cursoTitulo: String,
    val chef: String,
    val horas: Int,
    val fechaEmision: String                           // "2026-12-02T19:00:00"
)

// ============================ API externa: TheMealDB ============================

/** TheMealDB envuelve todo en {"meals": [...]} y devuelve null si no hay resultados. */
data class PostresResponse(
    val meals: List<PostreDto>? = null
)

data class PostreDto(
    val idMeal: String,
    val strMeal: String,
    val strMealThumb: String? = null,
    val strArea: String? = null,
    val strCategory: String? = null,
    val strInstructions: String? = null
)
