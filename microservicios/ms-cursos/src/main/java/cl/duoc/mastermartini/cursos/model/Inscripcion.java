package cl.duoc.mastermartini.cursos.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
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
 * Inscripción de un usuario (id de ms-usuarios) en un curso, con su progreso.
 * Está terminada (fechaTermino no es null) cuando completó todas las lecciones y aprobó el quiz.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inscripciones")
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Column(nullable = false)
    private LocalDateTime fechaInscripcion;

    private LocalDateTime fechaTermino;

    // Quiz final: se aprueba con >= 60%. Se guarda el mejor porcentaje obtenido.
    @Column(nullable = false)
    private boolean quizAprobado = false;

    private Integer quizPorcentaje;

    // Ids de las lecciones completadas (tabla inscripcion_lecciones)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "inscripcion_lecciones", joinColumns = @JoinColumn(name = "inscripcion_id"))
    @Column(name = "leccion_id", nullable = false)
    private Set<Long> leccionesCompletadas = new HashSet<>();
}
