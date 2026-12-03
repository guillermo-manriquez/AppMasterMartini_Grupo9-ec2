package cl.duoc.mastermartini.cursos.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo de POST /api/cursos/{id}/inscripciones: {"usuarioId": 3}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionRequest {

    @NotNull(message = "El usuarioId es obligatorio")
    @Positive(message = "El usuarioId debe ser positivo")
    private Long usuarioId;
}
