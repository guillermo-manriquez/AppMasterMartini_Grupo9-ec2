package cl.duoc.mastermartini.cursos.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.mastermartini.cursos.dto.CertificadoResponse;
import cl.duoc.mastermartini.cursos.service.CertificadoService;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints de certificados. Se emiten solos al terminar un curso (ver InscripcionService).
 */
@RestController
@RequestMapping("/api/certificados")
@RequiredArgsConstructor
public class CertificadoController {

    private final CertificadoService service;

    // GET /api/certificados?usuarioId=3  certificados del usuario, los más nuevos primero
    @GetMapping
    public ResponseEntity<List<CertificadoResponse>> listarPorUsuario(@RequestParam Long usuarioId) {
        return ResponseEntity.ok(service.listarPorUsuario(usuarioId));
    }

    // GET /api/certificados/MM-7K3P-Q9XA  verificación pública (404 si el código no existe)
    @GetMapping("/{codigo}")
    public ResponseEntity<CertificadoResponse> verificar(@PathVariable String codigo) {
        return ResponseEntity.ok(service.verificar(codigo));
    }
}
