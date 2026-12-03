package cl.duoc.mastermartini.cursos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.mastermartini.cursos.DatosPrueba;
import cl.duoc.mastermartini.cursos.dto.CursoRequest;
import cl.duoc.mastermartini.cursos.dto.CursoResponse;
import cl.duoc.mastermartini.cursos.dto.LeccionRequest;
import cl.duoc.mastermartini.cursos.dto.ModuloDto;
import cl.duoc.mastermartini.cursos.exception.ConflictoException;
import cl.duoc.mastermartini.cursos.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.cursos.exception.ValidacionException;
import cl.duoc.mastermartini.cursos.model.Curso;
import cl.duoc.mastermartini.cursos.model.Especialidad;
import cl.duoc.mastermartini.cursos.repository.CursoRepository;
import cl.duoc.mastermartini.cursos.repository.InscripcionRepository;

/**
 * Pruebas unitarias de CursoService: los repositorios son mocks de Mockito.
 */
@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoRepository repo;

    @Mock
    private InscripcionRepository inscripcionRepo;

    @InjectMocks
    private CursoService service;

    @Test
    void listarDevuelveCursosConLecciones() {
        when(repo.findAllByOrderByModuloNumeroAscIdAsc()).thenReturn(List.of(DatosPrueba.curso()));

        List<CursoResponse> resultado = service.listar();

        assertThat(resultado).hasSize(1);
        CursoResponse c = resultado.get(0);
        assertThat(c.getEspecialidades()).containsExactly("CHOCOLATERIA", "PASTELERIA_VITRINA");
        assertThat(c.getLeccionesCount()).isEqualTo(3);
        assertThat(c.isEsGratuito()).isTrue();
    }

    @Test
    void obtenerExistente() {
        when(repo.findById(1L)).thenReturn(Optional.of(DatosPrueba.curso()));

        CursoResponse c = service.obtener(1L);

        assertThat(c.getTitulo()).isEqualTo("Bombonería de Autor");
        assertThat(c.getLecciones()).extracting("id").containsExactly(101L, 102L, 103L);
    }

    @Test
    void obtenerInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(9L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Curso con id 9 no encontrado");
    }

    @Test
    void crearGuardaCursoYLecciones() {
        when(repo.save(any(Curso.class))).thenAnswer(inv -> {
            Curso c = inv.getArgument(0);
            c.setId(8L);
            return c;
        });

        CursoResponse c = service.crear(DatosPrueba.cursoRequest());

        assertThat(c.getId()).isEqualTo(8L);
        assertThat(c.getEspecialidades()).containsExactly("PASTELERIA_VITRINA");
        assertThat(c.isEsGratuito()).isFalse();
        assertThat(c.getLecciones()).extracting("titulo").containsExactly("Temperatura óptima", "Batido y volumen");
    }

    @Test
    void crearSinModulosUsaUnModuloPorDefecto() {
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoResponse c = service.crear(DatosPrueba.cursoRequest());

        assertThat(c.getModulos()).extracting(ModuloDto::getNumero).containsExactly(1);
        assertThat(c.getLecciones()).allSatisfy(l -> assertThat(l.getModulo()).isEqualTo(1));
    }

    @Test
    void crearConModulosYLeccionesRepartidas() {
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));
        CursoRequest req = DatosPrueba.cursoRequest();
        req.setModulos(List.of(new ModuloDto(1, "Base"), new ModuloDto(2, "Decoración")));
        req.getLecciones().get(1).setModulo(2);
        req.getLecciones().get(1).setVideo("video_demo");

        CursoResponse c = service.crear(req);

        assertThat(c.getModulos()).extracting(ModuloDto::getTitulo).containsExactly("Base", "Decoración");
        assertThat(c.getLecciones().get(1).getModulo()).isEqualTo(2);
        assertThat(c.getLecciones().get(1).getVideo()).isEqualTo("video_demo");
    }

    @Test
    void leccionEnModuloInexistenteLanza400() {
        CursoRequest req = DatosPrueba.cursoRequest();
        req.getLecciones().get(0).setModulo(3);

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("La lección 1 apunta al módulo 3, que no existe");
        verify(repo, never()).save(any());
    }

    @Test
    void modulosRepetidosLanza400() {
        CursoRequest req = DatosPrueba.cursoRequest();
        req.setModulos(List.of(new ModuloDto(1, "A"), new ModuloDto(1, "B")));

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("Hay dos módulos con el número 1");
    }

    @Test
    void actualizarSinModulosConservaLosActualesYElQuiz() {
        Curso existente = DatosPrueba.curso(); // módulos 1 y 2, quiz de 5 preguntas
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoResponse c = service.actualizar(1L, DatosPrueba.cursoRequest());

        assertThat(c.getModulos()).hasSize(2);
        assertThat(c.getPreguntas()).hasSize(5);
    }

    @Test
    void crearConNumerosDeLeccionRepetidosLanza400() {
        CursoRequest req = DatosPrueba.cursoRequest();
        req.getLecciones().get(1).setNumero(1);

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("Hay dos lecciones con el número 1");
        verify(repo, never()).save(any());
    }

    @Test
    void actualizarSincronizaLeccionesPorNumero() {
        Curso existente = DatosPrueba.curso(); // lecciones 1, 2, 3 (ids 101, 102, 103)
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        // Se edita la 1, se elimina la 2 y la 3, y se agrega la 4
        CursoRequest req = DatosPrueba.cursoRequest();
        req.setEspecialidades(List.of(Especialidad.CHOCOLATERIA, Especialidad.CHOCOLATERIA));
        req.setLecciones(List.of(
                LeccionRequest.builder().numero(4).titulo("Nueva").build(),
                LeccionRequest.builder().numero(1).titulo("Editada").build()));

        CursoResponse c = service.actualizar(1L, req);

        assertThat(c.getTitulo()).isEqualTo("Entremets con Decor Up");
        assertThat(c.getEspecialidades()).containsExactly("CHOCOLATERIA");
        assertThat(c.getLecciones()).extracting("numero").containsExactly(1, 4);
        assertThat(c.getLecciones().get(0).getId()).isEqualTo(101L); // conserva el id
        assertThat(c.getLecciones().get(0).getTitulo()).isEqualTo("Editada");
        assertThat(c.getLecciones().get(1).getId()).isNull(); // nueva, la base le asigna id
    }

    @Test
    void actualizarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(9L, DatosPrueba.cursoRequest()))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void eliminarSinInscripciones() {
        Curso existente = DatosPrueba.curso();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(inscripcionRepo.existsByCursoId(1L)).thenReturn(false);

        service.eliminar(1L);

        verify(repo).delete(existente);
    }

    @Test
    void eliminarConInscripcionesLanza409() {
        when(repo.findById(1L)).thenReturn(Optional.of(DatosPrueba.curso()));
        when(inscripcionRepo.existsByCursoId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.eliminar(1L))
                .isInstanceOf(ConflictoException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void eliminarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(9L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).delete(any());
    }
}
