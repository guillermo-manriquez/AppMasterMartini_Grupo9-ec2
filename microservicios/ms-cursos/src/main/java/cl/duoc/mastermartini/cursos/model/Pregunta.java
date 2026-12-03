package cl.duoc.mastermartini.cursos.model;

import java.util.Arrays;
import java.util.List;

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
 * Pregunta de opción múltiple del quiz final de un curso (tabla "preguntas").
 * La respuesta correcta nunca sale del servidor: la corrección la hace CorreccionQuiz.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "preguntas")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 300)
    private String enunciado;

    // Una opción por línea
    @Column(nullable = false, columnDefinition = "TEXT")
    private String opciones;

    // Índice (desde 0) de la opción correcta
    @Column(nullable = false)
    private Integer respuestaCorrecta;

    public List<String> listaOpciones() {
        return Arrays.asList(opciones.split("\n"));
    }
}
