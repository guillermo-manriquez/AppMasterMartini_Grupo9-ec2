package cl.duoc.mastermartini.cursos.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.mastermartini.cursos.dto.CertificadoResponse;
import cl.duoc.mastermartini.cursos.dto.InscripcionResponse;
import cl.duoc.mastermartini.cursos.dto.ResultadoQuizResponse;
import cl.duoc.mastermartini.cursos.exception.ConflictoException;
import cl.duoc.mastermartini.cursos.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.cursos.model.Curso;
import cl.duoc.mastermartini.cursos.model.Inscripcion;
import cl.duoc.mastermartini.cursos.model.Leccion;
import cl.duoc.mastermartini.cursos.repository.CursoRepository;
import cl.duoc.mastermartini.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;

/**
 * Inscripciones de usuarios en cursos y su progreso por lección.
 * El usuarioId es el id de ms-usuarios; este servicio no lo consulta (los microservicios son independientes).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class InscripcionService {

    private final InscripcionRepository repo;
    private final CursoRepository cursoRepo;
    private final CertificadoService certificadoService;

    public InscripcionResponse inscribir(Long cursoId, Long usuarioId) {
        Curso curso = cursoRepo.findById(cursoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Curso con id " + cursoId + " no encontrado"));
        if (repo.existsByUsuarioIdAndCursoId(usuarioId, cursoId)) {
            throw new ConflictoException("El usuario " + usuarioId + " ya está inscrito en el curso " + cursoId);
        }
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setUsuarioId(usuarioId);
        inscripcion.setCurso(curso);
        inscripcion.setFechaInscripcion(ahora());
        return InscripcionResponse.desde(repo.save(inscripcion));
    }

    @Transactional(readOnly = true)
    public List<InscripcionResponse> listarPorUsuario(Long usuarioId) {
        return repo.findByUsuarioIdOrderByFechaInscripcionDescIdDesc(usuarioId).stream()
                .map(InscripcionResponse::desde).toList();
    }

    /**
     * Marca la lección como completada (si ya lo estaba, no cambia nada).
     * El curso se termina cuando están todas las lecciones Y el quiz aprobado (ver actualizarTermino).
     */
    public InscripcionResponse completarLeccion(Long inscripcionId, Long leccionId) {
        Inscripcion inscripcion = buscar(inscripcionId);
        List<Leccion> lecciones = inscripcion.getCurso().getLecciones();
        boolean perteneceAlCurso = lecciones.stream().anyMatch(l -> l.getId().equals(leccionId));
        if (!perteneceAlCurso) {
            throw new RecursoNoEncontradoException("La lección " + leccionId + " no pertenece al curso de la inscripción");
        }

        inscripcion.getLeccionesCompletadas().add(leccionId);
        actualizarTermino(inscripcion);
        Inscripcion guardada = repo.save(inscripcion);
        certificadoSiTermino(guardada, null);
        return InscripcionResponse.desde(guardada);
    }

    /**
     * Corrige el quiz final. Solo se puede rendir con todas las lecciones completadas (si no, 409).
     * Se guarda el mejor porcentaje; al aprobar (>= 60%) la inscripción queda terminada y se emite
     * el certificado con [usuarioNombre] (si ya existía, se devuelve el mismo).
     */
    public ResultadoQuizResponse enviarQuiz(Long inscripcionId, List<Integer> respuestas, String usuarioNombre) {
        Inscripcion inscripcion = buscar(inscripcionId);
        if (!todasCompletadas(inscripcion)) {
            throw new ConflictoException("Completa todas las lecciones antes de rendir el quiz");
        }
        CorreccionQuiz.Resultado resultado = CorreccionQuiz.corregir(inscripcion.getCurso().getPreguntas(), respuestas);

        Integer mejor = inscripcion.getQuizPorcentaje();
        inscripcion.setQuizPorcentaje(mejor == null ? resultado.porcentaje() : Math.max(mejor, resultado.porcentaje()));
        if (resultado.aprobado()) {
            inscripcion.setQuizAprobado(true);
        }
        actualizarTermino(inscripcion);
        Inscripcion guardada = repo.save(inscripcion);
        CertificadoResponse certificado = certificadoSiTermino(guardada, usuarioNombre);
        return new ResultadoQuizResponse(resultado.correctas(), resultado.total(), resultado.porcentaje(),
                resultado.aprobado(), resultado.detalle(), InscripcionResponse.desde(guardada), certificado);
    }

    // Una inscripción terminada siempre tiene su certificado (emitir no lo duplica)
    private CertificadoResponse certificadoSiTermino(Inscripcion inscripcion, String usuarioNombre) {
        return inscripcion.getFechaTermino() == null ? null : certificadoService.emitir(inscripcion, usuarioNombre);
    }

    private Inscripcion buscar(Long inscripcionId) {
        return repo.findById(inscripcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Inscripción con id " + inscripcionId + " no encontrada"));
    }

    private boolean todasCompletadas(Inscripcion inscripcion) {
        return inscripcion.getCurso().getLecciones().stream()
                .allMatch(l -> inscripcion.getLeccionesCompletadas().contains(l.getId()));
    }

    // Regla de término: todas las lecciones completadas y quiz aprobado. La fecha no cambia una vez fijada.
    private void actualizarTermino(Inscripcion inscripcion) {
        if (inscripcion.getFechaTermino() == null && inscripcion.isQuizAprobado() && todasCompletadas(inscripcion)) {
            inscripcion.setFechaTermino(ahora());
        }
    }

    // Fecha actual sin milisegundos (ej: 2026-12-02T12:00:00)
    private LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
