package mastermartini.usuarios.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mastermartini.usuarios.dto.RestablecerClaveRequest;
import mastermartini.usuarios.exception.ValidacionException;
import mastermartini.usuarios.model.CodigoRecuperacion;
import mastermartini.usuarios.model.Usuario;
import mastermartini.usuarios.repository.CodigoRecuperacionRepository;
import mastermartini.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecuperacionClaveService {

    public static final int MINUTOS_VIGENCIA = 15;
    public static final int INTENTOS_MAXIMOS = 5;
    public static final String MENSAJE_SOLICITUD =
            "Si el correo está registrado, se generó un código de recuperación válido por 15 minutos";
    public static final String MENSAJE_CODIGO_INVALIDO =
            "El código es incorrecto o ya expiró. Pide uno nuevo";

    private final UsuarioRepository usuarioRepo;
    private final CodigoRecuperacionRepository codigoRepo;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public void solicitar(String correo) {
        Usuario usuario = usuarioRepo.findByCorreoIgnoreCase(correo.trim()).orElse(null);
        if (usuario == null) {
            log.info("[RECUPERACION] Se pidió un código para un correo no registrado");
            return;
        }

        codigoRepo.findByUsuarioIdAndUsadoFalse(usuario.getId()).forEach(anterior -> {
            anterior.setUsado(true);
            codigoRepo.save(anterior);
        });

        CodigoRecuperacion nuevo = new CodigoRecuperacion();
        nuevo.setUsuario(usuario);
        nuevo.setCodigo(generarCodigo());
        nuevo.setExpiracion(ahora().plusMinutes(MINUTOS_VIGENCIA));
        codigoRepo.save(nuevo);

        log.info("[RECUPERACION] Código para {}: {} (válido hasta {})",
                usuario.getCorreo(), nuevo.getCodigo(), nuevo.getExpiracion());
    }

    @Transactional(noRollbackFor = ValidacionException.class)
    public void restablecer(RestablecerClaveRequest req) {
        Usuario usuario = usuarioRepo.findByCorreoIgnoreCase(req.getCorreo().trim())
                .orElseThrow(RecuperacionClaveService::codigoInvalido);
        CodigoRecuperacion vigente = codigoRepo.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(usuario.getId())
                .orElseThrow(RecuperacionClaveService::codigoInvalido);

        if (vigente.getExpiracion().isBefore(ahora())) {
            vigente.setUsado(true);
            codigoRepo.save(vigente);
            throw codigoInvalido();
        }

        if (!vigente.getCodigo().equals(req.getCodigo().trim())) {
            vigente.setIntentos(vigente.getIntentos() + 1);
            if (vigente.getIntentos() >= INTENTOS_MAXIMOS) {
                vigente.setUsado(true);
            }
            codigoRepo.save(vigente);
            throw codigoInvalido();
        }

        usuario.setClave(passwordEncoder.encode(req.getNuevaClave()));
        usuarioRepo.save(usuario);
        vigente.setUsado(true);
        codigoRepo.save(vigente);
        log.info("[RECUPERACION] Clave restablecida para {}", usuario.getCorreo());
    }

    private String generarCodigo() {
        return String.format("%06d", random.nextInt(1_000_000));
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

    private static ValidacionException codigoInvalido() {
        return new ValidacionException("codigo", MENSAJE_CODIGO_INVALIDO);
    }
}
