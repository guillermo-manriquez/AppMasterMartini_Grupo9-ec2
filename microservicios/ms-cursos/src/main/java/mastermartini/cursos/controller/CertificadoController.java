package mastermartini.cursos.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import mastermartini.cursos.dto.CertificadoResponse;
import mastermartini.cursos.service.CertificadoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/certificados")
@RequiredArgsConstructor
public class CertificadoController {

    private final CertificadoService service;

    @GetMapping
    public ResponseEntity<List<CertificadoResponse>> listarPorUsuario(@RequestParam Long usuarioId) {
        return ResponseEntity.ok(service.listarPorUsuario(usuarioId));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<CertificadoResponse> verificar(@PathVariable String codigo) {
        return ResponseEntity.ok(service.verificar(codigo));
    }
}
