package cl.duoc.mastermartini.usuarios.exception;

/**
 * Se lanza cuando el correo o el handle ya están registrados. Se responde con 409.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
