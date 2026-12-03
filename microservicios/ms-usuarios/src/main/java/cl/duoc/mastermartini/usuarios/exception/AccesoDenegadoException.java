package cl.duoc.mastermartini.usuarios.exception;

/**
 * Se lanza cuando quien hace la petición no tiene el rol necesario. Se responde con 403.
 */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
