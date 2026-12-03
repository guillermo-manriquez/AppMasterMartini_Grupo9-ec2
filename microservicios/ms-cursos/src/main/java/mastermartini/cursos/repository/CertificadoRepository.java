package mastermartini.cursos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import mastermartini.cursos.model.Certificado;

@Repository
public interface CertificadoRepository extends JpaRepository<Certificado, Long> {

    Optional<Certificado> findByCodigo(String codigo);

    Optional<Certificado> findByInscripcionId(Long inscripcionId);

    boolean existsByCodigo(String codigo);

    List<Certificado> findByUsuarioIdOrderByFechaEmisionDescIdDesc(Long usuarioId);
}
