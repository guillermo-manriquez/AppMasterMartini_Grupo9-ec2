package cl.duoc.mastermartini.cursos.service;

import java.util.ArrayList;
import java.util.List;

import cl.duoc.mastermartini.cursos.exception.ConflictoException;
import cl.duoc.mastermartini.cursos.exception.ValidacionException;
import cl.duoc.mastermartini.cursos.model.Pregunta;

/**
 * Corrección del quiz final. Vive solo en el servidor: la app nunca recibe las respuestas correctas.
 * Se aprueba con al menos 60% de respuestas correctas (con 5 preguntas: 3 correctas = 60% = aprobado).
 */
public final class CorreccionQuiz {

    public static final int PORCENTAJE_APROBACION = 60;

    /** detalle.get(i) = true si la pregunta i (en orden por número) se respondió bien. */
    public record Resultado(int correctas, int total, int porcentaje, boolean aprobado, List<Boolean> detalle) {
    }

    private CorreccionQuiz() {
    }

    /**
     * @param preguntas  preguntas del curso, ordenadas por número
     * @param respuestas índice de la opción elegida para cada pregunta, en el mismo orden
     */
    public static Resultado corregir(List<Pregunta> preguntas, List<Integer> respuestas) {
        if (preguntas.isEmpty()) {
            throw new ConflictoException("Este curso no tiene quiz");
        }
        if (respuestas.size() != preguntas.size()) {
            throw new ValidacionException("Debes responder las " + preguntas.size() + " preguntas del quiz");
        }
        List<Boolean> detalle = new ArrayList<>();
        int correctas = 0;
        for (int i = 0; i < preguntas.size(); i++) {
            Pregunta pregunta = preguntas.get(i);
            Integer respuesta = respuestas.get(i);
            if (respuesta == null || respuesta < 0 || respuesta >= pregunta.listaOpciones().size()) {
                throw new ValidacionException("La respuesta de la pregunta " + pregunta.getNumero() + " no es válida");
            }
            boolean correcta = respuesta.equals(pregunta.getRespuestaCorrecta());
            detalle.add(correcta);
            if (correcta) {
                correctas++;
            }
        }
        int total = preguntas.size();
        // Comparación con enteros (sin redondeos): correctas/total >= 60/100
        boolean aprobado = correctas * 100 >= PORCENTAJE_APROBACION * total;
        return new Resultado(correctas, total, correctas * 100 / total, aprobado, detalle);
    }
}
