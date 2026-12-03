package cl.duoc.mastermartini.cursos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import cl.duoc.mastermartini.cursos.dto.CertificadoResponse;
import cl.duoc.mastermartini.cursos.dto.CursoResponse;
import cl.duoc.mastermartini.cursos.dto.InscripcionResponse;
import cl.duoc.mastermartini.cursos.dto.LeccionResponse;
import cl.duoc.mastermartini.cursos.dto.ResultadoQuizResponse;
import cl.duoc.mastermartini.cursos.exception.ConflictoException;
import cl.duoc.mastermartini.cursos.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.cursos.model.Pregunta;
import cl.duoc.mastermartini.cursos.repository.CursoRepository;
import cl.duoc.mastermartini.cursos.service.CertificadoService;
import cl.duoc.mastermartini.cursos.service.CursoService;
import cl.duoc.mastermartini.cursos.service.InscripcionService;

/**
 * Prueba de integración: levanta la aplicación con H2 en memoria, aplica las migraciones Flyway
 * (V1 esquema, V2 semilla, V3 ratings/portadas, V4 módulos/contenido/quiz, V5 certificados) y recorre el flujo completo.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cursos_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.show-sql=false"
})
class CursosIntegracionTest {

    @Autowired
    private CursoService cursoService;

    @Autowired
    private InscripcionService inscripcionService;

    @Autowired
    private CertificadoService certificadoService;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private TransactionTemplate transaccion;

    @Test
    void datosSemillaCompletos() {
        List<CursoResponse> cursos = cursoService.listar();
        assertThat(cursos).hasSize(7);
        assertThat(cursos.stream().mapToInt(CursoResponse::getLeccionesCount).sum()).isEqualTo(38);
        assertThat(cursos.get(0).getLecciones()).extracting(LeccionResponse::getId)
                .containsExactly(101L, 102L, 103L, 104L, 105L, 106L);
        assertThat(cursos.get(2).getEspecialidades())
                .containsExactly("BOLLERIA", "MASAS_DE_HOJA", "PRODUCTOS_DE_HORNEO");
        assertThat(cursos.get(2).getPrecio()).isEqualTo(7990);

        // V3: ratings variados, portadas propias y precio original del curso con descuento
        assertThat(cursos).extracting(CursoResponse::getRating).doesNotHaveDuplicates();
        assertThat(cursos.get(3).getImagen()).isEqualTo("curso_gelato_orasi");
        assertThat(cursos.get(6).getImagen()).isEqualTo("curso_mousse_bravocrem");
        assertThat(cursos.get(4).getPrecioOriginal()).isEqualTo(14290);

        // V4: cada curso tiene 2-3 módulos, 5 preguntas, y todas las lecciones tienen contenido real
        for (CursoResponse c : cursos) {
            assertThat(c.getModulos()).hasSizeBetween(2, 3);
            assertThat(c.getPreguntas()).hasSize(5).allSatisfy(p -> assertThat(p.getOpciones()).hasSize(4));
            List<Integer> numerosModulo = c.getModulos().stream().map(m -> m.getNumero()).toList();
            assertThat(c.getLecciones()).allSatisfy(l -> {
                assertThat(l.getContenido()).isNotBlank().doesNotContain("en preparación").contains("# Objetivo");
                assertThat(numerosModulo).contains(l.getModulo());
            });
            // todos los módulos tienen al menos una lección
            assertThat(c.getLecciones()).extracting(LeccionResponse::getModulo).containsAll(numerosModulo);
        }
    }

    @Test
    void flujoCompletoLeccionesQuizReprobadoYAprobado() {
        InscripcionResponse inscripcion = inscripcionService.inscribir(4L, 77L);

        // El quiz no se puede rendir con lecciones pendientes
        Long id = inscripcion.getId();
        assertThatThrownBy(() -> inscripcionService.enviarQuiz(id, List.of(0, 0, 0, 0, 0), null))
                .isInstanceOf(ConflictoException.class);

        for (long leccionId = 401; leccionId <= 404; leccionId++) {
            inscripcion = inscripcionService.completarLeccion(id, leccionId);
        }
        // Todas las lecciones completas: quiz disponible, pero el curso aún no termina
        assertThat(inscripcion.getPorcentaje()).isEqualTo(100);
        assertThat(inscripcion.isQuizDisponible()).isTrue();
        assertThat(inscripcion.isTerminada()).isFalse();

        List<Integer> correctas = respuestasCorrectas(4L);
        List<Integer> incorrectas = correctas.stream().map(r -> (r + 1) % 4).toList();

        ResultadoQuizResponse reprobado = inscripcionService.enviarQuiz(id, incorrectas, "Ana Pérez");
        assertThat(reprobado.isAprobado()).isFalse();
        assertThat(reprobado.getPorcentaje()).isZero();
        assertThat(reprobado.getInscripcion().isTerminada()).isFalse();
        assertThat(reprobado.getCertificado()).isNull();
        assertThat(certificadoService.listarPorUsuario(77L)).isEmpty();

        ResultadoQuizResponse aprobado = inscripcionService.enviarQuiz(id, correctas, "Ana Pérez");
        assertThat(aprobado.isAprobado()).isTrue();
        assertThat(aprobado.getPorcentaje()).isEqualTo(100);
        assertThat(aprobado.getInscripcion().isTerminada()).isTrue();

        // Se guardó: al listar las inscripciones del usuario se ve terminada y con el quiz aprobado
        InscripcionResponse guardada = inscripcionService.listarPorUsuario(77L).get(0);
        assertThat(guardada.isTerminada()).isTrue();
        assertThat(guardada.isQuizAprobado()).isTrue();
        assertThat(guardada.getQuizPorcentaje()).isEqualTo(100);

        // M14: aprobar emitió el certificado, con el nombre enviado y los datos del curso
        CertificadoResponse certificado = aprobado.getCertificado();
        assertThat(certificado).isNotNull();
        assertThat(certificado.getCodigo()).matches("MM-[2-9A-HJKMNP-Z]{4}-[2-9A-HJKMNP-Z]{4}");
        assertThat(certificado.getUsuarioNombre()).isEqualTo("Ana Pérez");
        assertThat(certificado.getCursoId()).isEqualTo(4L);
        assertThat(certificado.getChef()).isNotBlank();
        assertThat(certificado.getHoras()).isPositive();

        // Rendir el quiz otra vez (y volver a completar una lección) no duplica el certificado
        ResultadoQuizResponse otraVez = inscripcionService.enviarQuiz(id, correctas, "Otro Nombre");
        inscripcionService.completarLeccion(id, 401L);
        assertThat(otraVez.getCertificado().getCodigo()).isEqualTo(certificado.getCodigo());
        assertThat(certificadoService.listarPorUsuario(77L)).extracting(CertificadoResponse::getCodigo)
                .containsExactly(certificado.getCodigo());

        // Verificación pública: el código existe (también en minúsculas) y uno inventado da 404
        assertThat(certificadoService.verificar(certificado.getCodigo().toLowerCase()).getUsuarioNombre())
                .isEqualTo("Ana Pérez");
        assertThatThrownBy(() -> certificadoService.verificar("MM-0000-0000"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    // @Transactional: se deshace al terminar, para no dejar un octavo curso a la otra prueba
    @Test
    @Transactional
    void crearCursoDespuesDeLaSemillaNoChocaConLosIds() {
        CursoResponse nuevo = cursoService.crear(DatosPrueba.cursoRequest());

        assertThat(nuevo.getId()).isGreaterThan(7L);
        assertThat(nuevo.getLecciones()).allSatisfy(l -> assertThat(l.getId()).isGreaterThan(705L));
    }

    // Las respuestas correctas no salen por la API: se leen directo de la base para la prueba
    private List<Integer> respuestasCorrectas(Long cursoId) {
        return transaccion.execute(estado -> cursoRepository.findById(cursoId).orElseThrow()
                .getPreguntas().stream().map(Pregunta::getRespuestaCorrecta).toList());
    }
}
