package mastermartini.cursos.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizRequest {

    @NotEmpty(message = "Debes enviar las respuestas del quiz")
    private List<Integer> respuestas;

    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String usuarioNombre;

    public QuizRequest(List<Integer> respuestas) {
        this.respuestas = respuestas;
    }
}
