package com.example.appmastermartini_grupo9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.QuizEnCurso
import com.example.appmastermartini_grupo9.model.ValidadorQuiz
import com.example.appmastermartini_grupo9.repository.CursoRepository
import com.example.appmastermartini_grupo9.repository.CursoRepositoryRemoto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Todo lo que la pantalla de cursos necesita para dibujarse. */
data class CursosUiState(
    val cargando: Boolean = false,
    val error: String? = null,                                   // error al cargar el catálogo
    val mensaje: String? = null,                                 // avisos cortos (Toast)
    val cursos: List<CursoGastronomico> = emptyList(),           // catálogo con las lecciones completadas marcadas
    val inscripciones: Map<Int, InscripcionCurso> = emptyMap(),  // cursoId -> inscripción del usuario
    val suscritoPro: Boolean = false,                            // membresía Academy Pro (local, de demostración)
    val usuarioId: Long? = null,                                 // null = invitado
    val pedirLogin: Boolean = false,                             // la UI muestra el diálogo "Inicia sesión"
    val quiz: QuizEnCurso? = null,                               // quiz final abierto (null = ninguno)
    val nombreUsuario: String? = null,                           // se imprime en el certificado
    val certificados: List<Certificado> = emptyList(),           // "Mis certificados", los más nuevos primero
    val cargandoCertificados: Boolean = false,
    val errorCertificados: String? = null,
    val certificadoNuevo: Certificado? = null                    // recién emitido: la UI muestra la felicitación
) {
    val inscritos: Set<Int> get() = inscripciones.keys
}

/**
 * ViewModel de los cursos ("Aprende") contra el microservicio ms-cursos.
 * - El catálogo y el progreso vienen del servidor, así se mantienen al cerrar la app.
 * - El usuario lo fija MainActivity con [establecerUsuario] (id guardado en DataStore al iniciar sesión).
 * - Un invitado puede ver el catálogo; para inscribirse se le pide iniciar sesión.
 * Se crea una sola instancia a nivel de Activity para compartir el estado entre pantallas.
 */
