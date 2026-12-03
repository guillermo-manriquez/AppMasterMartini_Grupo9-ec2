package cl.duoc.mastermartini.cursos.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo de POST /api/inscripciones/{id}/quiz: el índice (desde 0) de la opción elegida
 * en cada pregunta, en orden por número. Ej: {"respuestas":[2,0,1,3,1], "usuarioNombre":"Valentina Soto"}
 * usuarioNombre es opcional: es el nombre que se imprime en el certificado si el quiz termina el curso
 * (ms-cursos no consulta ms-usuarios).
 */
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
