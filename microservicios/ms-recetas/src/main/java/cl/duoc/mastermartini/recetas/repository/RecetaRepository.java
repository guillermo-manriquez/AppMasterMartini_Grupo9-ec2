package cl.duoc.mastermartini.recetas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.mastermartini.recetas.model.Receta;

@Repository
public interface RecetaRepository extends JpaRepository<Receta, Long> {

    // Todas las recetas, las más nuevas primero
    List<Receta> findAllByOrderByFechaCreacionDescIdDesc();

    // Recetas de una categoría (sin importar mayúsculas), las más nuevas primero
    List<Receta> findByCategoriaIgnoreCaseOrderByFechaCreacionDescIdDesc(String categoria);
}
