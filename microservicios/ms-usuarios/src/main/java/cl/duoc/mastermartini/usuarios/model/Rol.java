package cl.duoc.mastermartini.usuarios.model;

/**
 * Roles guardados en la base de datos, de menor a mayor privilegio.
 * INVITADO (sin cuenta, solo lectura) existe solo en la app y nunca se guarda aquí.
 * <ul>
 *   <li>CLIENTE: cuenta normal; publica en la comunidad, guarda recetas y toma cursos.</li>
 *   <li>CHEF: además publica recetas oficiales y cursos.</li>
 *   <li>ADMIN: además modera la comunidad y cambia roles.</li>
 * </ul>
 */
public enum Rol {
    CLIENTE,
    CHEF,
    ADMIN
}
