package cl.duoc.mastermartini.recetas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Datos que envía la app para crear o editar una receta.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecetaRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 120, message = "El título debe tener entre 3 y 120 caracteres")
    private String titulo;

    private String descripcion;

    @NotBlank(message = "La categoría es obligatoria")
    @Size(max = 50, message = "La categoría no puede superar 50 caracteres")
    private String categoria;

    @Min(value = 1, message = "Las porciones deben ser al menos 1")
    private Integer porciones;

    @Min(value = 1, message = "El tiempo debe ser al menos 1 minuto")
    private Integer tiempoMinutos;

    @Size(max = 20, message = "La dificultad no puede superar 20 caracteres")
    private String dificultad;

    @NotBlank(message = "Los ingredientes son obligatorios")
    private String ingredientes;

    @NotBlank(message = "Los pasos son obligatorios")
    private String pasos;

    @Size(max = 80, message = "El producto Martini no puede superar 80 caracteres")
    private String productoMartini;

    @Size(max = 100, message = "El nombre del autor no puede superar 100 caracteres")
    private String autorNombre;

    private Long autorId;
}
