package cl.duoc.mastermartini.cursos.dto;

import java.time.LocalDateTime;

import cl.duoc.mastermartini.cursos.model.Certificado;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Certificado tal como lo ve la app y la verificación pública.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificadoResponse {

    private String codigo;
    private Long usuarioId;
    private String usuarioNombre;
    private Long cursoId;
    private String cursoTitulo;
    private String chef;
    private int horas;
    private LocalDateTime fechaEmision;

    public static CertificadoResponse desde(Certificado c) {
        return new CertificadoResponse(c.getCodigo(), c.getUsuarioId(), c.getUsuarioNombre(), c.getCursoId(),
                c.getCursoTitulo(), c.getChef(), c.getHoras(), c.getFechaEmision());
    }
}
