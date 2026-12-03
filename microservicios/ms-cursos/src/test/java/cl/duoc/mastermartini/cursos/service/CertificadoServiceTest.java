package cl.duoc.mastermartini.cursos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.mastermartini.cursos.DatosPrueba;
import cl.duoc.mastermartini.cursos.dto.CertificadoResponse;
import cl.duoc.mastermartini.cursos.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.cursos.model.Certificado;
import cl.duoc.mastermartini.cursos.model.Inscripcion;
import cl.duoc.mastermartini.cursos.repository.CertificadoRepository;
import cl.duoc.mastermartini.cursos.repository.InscripcionRepository;

/**
 * Pruebas unitarias de CertificadoService: los repositorios son mocks de Mockito.
 */
@ExtendWith(MockitoExtension.class)
class CertificadoServiceTest {

    private static final LocalDateTime TERMINO = LocalDateTime.of(2026, 12, 2, 19, 0);

    @Mock
    private CertificadoRepository repo;

    @Mock
    private InscripcionRepository inscripcionRepo;

    @InjectMocks
    private CertificadoService service;

    private Inscripcion terminada() {
        Inscripcion i = DatosPrueba.inscripcion(DatosPrueba.curso());
        i.setFechaTermino(TERMINO);
        return i;
    }

    private Certificado existente() {
        Certificado c = new Certificado();
        c.setId(1L);
        c.setCodigo("MM-ABCD-EFGH");
        c.setInscripcionId(5L);
        c.setUsuarioId(3L);
        c.setUsuarioNombre("Valentina Soto");
        c.setCursoId(1L);
        c.setCursoTitulo("Bombonería de Autor");
        c.setChef("Chef Matteo Rossi");
        c.setHoras(3);
        c.setFechaEmision(TERMINO);
        return c;
    }

    @Test
    void emitirCreaElCertificadoConLosDatosDelCursoYDelUsuario() {
        when(repo.findByInscripcionId(5L)).thenReturn(Optional.empty());
        when(repo.existsByCodigo(anyString())).thenReturn(false);
        when(repo.save(any(Certificado.class))).thenAnswer(inv -> inv.getArgument(0));

        CertificadoResponse r = service.emitir(terminada(), "  Valentina Soto ");

        assertThat(r.getCodigo()).matches("MM-[2-9A-HJKMNP-Z]{4}-[2-9A-HJKMNP-Z]{4}");
        assertThat(r.getUsuarioId()).isEqualTo(3L);
        assertThat(r.getUsuarioNombre()).isEqualTo("Valentina Soto");
        assertThat(r.getCursoId()).isEqualTo(1L);
        assertThat(r.getCursoTitulo()).isEqualTo("Bombonería de Autor");
        assertThat(r.getChef()).isEqualTo("Chef Matteo Rossi");
        assertThat(r.getHoras()).isEqualTo(3); // "3h 20m"
        assertThat(r.getFechaEmision()).isEqualTo(TERMINO);
    }

    @Test
    void emitirDosVecesDevuelveElMismoSinDuplicar() {
        when(repo.findByInscripcionId(5L)).thenReturn(Optional.of(existente()));

        CertificadoResponse r = service.emitir(terminada(), "Otro Nombre");

        assertThat(r.getCodigo()).isEqualTo("MM-ABCD-EFGH");
        assertThat(r.getUsuarioNombre()).isEqualTo("Valentina Soto");
        verify(repo, never()).save(any());
    }

    @Test
    void emitirSinNombreUsaElNombrePorDefecto() {
        when(repo.findByInscripcionId(5L)).thenReturn(Optional.empty());
        when(repo.existsByCodigo(anyString())).thenReturn(false);
        when(repo.save(any(Certificado.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.emitir(terminada(), null).getUsuarioNombre()).isEqualTo(CertificadoService.NOMBRE_POR_DEFECTO);
        assertThat(service.emitir(terminada(), "   ").getUsuarioNombre()).isEqualTo(CertificadoService.NOMBRE_POR_DEFECTO);
    }

    @Test
    void siElCodigoYaExisteGeneraOtro() {
        when(repo.findByInscripcionId(5L)).thenReturn(Optional.empty());
        when(repo.existsByCodigo(anyString())).thenReturn(true, false);
        when(repo.save(any(Certificado.class))).thenAnswer(inv -> inv.getArgument(0));

        service.emitir(terminada(), "Valentina Soto");

        verify(repo, times(2)).existsByCodigo(anyString());
    }

    @Test
    void listarEmiteLosQueFaltanDeCursosTerminadosYNoLosEnCurso() {
        Inscripcion sinCertificado = terminada();
        Inscripcion enCurso = DatosPrueba.inscripcion(DatosPrueba.curso());
        enCurso.setId(6L);
        when(inscripcionRepo.findByUsuarioIdOrderByFechaInscripcionDescIdDesc(3L))
                .thenReturn(List.of(sinCertificado, enCurso));
        when(repo.findByInscripcionId(5L)).thenReturn(Optional.empty());
        when(repo.existsByCodigo(anyString())).thenReturn(false);
        when(repo.save(any(Certificado.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findByUsuarioIdOrderByFechaEmisionDescIdDesc(3L)).thenReturn(List.of(existente()));

        List<CertificadoResponse> lista = service.listarPorUsuario(3L);

        ArgumentCaptor<Certificado> guardado = ArgumentCaptor.forClass(Certificado.class);
        verify(repo).save(guardado.capture()); // solo uno: la inscripción en curso no tiene certificado
        assertThat(guardado.getValue().getInscripcionId()).isEqualTo(5L);
        assertThat(lista).extracting(CertificadoResponse::getCodigo).containsExactly("MM-ABCD-EFGH");
    }

    @Test
    void listarNoReemiteLosQueYaExisten() {
        when(inscripcionRepo.findByUsuarioIdOrderByFechaInscripcionDescIdDesc(3L)).thenReturn(List.of(terminada()));
        when(repo.findByInscripcionId(5L)).thenReturn(Optional.of(existente()));
        when(repo.findByUsuarioIdOrderByFechaEmisionDescIdDesc(3L)).thenReturn(List.of(existente()));

        assertThat(service.listarPorUsuario(3L)).hasSize(1);
        verify(repo, never()).save(any());
    }

    @Test
    void verificarCodigoExistenteSinImportarMayusculasNiEspacios() {
        when(repo.findByCodigo("MM-ABCD-EFGH")).thenReturn(Optional.of(existente()));

        CertificadoResponse r = service.verificar(" mm-abcd-efgh ");

        assertThat(r.getUsuarioNombre()).isEqualTo("Valentina Soto");
    }

    @Test
    void verificarCodigoInexistenteLanza404() {
        when(repo.findByCodigo("MM-0000-0000")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.verificar("MM-0000-0000"))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe un certificado con el código MM-0000-0000");
    }

    @Test
    void horasRedondeaLaDuracionDelCurso() {
        assertThat(CertificadoService.horas("3h 20m")).isEqualTo(3);
        assertThat(CertificadoService.horas("2h 30m")).isEqualTo(3);
        assertThat(CertificadoService.horas("5h 30m")).isEqualTo(6);
        assertThat(CertificadoService.horas("4h")).isEqualTo(4);
        assertThat(CertificadoService.horas("45m")).isEqualTo(1);
        assertThat(CertificadoService.horas("10m")).isEqualTo(1);   // nunca baja de 1
        assertThat(CertificadoService.horas(null)).isEqualTo(1);
        assertThat(CertificadoService.horas("sin dato")).isEqualTo(1);
    }
}
