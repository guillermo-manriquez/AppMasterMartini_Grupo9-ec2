package cl.duoc.mastermartini.cursos.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Certificado de un curso terminado (tabla "certificados").
 * Guarda una copia de los datos del usuario y del curso al momento de emitirlo,
 * así el certificado no cambia si después se edita el curso.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "certificados")
public class Certificado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código público de verificación (ej: "MM-7K3P-Q9XA")
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    // Una inscripción tiene a lo más un certificado
    @Column(nullable = false, unique = true)
    private Long inscripcionId;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 100)
    private String usuarioNombre;

    @Column(nullable = false)
    private Long cursoId;

    @Column(nullable = false, length = 150)
    private String cursoTitulo;

    @Column(nullable = false, length = 100)
    private String chef;

    @Column(nullable = false)
    private Integer horas;

    @Column(nullable = false)
    private LocalDateTime fechaEmision;
}
