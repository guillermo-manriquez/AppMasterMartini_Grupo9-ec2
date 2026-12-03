package cl.duoc.mastermartini.usuarios.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Formato único de error: {"status":404,"mensaje":"...","errores":{...}}
 * "errores" solo se llena en los 400 de validación (campo -> detalle).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private int status;
    private String mensaje;
    private Map<String, String> errores;
}
