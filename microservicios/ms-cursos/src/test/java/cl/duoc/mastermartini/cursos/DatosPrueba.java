package cl.duoc.mastermartini.cursos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.mastermartini.cursos.dto.CursoRequest;
import cl.duoc.mastermartini.cursos.dto.LeccionRequest;
import cl.duoc.mastermartini.cursos.model.Curso;
import cl.duoc.mastermartini.cursos.model.Especialidad;
import cl.duoc.mastermartini.cursos.model.Inscripcion;
import cl.duoc.mastermartini.cursos.model.Leccion;
import cl.duoc.mastermartini.cursos.model.Modulo;
import cl.duoc.mastermartini.cursos.model.Pregunta;

/**
 * Datos de ejemplo compartidos por las pruebas.
 */
public final class DatosPrueba {

    private DatosPrueba() {
    }

    // Respuestas correctas del quiz de ejemplo (5 preguntas, 4 opciones cada una)
    public static final List<Integer> RESPUESTAS_CORRECTAS = List.of(0, 1, 2, 3, 0);

    // Curso 1 con 3 lecciones (ids 101, 102, 103), 2 módulos y un quiz de 5 preguntas
    public static Curso curso() {
        Curso c = new Curso();
        c.setId(1L);
        c.setModuloNumero(1);
        c.setTitulo("Bombonería de Autor");
        c.setEspecialidades("CHOCOLATERIA,PASTELERIA_VITRINA");
        c.setNivel("Intermedio");
        c.setChef("Chef Matteo Rossi");
        c.setDuracion("3h 20m");
        c.setResumen("Templado y ganaches");
        c.setImagen("curso_bombones_finitos");
        c.setPrecio(0);
        c.setRating(5.0);
        c.setReviewsCount(2431);
        c.setColorBadge("#5C3828");
        for (int n = 1; n <= 3; n++) {
            Leccion l = new Leccion();
            l.setId(100L + n);
            l.setNumero(n);
            l.setTitulo("Lección " + n);
            l.setDuracionTexto("10 mins");
            l.setModulo(n == 3 ? 2 : 1);
            c.agregarLeccion(l);
        }
        c.getModulos().add(new Modulo(1, "Fundamentos"));
        c.getModulos().add(new Modulo(2, "Práctica"));
        for (int n = 1; n <= 5; n++) {
            Pregunta p = new Pregunta();
            p.setId(10L + n);
            p.setNumero(n);
            p.setEnunciado("Pregunta " + n);
            p.setOpciones("A\nB\nC\nD");
            p.setRespuestaCorrecta(RESPUESTAS_CORRECTAS.get(n - 1));
            c.agregarPregunta(p);
        }
        return c;
    }

    public static Inscripcion inscripcion(Curso curso) {
        Inscripcion i = new Inscripcion();
        i.setId(5L);
        i.setUsuarioId(3L);
        i.setCurso(curso);
        i.setFechaInscripcion(LocalDateTime.of(2026, 12, 1, 10, 0));
        return i;
    }

    public static CursoRequest cursoRequest() {
        List<LeccionRequest> lecciones = new ArrayList<>();
        lecciones.add(LeccionRequest.builder().numero(1).titulo("Temperatura óptima").duracionTexto("12 mins").build());
        lecciones.add(LeccionRequest.builder().numero(2).titulo("Batido y volumen").duracionTexto("19 mins").build());
        return CursoRequest.builder()
                .moduloNumero(8).titulo("Entremets con Decor Up")
                .especialidades(List.of(Especialidad.PASTELERIA_VITRINA))
                .nivel("Básico").chef("Chef Sofía Lombardi").resumen("Montado estable")
                .precio(4990).rating(4.5).reviewsCount(10).colorBadge("#00695C")
                .lecciones(lecciones)
                .build();
    }
}
