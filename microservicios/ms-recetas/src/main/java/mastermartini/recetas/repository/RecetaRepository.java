package mastermartini.recetas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mastermartini.recetas.model.Receta;

@Repository
public interface RecetaRepository extends JpaRepository<Receta, Long> {

    List<Receta> findAllByOrderByFechaCreacionDescIdDesc();

    List<Receta> findByCategoriaIgnoreCaseOrderByFechaCreacionDescIdDesc(String categoria);
}
