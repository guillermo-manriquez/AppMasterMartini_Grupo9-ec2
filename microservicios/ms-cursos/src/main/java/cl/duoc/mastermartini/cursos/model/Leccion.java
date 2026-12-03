package cl.duoc.mastermartini.cursos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Lección de un curso (tabla "lecciones"). "numero" es su orden dentro del curso.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "lecciones")
public class Leccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 20)
    private String duracionTexto;

    @Column(columnDefinition = "TEXT")
    private String contenido;

    // Número del módulo del curso al que pertenece
    @Column(nullable = false)
    private Integer modulo = 1;

    // Nombre del video (recurso raw de la app), opcional
    @Column(length = 100)
    private String video;
}
