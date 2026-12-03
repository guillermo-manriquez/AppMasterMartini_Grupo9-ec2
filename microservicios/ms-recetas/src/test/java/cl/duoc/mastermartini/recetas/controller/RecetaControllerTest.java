package cl.duoc.mastermartini.recetas.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.duoc.mastermartini.recetas.dto.RecetaRequest;
import cl.duoc.mastermartini.recetas.dto.RecetaResponse;
import cl.duoc.mastermartini.recetas.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.recetas.service.RecetaService;

/**
 * Pruebas del controlador con MockMvc: solo se levanta la capa web y el servicio es un mock.
 */
@WebMvcTest(RecetaController.class)
class RecetaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecetaService service;

    private static final String JSON_VALIDO = """
            {"titulo":"Gelato de pistacho","descripcion":"Cremoso","categoria":"Gelato",
             "porciones":10,"tiempoMinutos":60,"dificultad":"Media",
             "ingredientes":"Leche\\nPistacho","pasos":"Mezclar\\nMantecar",
             "productoMartini":"OraSì","autorNombre":"Ana","autorId":1}
            """;

    private RecetaResponse respuestaEjemplo() {
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 30, 12, 0);
        return new RecetaResponse(1L, "Gelato de pistacho", "Cremoso", "Gelato", 10, 60, "Media",
                "Leche\nPistacho", "Mezclar\nMantecar", "OraSì", "Ana", 1L, fecha, fecha);
    }

    @Test
    void listarDevuelve200() throws Exception {
        when(service.listar(null)).thenReturn(List.of(respuestaEjemplo()));

        mockMvc.perform(get("/api/recetas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Gelato de pistacho"))
                .andExpect(jsonPath("$[0].tiempoMinutos").value(60))
                .andExpect(jsonPath("$[0].fechaCreacion").value("2026-11-30T12:00:00"));
    }

    @Test
    void listarPorCategoria() throws Exception {
        when(service.listar("Gelato")).thenReturn(List.of(respuestaEjemplo()));

        mockMvc.perform(get("/api/recetas").param("categoria", "Gelato"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("Gelato"));
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(service.obtener(9L)).thenThrow(new RecursoNoEncontradoException("Receta con id 9 no encontrada"));

        mockMvc.perform(get("/api/recetas/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("Receta con id 9 no encontrada"));
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(service.crear(any(RecetaRequest.class))).thenReturn(respuestaEjemplo());

        mockMvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productoMartini").value("OraSì"));
    }

    @Test
    void crearInvalidoDevuelve400ConErrores() throws Exception {
        String invalido = """
                {"titulo":"ab","categoria":"","porciones":0,"tiempoMinutos":0,"ingredientes":"","pasos":""}
                """;

        mockMvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.titulo").exists())
                .andExpect(jsonPath("$.errores.categoria").exists())
                .andExpect(jsonPath("$.errores.porciones").exists())
                .andExpect(jsonPath("$.errores.tiempoMinutos").exists())
                .andExpect(jsonPath("$.errores.ingredientes").exists())
                .andExpect(jsonPath("$.errores.pasos").exists());

        verify(service, never()).crear(any());
    }

    @Test
    void actualizarDevuelve200() throws Exception {
        when(service.actualizar(eq(1L), any(RecetaRequest.class))).thenReturn(respuestaEjemplo());

        mockMvc.perform(put("/api/recetas/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Gelato de pistacho"));
    }

    @Test
    void actualizarInexistenteDevuelve404() throws Exception {
        when(service.actualizar(eq(9L), any(RecetaRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Receta con id 9 no encontrada"));

        mockMvc.perform(put("/api/recetas/9").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/recetas/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void eliminarInexistenteDevuelve404() throws Exception {
        doThrow(new RecursoNoEncontradoException("Receta con id 9 no encontrada")).when(service).eliminar(9L);

        mockMvc.perform(delete("/api/recetas/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Receta con id 9 no encontrada"));
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/recetas").contentType(MediaType.APPLICATION_JSON).content("{malo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
