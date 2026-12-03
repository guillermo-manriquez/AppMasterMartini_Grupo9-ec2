package cl.duoc.mastermartini.cursos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.mastermartini.cursos.model.Certificado;

@Repository
public interface CertificadoRepository extends JpaRepository<Certificado, Long> {

    Optional<Certificado> findByCodigo(String codigo);

    Optional<Certificado> findByInscripcionId(Long inscripcionId);

    boolean existsByCodigo(String codigo);

    // Certificados de un usuario, los más nuevos primero
    List<Certificado> findByUsuarioIdOrderByFechaEmisionDescIdDesc(Long usuarioId);
}
