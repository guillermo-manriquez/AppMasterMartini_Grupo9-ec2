package cl.duoc.mastermartini.usuarios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import cl.duoc.mastermartini.usuarios.dto.CambioRolRequest;
import cl.duoc.mastermartini.usuarios.dto.LoginRequest;
import cl.duoc.mastermartini.usuarios.dto.RestablecerClaveRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioResponse;
import cl.duoc.mastermartini.usuarios.exception.AccesoDenegadoException;
import cl.duoc.mastermartini.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.mastermartini.usuarios.exception.ValidacionException;
import cl.duoc.mastermartini.usuarios.model.CodigoRecuperacion;
import cl.duoc.mastermartini.usuarios.model.Rol;
import cl.duoc.mastermartini.usuarios.repository.CodigoRecuperacionRepository;
import cl.duoc.mastermartini.usuarios.service.RecuperacionClaveService;
import cl.duoc.mastermartini.usuarios.service.UsuarioService;

/**
 * Prueba de integración: levanta la aplicación con H2 en memoria y aplica las migraciones Flyway
 * (V1 esquema, V2 semilla, V3 roles, V4 códigos de recuperación). Comprueba que la entidad calza con el esquema (ddl-auto=validate)
 * y que las cuentas semilla de cada rol inician sesión con las claves del README.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:usuarios_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.show-sql=false"
})
class UsuariosIntegracionTest {

    @Autowired
    private UsuarioService service;

    @Autowired
    private RecuperacionClaveService recuperacion;

    @Autowired
    private CodigoRecuperacionRepository codigos;

    @Test
    void usuariosSemillaTienenUnRolCadaUno() {
        assertThat(login("demo@mastermartini.cl", "Martini123").getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(login("pedro.soto@panaderiasoto.cl", "Panadero2026").getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(login("ana.perez@pasteleriadulce.cl", "Chefana2026").getRol()).isEqualTo(Rol.CHEF);
        assertThat(login("admin@mastermartini.cl", "Admin2026").getRol()).isEqualTo(Rol.ADMIN);
    }

    @Test
    void registroCreaClienteYAdminLoAscendeAChef() {
        UsuarioResponse nuevo = service.crear(UsuarioRequest.builder()
                .nombre("Sofía Muñoz").correo("sofia.integracion@correo.cl").clave("Helado2026").build());
        assertThat(nuevo.getRol()).isEqualTo(Rol.CLIENTE);

        Long adminId = login("admin@mastermartini.cl", "Admin2026").getId();
        Long chefId = login("ana.perez@pasteleriadulce.cl", "Chefana2026").getId();

        // Un CHEF no puede cambiar roles
        assertThatThrownBy(() -> service.cambiarRol(nuevo.getId(), chefId, new CambioRolRequest(Rol.ADMIN)))
                .isInstanceOf(AccesoDenegadoException.class);

        UsuarioResponse cambiado = service.cambiarRol(nuevo.getId(), adminId, new CambioRolRequest(Rol.CHEF));
        assertThat(cambiado.getRol()).isEqualTo(Rol.CHEF);
        assertThat(service.obtener(nuevo.getId()).getRol()).isEqualTo(Rol.CHEF);
    }

    @Test
    void recuperarClaveCambiaLaClaveYElCodigoNoSirveDosVeces() {
        UsuarioResponse nuevo = service.crear(UsuarioRequest.builder()
                .nombre("Olvido Clave").correo("olvido.integracion@correo.cl").clave("Original1").build());

        // Un primer código queda invalidado al pedir otro
        recuperacion.solicitar("olvido.integracion@correo.cl");
        String primero = vigente(nuevo.getId()).getCodigo();
        recuperacion.solicitar("OLVIDO.integracion@correo.cl");
        String codigo = vigente(nuevo.getId()).getCodigo();
        if (!primero.equals(codigo)) {
            assertThatThrownBy(() -> recuperacion.restablecer(
                    new RestablecerClaveRequest("olvido.integracion@correo.cl", primero, "NuevaClave1")))
                    .isInstanceOf(ValidacionException.class);
        }

        recuperacion.restablecer(new RestablecerClaveRequest("olvido.integracion@correo.cl", codigo, "NuevaClave1"));

        assertThat(login("olvido.integracion@correo.cl", "NuevaClave1").getId()).isEqualTo(nuevo.getId());
        assertThatThrownBy(() -> login("olvido.integracion@correo.cl", "Original1"))
                .isInstanceOf(CredencialesInvalidasException.class);
        assertThat(codigos.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(nuevo.getId())).isEmpty();

        // Ya usado: un segundo intento con el mismo código falla
        assertThatThrownBy(() -> recuperacion.restablecer(
                new RestablecerClaveRequest("olvido.integracion@correo.cl", codigo, "OtraClave2")))
                .isInstanceOf(ValidacionException.class);
    }

    @Test
    void intentoFallidoQuedaGuardadoAunqueSeLanceElError() {
        UsuarioResponse nuevo = service.crear(UsuarioRequest.builder()
                .nombre("Intento Fallido").correo("intento.integracion@correo.cl").clave("Original1").build());
        recuperacion.solicitar("intento.integracion@correo.cl");
        String codigo = vigente(nuevo.getId()).getCodigo();
        String incorrecto = codigo.equals("000000") ? "111111" : "000000";

        assertThatThrownBy(() -> recuperacion.restablecer(
                new RestablecerClaveRequest("intento.integracion@correo.cl", incorrecto, "NuevaClave1")))
                .isInstanceOf(ValidacionException.class);

        assertThat(vigente(nuevo.getId()).getIntentos()).isEqualTo(1);
    }

    private CodigoRecuperacion vigente(Long usuarioId) {
        Optional<CodigoRecuperacion> codigo = codigos.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(usuarioId);
        assertThat(codigo).isPresent();
        return codigo.get();
    }

    private UsuarioResponse login(String correo, String clave) {
        return service.login(new LoginRequest(correo, clave));
    }
}
