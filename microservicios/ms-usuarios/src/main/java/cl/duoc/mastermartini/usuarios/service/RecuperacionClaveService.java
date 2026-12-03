package cl.duoc.mastermartini.usuarios.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.mastermartini.usuarios.dto.RestablecerClaveRequest;
import cl.duoc.mastermartini.usuarios.exception.ValidacionException;
import cl.duoc.mastermartini.usuarios.model.CodigoRecuperacion;
import cl.duoc.mastermartini.usuarios.model.Usuario;
import cl.duoc.mastermartini.usuarios.repository.CodigoRecuperacionRepository;
import cl.duoc.mastermartini.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Recuperación de contraseña con un código de 6 dígitos.
 * No hay servidor de correo: el código se imprime en el log (consola) de ms-usuarios.
 */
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

    // Genera un código nuevo y lo imprime en el log. Si el correo no existe no hace nada,
    // pero el controlador responde igual (202) para no revelar qué cuentas existen.
    @Transactional
    public void solicitar(String correo) {
        Usuario usuario = usuarioRepo.findByCorreoIgnoreCase(correo.trim()).orElse(null);
        if (usuario == null) {
            log.info("[RECUPERACION] Se pidió un código para un correo no registrado");
            return;
        }

        // Solo vale el último código pedido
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

    // Cambia la clave si el código es el vigente, no se ha usado y no expiró.
    // Cualquier fallo responde 400 con el mismo mensaje (tampoco revela si el correo existe).
    // noRollbackFor: el intento fallido se cuenta aunque se lance la excepción.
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
            // Contra la fuerza bruta: tras 5 errores el código deja de servir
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
