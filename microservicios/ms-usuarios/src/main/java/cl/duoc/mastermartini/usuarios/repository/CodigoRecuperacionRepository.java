package cl.duoc.mastermartini.usuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.mastermartini.usuarios.model.CodigoRecuperacion;

@Repository
public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {

    // Códigos aún no usados de un usuario (al pedir uno nuevo, los anteriores se invalidan)
    List<CodigoRecuperacion> findByUsuarioIdAndUsadoFalse(Long usuarioId);

    // El código vigente es el último que se generó y no se ha usado
    Optional<CodigoRecuperacion> findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(Long usuarioId);
}
