package cl.duoc.mastermartini.recetas.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Receta técnica publicada desde la app (tabla "recetas").
 * Los nombres camelCase se guardan como snake_case (ej: tiempoMinutos -> tiempo_minutos).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "recetas")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, length = 50)
    private String categoria;

    private Integer porciones;

    private Integer tiempoMinutos;

    @Column(length = 20)
    private String dificultad;

    // Un ingrediente por línea
    @Column(nullable = false, columnDefinition = "TEXT")
    private String ingredientes;

    // Un paso por línea
    @Column(nullable = false, columnDefinition = "TEXT")
    private String pasos;

    @Column(length = 80)
    private String productoMartini;

    @Column(length = 100)
    private String autorNombre;

    // Id del usuario en ms-usuarios (puede ser null)
    private Long autorId;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;
}