class CursosViewModel(
    private val repository: CursoRepository = CursoRepositoryRemoto()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CursosUiState())
    val uiState: StateFlow<CursosUiState> = _uiState.asStateFlow()

    // Catálogo tal como llega del servidor (sin progreso)
    private var catalogo: List<CursoGastronomico> = emptyList()

    // Las operaciones que escriben en el servidor van de una en una:
    // así "completar lección" espera a que termine la inscripción que se lanzó al abrirla (sin 409 duplicados)
    private val escritura = Mutex()

    init {
        cargarCursos()
    }

    // ------------------------------ LEER ------------------------------
    fun cargarCursos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            repository.obtenerCursos()
                .onSuccess { lista ->
                    catalogo = lista
                    _uiState.update { it.copy(cargando = false, cursos = fusionar(lista, it.inscripciones)) }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    /** Lo llama MainActivity cada vez que cambia el usuario logueado (null al cerrar sesión). */
    fun establecerUsuario(usuarioId: Long?) {
        if (usuarioId == _uiState.value.usuarioId) return
        _uiState.update {
            it.copy(
                usuarioId = usuarioId, inscripciones = emptyMap(), cursos = catalogo, quiz = null,
                certificados = emptyList(), errorCertificados = null, certificadoNuevo = null
            )
        }
        if (usuarioId != null) {
            cargarInscripciones(usuarioId)
            cargarCertificados()
        }
    }

    /** Nombre de la sesión (MainActivity); es el que se imprime en los certificados nuevos. */
    fun establecerNombre(nombre: String?) {
        _uiState.update { it.copy(nombreUsuario = nombre?.trim()?.takeIf { n -> n.isNotEmpty() }) }
    }

    /** Carga "Mis certificados". El servidor emite en ese momento los que falten de cursos ya terminados. */
    fun cargarCertificados() {
        val usuarioId = _uiState.value.usuarioId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoCertificados = true, errorCertificados = null) }
            repository.obtenerCertificados(usuarioId)
                .onSuccess { lista ->
                    if (_uiState.value.usuarioId == usuarioId) {
                        _uiState.update { it.copy(cargandoCertificados = false, certificados = lista) }
                    }
                }
                .onFailure { e ->
                    if (_uiState.value.usuarioId == usuarioId) {
                        _uiState.update { it.copy(cargandoCertificados = false, errorCertificados = e.message) }
                    }
                }
        }
    }

    private fun cargarInscripciones(usuarioId: Long) {
        viewModelScope.launch {
            repository.obtenerInscripciones(usuarioId)
                .onSuccess { lista ->
                    // Si mientras tanto cambió el usuario (cerró sesión), se descarta la respuesta
                    if (_uiState.value.usuarioId == usuarioId) actualizarInscripciones(lista.associateBy { it.cursoId })
                }
                .onFailure { e -> _uiState.update { it.copy(mensaje = "No se pudo cargar tu progreso: ${e.message}") } }
        }
    }

    // ------------------------------ ESCRIBIR ------------------------------
    fun inscribirCurso(cursoId: Int) {
        val usuarioId = usuarioOPedirLogin() ?: return
        viewModelScope.launch {
            escritura.withLock { asegurarInscripcion(cursoId, usuarioId) }
        }
    }

    /** Compra simulada: activa Pro si se eligió la membresía, e inscribe al usuario en el curso. */
    fun comprarCurso(cursoId: Int, activarPro: Boolean = false) {
        if (usuarioOPedirLogin() == null) return
        if (activarPro) _uiState.update { it.copy(suscritoPro = true) }
        inscribirCurso(cursoId)
    }

    fun completarLeccion(cursoId: Int, leccionId: Int) {
        val usuarioId = usuarioOPedirLogin() ?: return
        viewModelScope.launch {
            escritura.withLock {
                val inscripcion = asegurarInscripcion(cursoId, usuarioId) ?: return@withLock
                if (leccionId in inscripcion.leccionesCompletadas) return@withLock
                repository.completarLeccion(inscripcion.id, leccionId)
                    .onSuccess { actualizada ->
                        actualizarInscripciones(_uiState.value.inscripciones + (cursoId to actualizada))
                        // Caso raro (el quiz ya estaba aprobado): el servidor emitió el certificado, se recarga la lista
                        if (actualizada.terminada && !inscripcion.terminada) cargarCertificados()
                        val aviso = when {
                            actualizada.terminada && !inscripcion.terminada -> MENSAJE_CURSO_TERMINADO
                            actualizada.quizDisponible && !inscripcion.quizDisponible -> MENSAJE_QUIZ_DISPONIBLE
                            else -> null
                        }
                        if (aviso != null) _uiState.update { it.copy(mensaje = aviso) }
                    }
                    .onFailure { e -> _uiState.update { it.copy(mensaje = e.message) } }
            }
        }
    }

    // Devuelve la inscripción del curso; si no existe la crea en el servidor. null si falló.
    private suspend fun asegurarInscripcion(cursoId: Int, usuarioId: Long): InscripcionCurso? {
        _uiState.value.inscripciones[cursoId]?.let { return it }
        return repository.inscribir(cursoId, usuarioId)
            .onSuccess { nueva -> actualizarInscripciones(_uiState.value.inscripciones + (cursoId to nueva)) }
            .onFailure { e ->
                _uiState.update { it.copy(mensaje = e.message) }
                cargarInscripciones(usuarioId) // p. ej. 409: ya estaba inscrito desde otro dispositivo
            }
            .getOrNull()
    }

    // ------------------------------ QUIZ FINAL ------------------------------
    /** Abre el quiz si el usuario ya completó todas las lecciones del curso. */
    fun abrirQuiz(cursoId: Int) {
        usuarioOPedirLogin() ?: return
        val inscripcion = _uiState.value.inscripciones[cursoId]
        val curso = catalogo.firstOrNull { it.id == cursoId }
        when {
            curso == null || curso.preguntas.isEmpty() -> _uiState.update { it.copy(mensaje = "Este curso no tiene quiz") }
            inscripcion == null || !inscripcion.quizDisponible ->
                _uiState.update { it.copy(mensaje = "Completa todas las lecciones para rendir el quiz") }
            else -> _uiState.update { it.copy(quiz = QuizEnCurso(cursoId)) }
        }
    }

    fun elegirRespuesta(numeroPregunta: Int, opcion: Int) {
        val quiz = _uiState.value.quiz ?: return
        if (quiz.resultado != null || quiz.enviando) return
        _uiState.update {
            it.copy(quiz = quiz.copy(
                respuestas = quiz.respuestas + (numeroPregunta to opcion),
                errores = quiz.errores - ValidadorQuiz.campo(numeroPregunta)
            ))
        }
    }

    /** Valida que estén todas respondidas y envía al servidor, que corrige y decide si aprueba. */
    fun enviarQuiz() {
        val quiz = _uiState.value.quiz ?: return
        if (quiz.enviando || quiz.resultado != null) return
        val preguntas = catalogo.firstOrNull { it.id == quiz.cursoId }?.preguntas.orEmpty()
        val errores = ValidadorQuiz.validar(preguntas, quiz.respuestas)
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(quiz = quiz.copy(errores = errores), mensaje = "Responde todas las preguntas") }
            return
        }
        val inscripcion = _uiState.value.inscripciones[quiz.cursoId] ?: return
        _uiState.update { it.copy(quiz = quiz.copy(enviando = true, errores = emptyMap())) }
        viewModelScope.launch {
            escritura.withLock {
                val nombre = _uiState.value.nombreUsuario
                repository.enviarQuiz(inscripcion.id, ValidadorQuiz.enOrden(preguntas, quiz.respuestas), nombre)
                    .onSuccess { resultado ->
                        actualizarInscripciones(_uiState.value.inscripciones + (quiz.cursoId to resultado.inscripcion))
                        val recienTerminado = resultado.inscripcion.terminada && !inscripcion.terminada
                        val certificado = resultado.certificado
                        _uiState.update {
                            it.copy(
                                quiz = it.quiz?.takeIf { q -> q.cursoId == quiz.cursoId }
                                    ?.copy(enviando = false, resultado = resultado),
                                mensaje = if (recienTerminado) MENSAJE_CURSO_TERMINADO else it.mensaje,
                                certificados = if (certificado == null) it.certificados
                                    else listOf(certificado) + it.certificados.filter { c -> c.codigo != certificado.codigo },
                                // La felicitación sale solo la primera vez (volver a rendir no la repite)
                                certificadoNuevo = if (recienTerminado && certificado != null) certificado else it.certificadoNuevo
                            )
                        }
                    }
                    .onFailure { e ->
                        _uiState.update { it.copy(quiz = it.quiz?.copy(enviando = false), mensaje = e.message) }
                    }
            }
        }
    }

    /** Vuelve a empezar el quiz (respuestas en blanco). */
    fun reintentarQuiz() {
        val quiz = _uiState.value.quiz ?: return
        _uiState.update { it.copy(quiz = QuizEnCurso(quiz.cursoId)) }
    }

    fun cerrarQuiz() {
        _uiState.update { it.copy(quiz = null) }
    }

    /** Cierra la pantalla de felicitación y el quiz que la originó (se vuelve al detalle del curso). */
    fun cerrarFelicitacion() {
        _uiState.update { it.copy(certificadoNuevo = null, quiz = null) }
    }

    // ------------------------------ MEMBRESÍA PRO (local) ------------------------------
    fun toggleSuscripcionPro() {
        _uiState.update { it.copy(suscritoPro = !it.suscritoPro) }
    }

    // Al eliminar la cuenta se pierde la membresía Pro
    fun cancelarSuscripcionPro() {
        _uiState.update { it.copy(suscritoPro = false) }
    }

    // ------------------------------ UI ------------------------------
    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun loginSolicitudAtendida() {
        _uiState.update { it.copy(pedirLogin = false) }
    }

    private fun usuarioOPedirLogin(): Long? {
        val id = _uiState.value.usuarioId
        if (id == null) _uiState.update { it.copy(pedirLogin = true) }
        return id
    }

    private fun actualizarInscripciones(inscripciones: Map<Int, InscripcionCurso>) {
        _uiState.update { it.copy(inscripciones = inscripciones, cursos = fusionar(catalogo, inscripciones)) }
    }

    companion object {
        const val MENSAJE_CURSO_TERMINADO = "¡Felicitaciones! Terminaste el curso."
        const val MENSAJE_QUIZ_DISPONIBLE = "Completaste todas las lecciones. Rinde el quiz final para terminar el curso."
    }

    // Marca como completadas las lecciones que el servidor tiene registradas para cada curso
    private fun fusionar(
        cursos: List<CursoGastronomico>,
        inscripciones: Map<Int, InscripcionCurso>
    ): List<CursoGastronomico> = cursos.map { curso ->
        val completadas = inscripciones[curso.id]?.leccionesCompletadas.orEmpty()
        curso.copy(lecciones = curso.lecciones.map { it.copy(completada = it.id in completadas) })
    }
}
