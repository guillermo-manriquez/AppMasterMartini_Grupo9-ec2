package cl.duoc.mastermartini.usuarios.exception;

import lombok.Getter;

/**
 * Error de validación que se revisa en el servicio (no con anotaciones).
 * Ejemplo: la clave es obligatoria al crear, pero opcional al editar. Se responde con 400.
 */
@Getter
public class ValidacionException extends RuntimeException {

    private final String campo;

    public ValidacionException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }
}
