package mastermartini.cursos.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
