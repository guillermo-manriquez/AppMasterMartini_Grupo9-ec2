package cl.duoc.mastermartini.cursos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.mastermartini.cursos.model.Inscripcion;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    boolean existsByUsuarioIdAndCursoId(Long usuarioId, Long cursoId);

    boolean existsByCursoId(Long cursoId);

    // Inscripciones de un usuario, las más nuevas primero
    List<Inscripcion> findByUsuarioIdOrderByFechaInscripcionDescIdDesc(Long usuarioId);
}
