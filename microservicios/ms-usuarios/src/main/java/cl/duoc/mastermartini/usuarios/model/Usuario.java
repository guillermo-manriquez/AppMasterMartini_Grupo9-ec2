package cl.duoc.mastermartini.usuarios.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Perfil de un cliente o prospecto (tabla "usuarios").
 * Los nombres camelCase se guardan como snake_case (ej: tipoNegocio -> tipo_negocio).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    // Nombre público, ej: "@chefana"
    @Column(nullable = false, unique = true, length = 60)
    private String handle;

    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    // Hash BCrypt de la clave (nunca se devuelve en la API)
    @Column(nullable = false, length = 100)
    private String clave;

    @Column(length = 20)
    private String telefono;

    @Column(length = 15)
    private String rut;

    // Ej: Pastelería, Panadería, Chocolatería, Heladería, Restaurante, Emprendedor
    @Column(length = 50)
    private String tipoNegocio;

    // Micro, Pequeña, Mediana o Grande
    @Column(length = 20)
    private String tamanoNegocio;

    // Lista separada por comas, ej: "Gelato,Chocolatería"
    @Column(length = 500)
    private String intereses;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    // Se guarda como texto ("CLIENTE", "CHEF", "ADMIN"). El registro público siempre crea CLIENTE.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol = Rol.CLIENTE;
}
