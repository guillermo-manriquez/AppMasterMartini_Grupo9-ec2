package cl.duoc.mastermartini.recetas.dto;

import java.time.LocalDateTime;

import cl.duoc.mastermartini.recetas.model.Receta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lo que devuelve la API al consultar una receta.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecetaResponse {

    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Integer porciones;
    private Integer tiempoMinutos;
    private String dificultad;
    private String ingredientes;
    private String pasos;
    private String productoMartini;
    private String autorNombre;
    private Long autorId;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    // Convierte la entidad en el DTO de respuesta
    public static RecetaResponse desde(Receta r) {
        return new RecetaResponse(
                r.getId(), r.getTitulo(), r.getDescripcion(), r.getCategoria(),
                r.getPorciones(), r.getTiempoMinutos(), r.getDificultad(),
                r.getIngredientes(), r.getPasos(), r.getProductoMartini(),
                r.getAutorNombre(), r.getAutorId(),
                r.getFechaCreacion(), r.getFechaActualizacion());
    }
}
