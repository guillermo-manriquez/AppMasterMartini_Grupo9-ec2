package cl.duoc.mastermartini.cursos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import cl.duoc.mastermartini.cursos.DatosPrueba;
import cl.duoc.mastermartini.cursos.exception.ConflictoException;
import cl.duoc.mastermartini.cursos.exception.ValidacionException;
import cl.duoc.mastermartini.cursos.model.Pregunta;

/**
 * Corrección del quiz: aprobado, reprobado y el límite exacto del 60%.
 * El quiz de ejemplo tiene 5 preguntas con respuestas correctas [0, 1, 2, 3, 0].
 */
class CorreccionQuizTest {

    private final List<Pregunta> preguntas = DatosPrueba.curso().getPreguntas();

    @Test
    void todasCorrectasApruebaCon100() {
        CorreccionQuiz.Resultado r = CorreccionQuiz.corregir(preguntas, DatosPrueba.RESPUESTAS_CORRECTAS);

        assertThat(r.correctas()).isEqualTo(5);
        assertThat(r.porcentaje()).isEqualTo(100);
        assertThat(r.aprobado()).isTrue();
        assertThat(r.detalle()).containsOnly(true);
    }

    @Test
    void limiteExactoTresDeCincoEs60YAprueba() {
        // 3 correctas (las 3 primeras) y 2 incorrectas
        CorreccionQuiz.Resultado r = CorreccionQuiz.corregir(preguntas, List.of(0, 1, 2, 0, 1));

        assertThat(r.correctas()).isEqualTo(3);
        assertThat(r.porcentaje()).isEqualTo(60);
        assertThat(r.aprobado()).isTrue();
        assertThat(r.detalle()).containsExactly(true, true, true, false, false);
    }

    @Test
    void dosDeCincoEs40YReprueba() {
        CorreccionQuiz.Resultado r = CorreccionQuiz.corregir(preguntas, List.of(0, 1, 0, 0, 1));

        assertThat(r.correctas()).isEqualTo(2);
        assertThat(r.porcentaje()).isEqualTo(40);
        assertThat(r.aprobado()).isFalse();
    }

    @Test
    void ningunaCorrectaReprueba() {
        CorreccionQuiz.Resultado r = CorreccionQuiz.corregir(preguntas, List.of(3, 3, 3, 0, 3));

        assertThat(r.porcentaje()).isZero();
        assertThat(r.aprobado()).isFalse();
    }

    @Test
    void conTresPreguntasElLimiteSeRedondeaHaciaArriba() {
        // Con 3 preguntas, 2 correctas = 66% (aprueba) y 1 correcta = 33% (reprueba)
        List<Pregunta> tres = preguntas.subList(0, 3);

        assertThat(CorreccionQuiz.corregir(tres, List.of(0, 1, 0)).aprobado()).isTrue();
        assertThat(CorreccionQuiz.corregir(tres, List.of(0, 0, 0)).aprobado()).isFalse();
    }

    @Test
    void cantidadDeRespuestasDistintaLanza400() {
        assertThatThrownBy(() -> CorreccionQuiz.corregir(preguntas, List.of(0, 1, 2)))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("Debes responder las 5 preguntas del quiz");
    }

    @Test
    void respuestaFueraDeRangoONulaLanza400() {
        assertThatThrownBy(() -> CorreccionQuiz.corregir(preguntas, List.of(0, 1, 2, 3, 4)))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("La respuesta de la pregunta 5 no es válida");
        assertThatThrownBy(() -> CorreccionQuiz.corregir(preguntas, Arrays.asList(0, null, 2, 3, 0)))
                .isInstanceOf(ValidacionException.class);
    }

    @Test
    void cursoSinQuizLanza409() {
        assertThatThrownBy(() -> CorreccionQuiz.corregir(List.of(), List.of(0)))
                .isInstanceOf(ConflictoException.class);
    }
}
