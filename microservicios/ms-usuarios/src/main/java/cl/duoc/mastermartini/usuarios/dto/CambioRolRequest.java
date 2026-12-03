package cl.duoc.mastermartini.usuarios.dto;

import cl.duoc.mastermartini.usuarios.model.Rol;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo de PUT /api/usuarios/{id}/rol: {"rol":"CHEF"}
 * Un valor que no sea CLIENTE, CHEF o ADMIN se responde con 400.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioRolRequest {

    @NotNull(message = "El rol es obligatorio (CLIENTE, CHEF o ADMIN)")
    private Rol rol;
}
