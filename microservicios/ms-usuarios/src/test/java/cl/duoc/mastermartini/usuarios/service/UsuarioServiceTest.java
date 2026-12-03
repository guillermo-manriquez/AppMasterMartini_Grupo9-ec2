package cl.duoc.mastermartini.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.duoc.mastermartini.usuarios.dto.CambioRolRequest;
import cl.duoc.mastermartini.usuarios.dto.LoginRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioResponse;
import cl.duoc.mastermartini.usuarios.exception.AccesoDenegadoException;
import cl.duoc.mastermartini.usuarios.exception.ConflictoException;
import cl.duoc.mastermartini.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.mastermartini.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.usuarios.exception.ValidacionException;
import cl.duoc.mastermartini.usuarios.model.Rol;
import cl.duoc.mastermartini.usuarios.model.Usuario;
import cl.duoc.mastermartini.usuarios.repository.UsuarioRepository;

/**
 * Pruebas unitarias del servicio: el repositorio es un mock y BCrypt es el real.
 */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repo;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repo, encoder);
    }

    private Usuario usuarioDemo() {
        return new Usuario(3L, "Demo Martini", "@demomartini", "demo@mastermartini.cl",
                encoder.encode("Martini123"), "+56955556666", "11.111.111-1", "Emprendedor", "Micro",
                "Gelato", LocalDateTime.of(2026, 11, 1, 10, 0), Rol.CLIENTE);
    }

    private Usuario usuarioConRol(Long id, Rol rol) {
        return new Usuario(id, "Usuario " + id, "@usuario" + id, "usuario" + id + "@correo.cl",
                encoder.encode("Clave123"), null, null, null, null, null,
                LocalDateTime.of(2026, 11, 1, 10, 0), rol);
    }

    private UsuarioRequest requestNuevo() {
        return UsuarioRequest.builder()
                .nombre("Ana Pérez").handle("").correo("ana@correo.cl").clave("secreta1")
                .tipoNegocio("Pastelería").tamanoNegocio("Pequeña").intereses("Gelato,Chocolatería")
                .build();
    }

    // Simula que el repositorio guarda y asigna el id 10
    private void simularGuardado() {
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            if (u.getId() == null) {
                u.setId(10L);
            }
            return u;
        });
    }

    @Test
    void listarDevuelveTodos() {
        when(repo.findAll()).thenReturn(List.of(usuarioDemo()));

        assertThat(service.listar()).hasSize(1);
    }

    @Test
    void segmentoFiltraPorTipoNegocio() {
        when(repo.findByTipoNegocioIgnoreCase("emprendedor")).thenReturn(List.of(usuarioDemo()));

        List<UsuarioResponse> resultado = service.listarPorTipoNegocio("emprendedor");

        assertThat(resultado).extracting(UsuarioResponse::getTipoNegocio).containsExactly("Emprendedor");
    }

    @Test
    void obtenerInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(9L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Usuario con id 9 no encontrado");
    }

    @Test
    void crearEncriptaClaveYGeneraHandle() {
        when(repo.existsByCorreoIgnoreCase("ana@correo.cl")).thenReturn(false);
        when(repo.existsByHandleIgnoreCase("@anaperez")).thenReturn(false);
        simularGuardado();

        UsuarioResponse r = service.crear(requestNuevo());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(captor.capture());
        Usuario guardado = captor.getValue();

        assertThat(r.getId()).isEqualTo(10L);
        assertThat(r.getHandle()).isEqualTo("@anaperez");
        assertThat(r.getFechaRegistro()).isNotNull();
        // La clave se guarda como hash, no en texto plano
        assertThat(guardado.getClave()).isNotEqualTo("secreta1");
        assertThat(encoder.matches("secreta1", guardado.getClave())).isTrue();
    }

    @Test
    void crearConHandleOcupadoGeneradoAgregaNumero() {
        when(repo.existsByHandleIgnoreCase("@anaperez")).thenReturn(true);
        when(repo.existsByHandleIgnoreCase("@anaperez2")).thenReturn(false);
        simularGuardado();

        UsuarioResponse r = service.crear(requestNuevo());

        assertThat(r.getHandle()).isEqualTo("@anaperez2");
    }

    @Test
    void crearConCorreoRepetidoLanza409() {
        when(repo.existsByCorreoIgnoreCase("ana@correo.cl")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(requestNuevo()))
                .isInstanceOf(ConflictoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void crearConHandleRepetidoLanza409() {
        UsuarioRequest req = requestNuevo();
        req.setHandle("chefana");
        when(repo.existsByHandleIgnoreCase("@chefana")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("@chefana");
    }

    @Test
    void crearSinClaveLanzaValidacion() {
        UsuarioRequest req = requestNuevo();
        req.setClave(null);

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(ValidacionException.class);
    }

    @Test
    void actualizarConClaveVaciaMantieneLaAnterior() {
        Usuario existente = usuarioDemo();
        String hashAnterior = existente.getClave();
        when(repo.findById(3L)).thenReturn(Optional.of(existente));
        simularGuardado();

        UsuarioRequest req = UsuarioRequest.builder()
                .nombre("Demo Editado").correo("demo@mastermartini.cl").clave("").build();
        UsuarioResponse r = service.actualizar(3L, req);

        assertThat(r.getNombre()).isEqualTo("Demo Editado");
        assertThat(r.getHandle()).isEqualTo("@demomartini");
        assertThat(existente.getClave()).isEqualTo(hashAnterior);
        // Los opcionales que no se enviaron (null) se mantienen
        assertThat(r.getRut()).isEqualTo("11.111.111-1");
        assertThat(r.getTamanoNegocio()).isEqualTo("Micro");
    }

    @Test
    void actualizarConCorreoDeOtroLanza409() {
        when(repo.findById(3L)).thenReturn(Optional.of(usuarioDemo()));
        when(repo.existsByCorreoIgnoreCaseAndIdNot("ana@correo.cl", 3L)).thenReturn(true);

        UsuarioRequest req = UsuarioRequest.builder().nombre("Demo").correo("ana@correo.cl").build();

        assertThatThrownBy(() -> service.actualizar(3L, req))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void eliminarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(9L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void loginCorrecto() {
        when(repo.findByCorreoIgnoreCase("demo@mastermartini.cl")).thenReturn(Optional.of(usuarioDemo()));

        UsuarioResponse r = service.login(new LoginRequest("demo@mastermartini.cl", "Martini123"));

        assertThat(r.getHandle()).isEqualTo("@demomartini");
    }

    @Test
    void loginConClaveIncorrectaLanza401() {
        when(repo.findByCorreoIgnoreCase("demo@mastermartini.cl")).thenReturn(Optional.of(usuarioDemo()));

        assertThatThrownBy(() -> service.login(new LoginRequest("demo@mastermartini.cl", "otraClave")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void loginConCorreoInexistenteLanza401() {
        when(repo.findByCorreoIgnoreCase("nadie@correo.cl")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("nadie@correo.cl", "Martini123")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    // ---------- Roles (M07) ----------

    @Test
    void crearSiempreAsignaRolCliente() {
        simularGuardado();

        UsuarioResponse r = service.crear(requestNuevo());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(r.getRol()).isEqualTo(Rol.CLIENTE);
    }

    @Test
    void loginDevuelveElRol() {
        Usuario chef = usuarioConRol(1L, Rol.CHEF);
        when(repo.findByCorreoIgnoreCase("usuario1@correo.cl")).thenReturn(Optional.of(chef));

        UsuarioResponse r = service.login(new LoginRequest("usuario1@correo.cl", "Clave123"));

        assertThat(r.getRol()).isEqualTo(Rol.CHEF);
    }

    @Test
    void adminCambiaRolDeOtroUsuario() {
        Usuario destino = usuarioConRol(2L, Rol.CLIENTE);
        when(repo.findById(4L)).thenReturn(Optional.of(usuarioConRol(4L, Rol.ADMIN)));
        when(repo.findById(2L)).thenReturn(Optional.of(destino));
        simularGuardado();

        UsuarioResponse r = service.cambiarRol(2L, 4L, new CambioRolRequest(Rol.CHEF));

        assertThat(r.getRol()).isEqualTo(Rol.CHEF);
        assertThat(destino.getRol()).isEqualTo(Rol.CHEF);
        verify(repo).save(destino);
    }

    @Test
    void noAdminNoPuedeCambiarRolLanza403() {
        when(repo.findById(1L)).thenReturn(Optional.of(usuarioConRol(1L, Rol.CHEF)));

        assertThatThrownBy(() -> service.cambiarRol(2L, 1L, new CambioRolRequest(Rol.ADMIN)))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("Solo un administrador puede cambiar roles");
        verify(repo, never()).save(any());
    }

    @Test
    void solicitanteInexistenteLanza403() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cambiarRol(2L, 99L, new CambioRolRequest(Rol.ADMIN)))
                .isInstanceOf(AccesoDenegadoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void cambiarRolDeUsuarioInexistenteLanza404() {
        when(repo.findById(4L)).thenReturn(Optional.of(usuarioConRol(4L, Rol.ADMIN)));
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cambiarRol(9L, 4L, new CambioRolRequest(Rol.CHEF)))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Usuario con id 9 no encontrado");
        verify(repo, never()).save(any());
    }

    @Test
    void adminNoPuedeCambiarSuPropioRolLanza409() {
        Usuario admin = usuarioConRol(4L, Rol.ADMIN);
        when(repo.findById(4L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.cambiarRol(4L, 4L, new CambioRolRequest(Rol.CLIENTE)))
                .isInstanceOf(ConflictoException.class);
        assertThat(admin.getRol()).isEqualTo(Rol.ADMIN);
        verify(repo, never()).save(any());
    }
}
