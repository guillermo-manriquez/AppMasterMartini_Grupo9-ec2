package cl.duoc.mastermartini.usuarios.dto;

import java.time.LocalDateTime;

import cl.duoc.mastermartini.usuarios.model.Rol;
import cl.duoc.mastermartini.usuarios.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lo que devuelve la API sobre un usuario. No incluye la clave.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String handle;
    private String correo;
    private String telefono;
    private String rut;
    private String tipoNegocio;
    private String tamanoNegocio;
    private String intereses;
    private LocalDateTime fechaRegistro;
    private Rol rol;

    // Convierte la entidad en el DTO de respuesta (dejando fuera la clave)
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
                u.getId(), u.getNombre(), u.getHandle(), u.getCorreo(),
                u.getTelefono(), u.getRut(), u.getTipoNegocio(), u.getTamanoNegocio(),
                u.getIntereses(), u.getFechaRegistro(), u.getRol());
    }
}
