package cl.duoc.mastermartini.cursos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Módulo de un curso (tabla "modulos"): agrupa lecciones. Las lecciones lo referencian por su número.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Modulo {

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 150)
    private String titulo;
}
