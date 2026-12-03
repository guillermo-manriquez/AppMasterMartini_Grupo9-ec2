package cl.duoc.mastermartini.cursos.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resultado de rendir el quiz. "detalle" dice qué preguntas se respondieron bien (sin revelar la correcta),
 * e "inscripcion" trae el estado actualizado (terminada si aprobó).
 * "certificado" viene solo si la inscripción está terminada (null si no).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoQuizResponse {

    private int correctas;
    private int total;
    private int porcentaje;
    private boolean aprobado;
    private List<Boolean> detalle;
    private InscripcionResponse inscripcion;
    private CertificadoResponse certificado;
}
