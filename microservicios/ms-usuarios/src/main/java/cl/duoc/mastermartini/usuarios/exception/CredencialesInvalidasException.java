package cl.duoc.mastermartini.usuarios.exception;

/**
 * Se lanza cuando el login falla (correo inexistente o clave incorrecta). Se responde con 401.
 */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Correo o clave incorrectos");
    }
}
