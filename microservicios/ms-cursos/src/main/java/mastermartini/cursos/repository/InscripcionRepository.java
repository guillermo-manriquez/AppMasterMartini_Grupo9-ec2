package mastermartini.cursos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mastermartini.cursos.model.Inscripcion;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    boolean existsByUsuarioIdAndCursoId(Long usuarioId, Long cursoId);

    boolean existsByCursoId(Long cursoId);

    List<Inscripcion> findByUsuarioIdOrderByFechaInscripcionDescIdDesc(Long usuarioId);
}
