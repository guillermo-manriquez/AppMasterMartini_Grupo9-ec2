package cl.duoc.mastermartini.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo de POST /api/usuarios/restablecer: {"correo":"...","codigo":"123456","nuevaClave":"..."}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestablecerClaveRequest {

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    private String correo;

    @NotBlank(message = "El código es obligatorio")
    @Pattern(regexp = "\\d{6}", message = "El código tiene 6 dígitos")
    private String codigo;

    // Misma regla que el registro: al menos 6 caracteres
    @NotBlank(message = "La nueva clave es obligatoria")
    @Size(min = 6, max = 72, message = "La clave debe tener entre 6 y 72 caracteres")
    private String nuevaClave;
}
