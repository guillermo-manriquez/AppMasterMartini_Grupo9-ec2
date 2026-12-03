package cl.duoc.mastermartini.cursos.exception;

/**
 * Se lanza cuando la operación choca con datos existentes (inscripción repetida,
 * borrar un curso con inscripciones). Se responde con 409.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
