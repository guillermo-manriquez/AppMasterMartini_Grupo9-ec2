package cl.duoc.mastermartini.usuarios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.mastermartini.usuarios.dto.CambioRolRequest;
import cl.duoc.mastermartini.usuarios.dto.LoginRequest;
import cl.duoc.mastermartini.usuarios.dto.MensajeResponse;
import cl.duoc.mastermartini.usuarios.dto.RecuperarClaveRequest;
import cl.duoc.mastermartini.usuarios.dto.RestablecerClaveRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioResponse;
import cl.duoc.mastermartini.usuarios.service.RecuperacionClaveService;
import cl.duoc.mastermartini.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de usuarios: /api/usuarios
 */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;
    private final RecuperacionClaveService recuperacion;

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // GET /api/usuarios/segmento?tipoNegocio=Pastelería
    @GetMapping("/segmento")
    public ResponseEntity<List<UsuarioResponse>> segmento(@RequestParam String tipoNegocio) {
        return ResponseEntity.ok(service.listarPorTipoNegocio(tipoNegocio));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.ok(service.actualizar(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // PUT /api/usuarios/{id}/rol  {"rol":"CHEF"}
    // Quien pide el cambio se identifica con la cabecera X-Usuario-Id (su id) y debe ser ADMIN.
    @PutMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponse> cambiarRol(@PathVariable Long id,
            @RequestHeader("X-Usuario-Id") Long solicitanteId,
            @Valid @RequestBody CambioRolRequest req) {
        return ResponseEntity.ok(service.cambiarRol(id, solicitanteId, req));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(service.login(req));
    }

    // POST /api/usuarios/recuperar  {"correo":"..."}
    // Siempre 202 (exista o no el correo). El código de 6 dígitos se imprime en la consola del servidor.
    @PostMapping("/recuperar")
    public ResponseEntity<MensajeResponse> recuperar(@Valid @RequestBody RecuperarClaveRequest req) {
        recuperacion.solicitar(req.getCorreo());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new MensajeResponse(RecuperacionClaveService.MENSAJE_SOLICITUD));
    }

    // POST /api/usuarios/restablecer  {"correo":"...","codigo":"123456","nuevaClave":"..."}
    // 200 si se cambió la clave; 400 si el código es incorrecto, expiró o ya se usó.
    @PostMapping("/restablecer")
    public ResponseEntity<MensajeResponse> restablecer(@Valid @RequestBody RestablecerClaveRequest req) {
        recuperacion.restablecer(req);
        return ResponseEntity.ok(new MensajeResponse("Contraseña actualizada. Ya puedes iniciar sesión"));
    }
}
