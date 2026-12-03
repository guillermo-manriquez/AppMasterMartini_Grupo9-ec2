package cl.duoc.mastermartini.cursos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Una lección dentro de CursoRequest. Al editar un curso, las lecciones se identifican por "numero".
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeccionRequest {

    @NotNull(message = "El número de la lección es obligatorio")
    @Min(value = 1, message = "El número de la lección debe ser al menos 1")
    private Integer numero;

    @NotBlank(message = "El título de la lección es obligatorio")
    @Size(max = 150, message = "El título de la lección no puede superar 150 caracteres")
    private String titulo;

    @Size(max = 20, message = "La duración no puede superar 20 caracteres")
    private String duracionTexto;

    private String contenido;

    // Número de módulo (si no viene, 1)
    @Min(value = 1, message = "El módulo de la lección debe ser al menos 1")
    private Integer modulo;

    @Size(max = 100, message = "El nombre del video no puede superar 100 caracteres")
    private String video;
}
