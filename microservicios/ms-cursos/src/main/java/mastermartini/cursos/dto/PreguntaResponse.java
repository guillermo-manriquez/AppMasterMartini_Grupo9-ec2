package mastermartini.cursos.dto;

import java.util.List;

import mastermartini.cursos.model.Pregunta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaResponse {

    private Long id;
    private Integer numero;
    private String enunciado;
    private List<String> opciones;

    public static PreguntaResponse desde(Pregunta p) {
        return new PreguntaResponse(p.getId(), p.getNumero(), p.getEnunciado(), p.listaOpciones());
    }
}
