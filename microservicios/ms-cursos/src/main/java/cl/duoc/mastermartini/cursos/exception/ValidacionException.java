package cl.duoc.mastermartini.cursos.exception;

/**
 * Error de validación que no se puede expresar con anotaciones (ej: dos lecciones con el mismo número).
 * Se responde con 400.
 */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
