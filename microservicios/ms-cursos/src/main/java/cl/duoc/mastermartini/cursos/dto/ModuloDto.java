package cl.duoc.mastermartini.cursos.dto;

import cl.duoc.mastermartini.cursos.model.Modulo;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Módulo de un curso, en request y response: {"numero":1,"titulo":"Fundamentos"} */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModuloDto {

    @NotNull(message = "El número del módulo es obligatorio")
    @Min(value = 1, message = "El número del módulo debe ser al menos 1")
    private Integer numero;

    @NotBlank(message = "El título del módulo es obligatorio")
    @Size(max = 150, message = "El título del módulo no puede superar 150 caracteres")
    private String titulo;

    public static ModuloDto desde(Modulo m) {
        return new ModuloDto(m.getNumero(), m.getTitulo());
    }
}
