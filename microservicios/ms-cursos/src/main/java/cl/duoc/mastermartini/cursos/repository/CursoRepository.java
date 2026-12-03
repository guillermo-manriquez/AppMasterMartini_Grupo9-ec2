package cl.duoc.mastermartini.cursos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.mastermartini.cursos.model.Curso;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    // Catálogo en el orden de los módulos
    List<Curso> findAllByOrderByModuloNumeroAscIdAsc();
}
