package cl.duoc.mastermartini.cursos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.mastermartini.cursos.dto.InscripcionRequest;
import cl.duoc.mastermartini.cursos.dto.InscripcionResponse;
import cl.duoc.mastermartini.cursos.dto.QuizRequest;
import cl.duoc.mastermartini.cursos.dto.ResultadoQuizResponse;
import cl.duoc.mastermartini.cursos.service.InscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de inscripciones y progreso.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InscripcionController {

    private final InscripcionService service;

    // POST /api/cursos/{cursoId}/inscripciones  {"usuarioId": 3}
    @PostMapping("/cursos/{cursoId}/inscripciones")
    public ResponseEntity<InscripcionResponse> inscribir(@PathVariable Long cursoId,
            @Valid @RequestBody InscripcionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.inscribir(cursoId, req.getUsuarioId()));
    }

    // GET /api/inscripciones?usuarioId=3
    @GetMapping("/inscripciones")
    public ResponseEntity<List<InscripcionResponse>> listarPorUsuario(@RequestParam Long usuarioId) {
        return ResponseEntity.ok(service.listarPorUsuario(usuarioId));
    }

    // PUT /api/inscripciones/{id}/lecciones/{leccionId}  marca la lección como completada
    @PutMapping("/inscripciones/{id}/lecciones/{leccionId}")
    public ResponseEntity<InscripcionResponse> completarLeccion(@PathVariable Long id, @PathVariable Long leccionId) {
        return ResponseEntity.ok(service.completarLeccion(id, leccionId));
    }

    // POST /api/inscripciones/{id}/quiz  {"respuestas":[2,0,1,3,1], "usuarioNombre":"..."}  corrige el quiz final;
    // si termina el curso, la respuesta trae el certificado
    @PostMapping("/inscripciones/{id}/quiz")
    public ResponseEntity<ResultadoQuizResponse> enviarQuiz(@PathVariable Long id, @Valid @RequestBody QuizRequest req) {
        return ResponseEntity.ok(service.enviarQuiz(id, req.getRespuestas(), req.getUsuarioNombre()));
    }
}
