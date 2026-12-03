package mastermartini.cursos.service;

import java.util.ArrayList;
import java.util.List;

import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.ValidacionException;
import mastermartini.cursos.model.Pregunta;

public final class CorreccionQuiz {

    public static final int PORCENTAJE_APROBACION = 60;

    public record Resultado(int correctas, int total, int porcentaje, boolean aprobado, List<Boolean> detalle) {
    }

    private CorreccionQuiz() {
    }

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
        boolean aprobado = correctas * 100 >= PORCENTAJE_APROBACION * total;
        return new Resultado(correctas, total, correctas * 100 / total, aprobado, detalle);
    }
}
