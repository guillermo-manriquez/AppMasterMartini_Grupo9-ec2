package mastermartini.usuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mastermartini.usuarios.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    List<Usuario> findByTipoNegocioIgnoreCase(String tipoNegocio);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByHandleIgnoreCase(String handle);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    boolean existsByHandleIgnoreCaseAndIdNot(String handle, Long id);
}
