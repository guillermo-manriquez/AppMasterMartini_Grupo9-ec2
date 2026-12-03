package mastermartini.cursos.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mastermartini.cursos.dto.CertificadoResponse;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.model.Certificado;
import mastermartini.cursos.model.Curso;
import mastermartini.cursos.model.Inscripcion;
import mastermartini.cursos.repository.CertificadoRepository;
import mastermartini.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CertificadoService {

    public static final String NOMBRE_POR_DEFECTO = "Estudiante Master Martini";

    private static final String ALFABETO = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final Pattern DURACION = Pattern.compile("(?:(\\d+)\\s*h)?\\s*(?:(\\d+)\\s*m)?", Pattern.CASE_INSENSITIVE);

    private final CertificadoRepository repo;
    private final InscripcionRepository inscripcionRepo;
    private final SecureRandom random = new SecureRandom();

    public CertificadoResponse emitir(Inscripcion inscripcion, String usuarioNombre) {
        return CertificadoResponse.desde(repo.findByInscripcionId(inscripcion.getId())
                .orElseGet(() -> repo.save(nuevo(inscripcion, usuarioNombre))));
    }

    public List<CertificadoResponse> listarPorUsuario(Long usuarioId) {
        inscripcionRepo.findByUsuarioIdOrderByFechaInscripcionDescIdDesc(usuarioId).stream()
                .filter(i -> i.getFechaTermino() != null)
                .filter(i -> repo.findByInscripcionId(i.getId()).isEmpty())
                .forEach(i -> repo.save(nuevo(i, null)));
        return repo.findByUsuarioIdOrderByFechaEmisionDescIdDesc(usuarioId).stream()
                .map(CertificadoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public CertificadoResponse verificar(String codigo) {
        String normalizado = codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
        return repo.findByCodigo(normalizado).map(CertificadoResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un certificado con el código " + normalizado));
    }

    private Certificado nuevo(Inscripcion inscripcion, String usuarioNombre) {
        Curso curso = inscripcion.getCurso();
        Certificado c = new Certificado();
        c.setCodigo(codigoUnico());
        c.setInscripcionId(inscripcion.getId());
        c.setUsuarioId(inscripcion.getUsuarioId());
        c.setUsuarioNombre(usuarioNombre == null || usuarioNombre.isBlank() ? NOMBRE_POR_DEFECTO : usuarioNombre.trim());
        c.setCursoId(curso.getId());
        c.setCursoTitulo(curso.getTitulo());
        c.setChef(curso.getChef());
        c.setHoras(horas(curso.getDuracion()));
        LocalDateTime fecha = inscripcion.getFechaTermino() != null ? inscripcion.getFechaTermino() : LocalDateTime.now();
        c.setFechaEmision(fecha.truncatedTo(ChronoUnit.SECONDS));
        return c;
    }

    private String codigoUnico() {
        String codigo;
        do {
            codigo = "MM-" + bloque() + "-" + bloque();
        } while (repo.existsByCodigo(codigo));
        return codigo;
    }

    private String bloque() {
        StringBuilder sb = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    static int horas(String duracion) {
        if (duracion == null || duracion.isBlank()) {
            return 1;
        }
        Matcher m = DURACION.matcher(duracion.trim());
        if (!m.matches()) {
            return 1;
        }
        int minutos = (m.group(1) == null ? 0 : Integer.parseInt(m.group(1)) * 60)
                + (m.group(2) == null ? 0 : Integer.parseInt(m.group(2)));
        return Math.max(1, Math.round(minutos / 60f));
    }
}
