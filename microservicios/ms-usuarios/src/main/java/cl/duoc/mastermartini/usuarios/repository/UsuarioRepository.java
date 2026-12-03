package cl.duoc.mastermartini.usuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.mastermartini.usuarios.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    List<Usuario> findByTipoNegocioIgnoreCase(String tipoNegocio);

    // Para crear: ¿ya existe alguien con ese correo / handle?
    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByHandleIgnoreCase(String handle);

    // Para editar: lo mismo, pero sin contar al propio usuario
    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    boolean existsByHandleIgnoreCaseAndIdNot(String handle, Long id);
}
