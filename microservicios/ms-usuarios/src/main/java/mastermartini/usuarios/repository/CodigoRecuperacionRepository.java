package mastermartini.usuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mastermartini.usuarios.model.CodigoRecuperacion;

@Repository
public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {

    List<CodigoRecuperacion> findByUsuarioIdAndUsadoFalse(Long usuarioId);

    Optional<CodigoRecuperacion> findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(Long usuarioId);
}
