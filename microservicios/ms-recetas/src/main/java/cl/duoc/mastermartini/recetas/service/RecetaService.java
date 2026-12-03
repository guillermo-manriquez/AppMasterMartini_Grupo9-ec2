package cl.duoc.mastermartini.recetas.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import cl.duoc.mastermartini.recetas.dto.RecetaRequest;
import cl.duoc.mastermartini.recetas.dto.RecetaResponse;
import cl.duoc.mastermartini.recetas.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.recetas.model.Receta;
import cl.duoc.mastermartini.recetas.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;

/**
 * Lógica de negocio de las recetas.
 */
@Service
@RequiredArgsConstructor
public class RecetaService {

    private final RecetaRepository repo;

    // Lista todas (o filtra por categoría si viene), de la más nueva a la más antigua
    public List<RecetaResponse> listar(String categoria) {
        List<Receta> recetas = (categoria == null || categoria.isBlank())
                ? repo.findAllByOrderByFechaCreacionDescIdDesc()
                : repo.findByCategoriaIgnoreCaseOrderByFechaCreacionDescIdDesc(categoria.trim());
        return recetas.stream().map(RecetaResponse::desde).toList();
    }

    public RecetaResponse obtener(Long id) {
        return RecetaResponse.desde(buscar(id));
    }

    public RecetaResponse crear(RecetaRequest req) {
        Receta receta = new Receta();
        copiarDatos(req, receta);
        LocalDateTime ahora = ahora();
        receta.setFechaCreacion(ahora);
        receta.setFechaActualizacion(ahora);
        return RecetaResponse.desde(repo.save(receta));
    }

    public RecetaResponse actualizar(Long id, RecetaRequest req) {
        Receta receta = buscar(id);
        copiarDatos(req, receta);
        receta.setFechaActualizacion(ahora());
        return RecetaResponse.desde(repo.save(receta));
    }

    public void eliminar(Long id) {
        Receta receta = buscar(id); // lanza 404 si no existe
        repo.delete(receta);
    }

    // Busca la receta o lanza la excepción que se transforma en 404
    private Receta buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Receta con id " + id + " no encontrada"));
    }

    private void copiarDatos(RecetaRequest req, Receta receta) {
        receta.setTitulo(req.getTitulo().trim());
        receta.setDescripcion(req.getDescripcion());
        receta.setCategoria(req.getCategoria().trim());
        receta.setPorciones(req.getPorciones());
        receta.setTiempoMinutos(req.getTiempoMinutos());
        receta.setDificultad(req.getDificultad());
        receta.setIngredientes(req.getIngredientes());
        receta.setPasos(req.getPasos());
        receta.setProductoMartini(req.getProductoMartini());
        receta.setAutorNombre(req.getAutorNombre());
        receta.setAutorId(req.getAutorId());
    }

    // Fecha actual sin milisegundos (ej: 2026-11-30T12:00:00)
    private LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
