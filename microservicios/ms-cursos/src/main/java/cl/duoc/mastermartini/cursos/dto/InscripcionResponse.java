package cl.duoc.mastermartini.cursos.dto;

import java.time.LocalDateTime;
import java.util.List;

import cl.duoc.mastermartini.cursos.model.Inscripcion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Inscripción con su progreso: lecciones completadas, porcentaje y si ya terminó.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionResponse {

    private Long id;
    private Long usuarioId;
    private Long cursoId;
    private String cursoTitulo;
    private LocalDateTime fechaInscripcion;
    private List<Long> leccionesCompletadas;
    private int totalLecciones;
    private int porcentaje;
    private boolean terminada;
    private LocalDateTime fechaTermino;
    private boolean quizDisponible;   // ya completó todas las lecciones
    private boolean quizAprobado;
    private Integer quizPorcentaje;   // mejor resultado obtenido (null si no lo ha rendido)

    public static InscripcionResponse desde(Inscripcion i) {
        List<Long> completadas = i.getLeccionesCompletadas().stream().sorted().toList();
        int total = i.getCurso().getLecciones().size();
        boolean todasCompletadas = i.getCurso().getLecciones().stream()
                .allMatch(l -> i.getLeccionesCompletadas().contains(l.getId()));
        int porcentaje = total == 0 ? 0 : completadas.size() * 100 / total;
        return new InscripcionResponse(
                i.getId(), i.getUsuarioId(), i.getCurso().getId(), i.getCurso().getTitulo(),
                i.getFechaInscripcion(), completadas, total, porcentaje,
                i.getFechaTermino() != null, i.getFechaTermino(),
                todasCompletadas, i.isQuizAprobado(), i.getQuizPorcentaje());
    }
}
