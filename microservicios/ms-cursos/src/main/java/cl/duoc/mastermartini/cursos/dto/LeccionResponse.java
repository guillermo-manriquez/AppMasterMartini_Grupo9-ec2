package cl.duoc.mastermartini.cursos.dto;

import cl.duoc.mastermartini.cursos.model.Leccion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeccionResponse {

    private Long id;
    private Integer numero;
    private String titulo;
    private String duracionTexto;
    private String contenido;
    private Integer modulo;
    private String video;

    public static LeccionResponse desde(Leccion l) {
        return new LeccionResponse(l.getId(), l.getNumero(), l.getTitulo(), l.getDuracionTexto(), l.getContenido(),
                l.getModulo(), l.getVideo());
    }
}
