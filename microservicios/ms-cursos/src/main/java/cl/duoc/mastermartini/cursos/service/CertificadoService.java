package cl.duoc.mastermartini.cursos.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.mastermartini.cursos.dto.CertificadoResponse;
import cl.duoc.mastermartini.cursos.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.cursos.model.Certificado;
import cl.duoc.mastermartini.cursos.model.Curso;
import cl.duoc.mastermartini.cursos.model.Inscripcion;
import cl.duoc.mastermartini.cursos.repository.CertificadoRepository;
import cl.duoc.mastermartini.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;

/**
 * Emisión y verificación de certificados. Se emite uno por inscripción terminada:
 * pedirlo otra vez devuelve el mismo (no se duplica).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CertificadoService {

    /** Nombre que se imprime si la app no envió el nombre del usuario. */
    public static final String NOMBRE_POR_DEFECTO = "Estudiante Master Martini";

    // Sin 0/O ni 1/I/L para que el código se pueda dictar o copiar sin confusiones
    private static final String ALFABETO = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final Pattern DURACION = Pattern.compile("(?:(\\d+)\\s*h)?\\s*(?:(\\d+)\\s*m)?", Pattern.CASE_INSENSITIVE);

    private final CertificadoRepository repo;
    private final InscripcionRepository inscripcionRepo;
    private final SecureRandom random = new SecureRandom();

    /**
     * Devuelve el certificado de la inscripción; si no existe lo crea.
     * Solo se llama con inscripciones terminadas.
     */
    public CertificadoResponse emitir(Inscripcion inscripcion, String usuarioNombre) {
        return CertificadoResponse.desde(repo.findByInscripcionId(inscripcion.getId())
                .orElseGet(() -> repo.save(nuevo(inscripcion, usuarioNombre))));
    }

    /**
     * Certificados de un usuario. Si tiene cursos terminados sin certificado (terminados antes de M14)
     * se emiten ahora, así ningún curso terminado queda sin el suyo.
     */
    public List<CertificadoResponse> listarPorUsuario(Long usuarioId) {
        inscripcionRepo.findByUsuarioIdOrderByFechaInscripcionDescIdDesc(usuarioId).stream()
                .filter(i -> i.getFechaTermino() != null)
                .filter(i -> repo.findByInscripcionId(i.getId()).isEmpty())
                .forEach(i -> repo.save(nuevo(i, null)));
        return repo.findByUsuarioIdOrderByFechaEmisionDescIdDesc(usuarioId).stream()
                .map(CertificadoResponse::desde).toList();
    }

    /** Verificación pública: 404 si el código no existe. Acepta minúsculas y espacios alrededor. */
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

    /**
     * Horas del certificado a partir de la duración del curso ("3h 20m" → 3, "2h 30m" → 3, "45m" → 1).
     * Se redondea a la hora más cercana y nunca baja de 1.
     */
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
