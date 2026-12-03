package cl.duoc.mastermartini.cursos.service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.mastermartini.cursos.dto.CursoRequest;
import cl.duoc.mastermartini.cursos.dto.CursoResponse;
import cl.duoc.mastermartini.cursos.dto.LeccionRequest;
import cl.duoc.mastermartini.cursos.dto.ModuloDto;
import cl.duoc.mastermartini.cursos.exception.ConflictoException;
import cl.duoc.mastermartini.cursos.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.cursos.exception.ValidacionException;
import cl.duoc.mastermartini.cursos.model.Curso;
import cl.duoc.mastermartini.cursos.model.Especialidad;
import cl.duoc.mastermartini.cursos.model.Leccion;
import cl.duoc.mastermartini.cursos.model.Modulo;
import cl.duoc.mastermartini.cursos.repository.CursoRepository;
import cl.duoc.mastermartini.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;

/**
 * Lógica de negocio del catálogo de cursos y sus lecciones.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CursoService {

    private final CursoRepository repo;
    private final InscripcionRepository inscripcionRepo;

    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        return repo.findAllByOrderByModuloNumeroAscIdAsc().stream().map(CursoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public CursoResponse obtener(Long id) {
        return CursoResponse.desde(buscar(id));
    }

    public CursoResponse crear(CursoRequest req) {
        validarNumerosUnicos(req.getLecciones());
        Curso curso = new Curso();
        copiarDatos(req, curso);
        copiarModulos(req, curso);
        req.getLecciones().forEach(lr -> curso.agregarLeccion(nuevaLeccion(lr)));
        return CursoResponse.desde(repo.save(curso));
    }

    /**
     * Actualiza el curso y sincroniza sus lecciones por "numero": las que ya existen se editan
     * (conservan su id y el progreso de los alumnos), las nuevas se agregan y las que no vienen se eliminan.
     */
    public CursoResponse actualizar(Long id, CursoRequest req) {
        validarNumerosUnicos(req.getLecciones());
        Curso curso = buscar(id);
        copiarDatos(req, curso);
        copiarModulos(req, curso);

        Map<Integer, LeccionRequest> pedidas = req.getLecciones().stream()
                .collect(Collectors.toMap(LeccionRequest::getNumero, Function.identity()));
        curso.getLecciones().removeIf(l -> !pedidas.containsKey(l.getNumero()));
        Map<Integer, Leccion> actuales = curso.getLecciones().stream()
                .collect(Collectors.toMap(Leccion::getNumero, Function.identity()));
        for (LeccionRequest lr : req.getLecciones()) {
            Leccion existente = actuales.get(lr.getNumero());
            if (existente != null) {
                copiarLeccion(lr, existente);
            } else {
                curso.agregarLeccion(nuevaLeccion(lr));
            }
        }
        curso.getLecciones().sort((a, b) -> a.getNumero().compareTo(b.getNumero()));
        return CursoResponse.desde(repo.save(curso));
    }

    // No se borra un curso con alumnos inscritos, para no perder su progreso
    public void eliminar(Long id) {
        Curso curso = buscar(id); // lanza 404 si no existe
        if (inscripcionRepo.existsByCursoId(id)) {
            throw new ConflictoException("El curso con id " + id + " tiene inscripciones y no se puede eliminar");
        }
        repo.delete(curso);
    }

    // Busca el curso o lanza la excepción que se transforma en 404
    Curso buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Curso con id " + id + " no encontrado"));
    }

    /**
     * Si el request trae módulos, reemplazan a los actuales. Si no trae y el curso no tiene ninguno,
     * se crea un módulo 1 por defecto. Cada lección debe apuntar a un módulo existente.
     */
    private void copiarModulos(CursoRequest req, Curso curso) {
        if (req.getModulos() != null) {
            Set<Integer> vistos = new HashSet<>();
            for (ModuloDto m : req.getModulos()) {
                if (!vistos.add(m.getNumero())) {
                    throw new ValidacionException("Hay dos módulos con el número " + m.getNumero());
                }
            }
            curso.getModulos().clear();
            req.getModulos().forEach(m -> curso.getModulos().add(new Modulo(m.getNumero(), m.getTitulo().trim())));
        } else if (curso.getModulos().isEmpty()) {
            curso.getModulos().add(new Modulo(1, "Contenido del curso"));
        }
        Set<Integer> numerosModulo = curso.getModulos().stream().map(Modulo::getNumero).collect(Collectors.toSet());
        for (LeccionRequest lr : req.getLecciones()) {
            int modulo = lr.getModulo() == null ? 1 : lr.getModulo();
            if (!numerosModulo.contains(modulo)) {
                throw new ValidacionException("La lección " + lr.getNumero() + " apunta al módulo " + modulo + ", que no existe");
            }
        }
    }

    private void validarNumerosUnicos(List<LeccionRequest> lecciones) {
        Set<Integer> vistos = new HashSet<>();
        for (LeccionRequest lr : lecciones) {
            if (!vistos.add(lr.getNumero())) {
                throw new ValidacionException("Hay dos lecciones con el número " + lr.getNumero());
            }
        }
    }

    private void copiarDatos(CursoRequest req, Curso curso) {
        curso.setModuloNumero(req.getModuloNumero());
        curso.setTitulo(req.getTitulo().trim());
        curso.setEspecialidades(req.getEspecialidades().stream().distinct()
                .map(Especialidad::name).collect(Collectors.joining(",")));
        curso.setNivel(req.getNivel().trim());
        curso.setChef(req.getChef().trim());
        curso.setDuracion(req.getDuracion());
        curso.setInsumoClave(req.getInsumoClave());
        curso.setResumen(req.getResumen().trim());
        curso.setDescripcionDetallada(req.getDescripcionDetallada());
        curso.setImagen(req.getImagen());
        curso.setPrecio(req.getPrecio());
        curso.setPrecioOriginal(req.getPrecioOriginal());
        curso.setRating(req.getRating());
        curso.setReviewsCount(req.getReviewsCount());
        curso.setSiglasBadge(req.getSiglasBadge());
        curso.setColorBadge(req.getColorBadge());
        curso.setColorFondoCard(req.getColorFondoCard());
        curso.setDescuentoBadge(req.getDescuentoBadge());
    }

    private Leccion nuevaLeccion(LeccionRequest lr) {
        Leccion leccion = new Leccion();
        copiarLeccion(lr, leccion);
        return leccion;
    }

    private void copiarLeccion(LeccionRequest lr, Leccion leccion) {
        leccion.setNumero(lr.getNumero());
        leccion.setTitulo(lr.getTitulo().trim());
        leccion.setDuracionTexto(lr.getDuracionTexto());
        leccion.setContenido(lr.getContenido());
        leccion.setModulo(lr.getModulo() == null ? 1 : lr.getModulo());
        leccion.setVideo(lr.getVideo());
    }
}
