package cl.duoc.mastermartini.recetas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.mastermartini.recetas.dto.RecetaRequest;
import cl.duoc.mastermartini.recetas.dto.RecetaResponse;
import cl.duoc.mastermartini.recetas.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.recetas.model.Receta;
import cl.duoc.mastermartini.recetas.repository.RecetaRepository;

/**
 * Pruebas unitarias del servicio: el repositorio se reemplaza por un mock de Mockito.
 */
@ExtendWith(MockitoExtension.class)
class RecetaServiceTest {

    @Mock
    private RecetaRepository repo;

    @InjectMocks
    private RecetaService service;

    private Receta recetaEjemplo() {
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 20, 10, 0);
        return new Receta(1L, "Gelato de pistacho", "Cremoso", "Gelato", 10, 60, "Media",
                "Leche\nPistacho", "Mezclar\nMantecar", "OraSì", "Ana", 1L, fecha, fecha);
    }

    private RecetaRequest requestEjemplo() {
        return RecetaRequest.builder()
                .titulo("Bombones de frambuesa").categoria("Chocolatería")
                .porciones(30).tiempoMinutos(120).dificultad("Avanzada")
                .ingredientes("Chocolate\nFrambuesa").pasos("Templar\nRellenar")
                .productoMartini("Ariba").autorNombre("Ana").autorId(1L)
                .build();
    }

    @Test
    void listarSinCategoriaDevuelveTodas() {
        when(repo.findAllByOrderByFechaCreacionDescIdDesc()).thenReturn(List.of(recetaEjemplo()));

        List<RecetaResponse> resultado = service.listar(null);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTitulo()).isEqualTo("Gelato de pistacho");
    }

    @Test
    void listarConCategoriaFiltra() {
        when(repo.findByCategoriaIgnoreCaseOrderByFechaCreacionDescIdDesc("gelato"))
                .thenReturn(List.of(recetaEjemplo()));

        List<RecetaResponse> resultado = service.listar("gelato");

        assertThat(resultado).extracting(RecetaResponse::getCategoria).containsExactly("Gelato");
    }

    @Test
    void obtenerExistente() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));

        RecetaResponse r = service.obtener(1L);

        assertThat(r.getId()).isEqualTo(1L);
        assertThat(r.getProductoMartini()).isEqualTo("OraSì");
    }

    @Test
    void obtenerInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(9L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Receta con id 9 no encontrada");
    }

    @Test
    void crearAsignaFechas() {
        // El mock devuelve la misma receta que recibe, simulando que se guardó con id 10
        when(repo.save(any(Receta.class))).thenAnswer(inv -> {
            Receta r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        RecetaResponse r = service.crear(requestEjemplo());

        assertThat(r.getId()).isEqualTo(10L);
        assertThat(r.getTitulo()).isEqualTo("Bombones de frambuesa");
        assertThat(r.getFechaCreacion()).isNotNull();
        assertThat(r.getFechaActualizacion()).isEqualTo(r.getFechaCreacion());
    }

    @Test
    void actualizarCambiaDatosYMantieneFechaCreacion() {
        Receta existente = recetaEjemplo();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any(Receta.class))).thenAnswer(inv -> inv.getArgument(0));

        RecetaResponse r = service.actualizar(1L, requestEjemplo());

        assertThat(r.getTitulo()).isEqualTo("Bombones de frambuesa");
        assertThat(r.getFechaCreacion()).isEqualTo(LocalDateTime.of(2026, 11, 20, 10, 0));
        assertThat(r.getFechaActualizacion()).isAfter(r.getFechaCreacion());
    }

    @Test
    void actualizarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(9L, requestEjemplo()))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void eliminarExistente() {
        Receta existente = recetaEjemplo();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repo).delete(existente);
    }

    @Test
    void eliminarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(9L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).delete(any());
    }
}
