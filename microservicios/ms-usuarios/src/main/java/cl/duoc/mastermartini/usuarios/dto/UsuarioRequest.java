package cl.duoc.mastermartini.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Datos que envía la app para registrar o editar un usuario.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    // Opcional: si viene vacío se genera desde el nombre
    @Size(max = 60, message = "El handle no puede superar 60 caracteres")
    private String handle;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 120, message = "El correo no puede superar 120 caracteres")
    private String correo;

    // Vacía o de al menos 6 caracteres. Al crear es obligatoria (se revisa en el servicio);
    // al editar, si viene vacía o null se mantiene la clave anterior.
    @Pattern(regexp = "^$|.{6,}", message = "La clave debe tener al menos 6 caracteres")
    private String clave;

    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    private String telefono;

    @Size(max = 15, message = "El RUT no puede superar 15 caracteres")
    private String rut;

    @Size(max = 50, message = "El tipo de negocio no puede superar 50 caracteres")
    private String tipoNegocio;

    @Size(max = 20, message = "El tamaño de negocio no puede superar 20 caracteres")
    private String tamanoNegocio;

    @Size(max = 500, message = "Los intereses no pueden superar 500 caracteres")
    private String intereses;
}
