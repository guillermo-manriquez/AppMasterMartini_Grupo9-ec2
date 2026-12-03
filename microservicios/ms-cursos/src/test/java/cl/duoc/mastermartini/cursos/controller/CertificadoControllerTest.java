package cl.duoc.mastermartini.cursos.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.duoc.mastermartini.cursos.dto.CertificadoResponse;
import cl.duoc.mastermartini.cursos.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.cursos.service.CertificadoService;

/**
 * Pruebas del controlador de certificados con MockMvc: el servicio es un mock.
 */
@WebMvcTest(CertificadoController.class)
class CertificadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CertificadoService service;

    private CertificadoResponse certificado() {
        return new CertificadoResponse("MM-ABCD-EFGH", 3L, "Valentina Soto", 1L, "Bombonería de Autor",
                "Chef Matteo Rossi", 3, LocalDateTime.of(2026, 12, 2, 19, 0));
    }

    @Test
    void listarPorUsuarioDevuelve200() throws Exception {
        when(service.listarPorUsuario(3L)).thenReturn(List.of(certificado()));

        mockMvc.perform(get("/api/certificados").param("usuarioId", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value("MM-ABCD-EFGH"))
                .andExpect(jsonPath("$[0].cursoTitulo").value("Bombonería de Autor"))
                .andExpect(jsonPath("$[0].horas").value(3))
                .andExpect(jsonPath("$[0].fechaEmision").value("2026-12-02T19:00:00"));
    }

    @Test
    void listarSinCertificadosDevuelveListaVacia() throws Exception {
        when(service.listarPorUsuario(8L)).thenReturn(List.of());

        mockMvc.perform(get("/api/certificados").param("usuarioId", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listarSinUsuarioIdDevuelve400() throws Exception {
        mockMvc.perform(get("/api/certificados"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verificarCodigoExistenteDevuelve200() throws Exception {
        when(service.verificar("MM-ABCD-EFGH")).thenReturn(certificado());

        mockMvc.perform(get("/api/certificados/MM-ABCD-EFGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioNombre").value("Valentina Soto"))
                .andExpect(jsonPath("$.chef").value("Chef Matteo Rossi"));
    }

    @Test
    void verificarCodigoInexistenteDevuelve404() throws Exception {
        when(service.verificar("MM-0000-0000"))
                .thenThrow(new RecursoNoEncontradoException("No existe un certificado con el código MM-0000-0000"));

        mockMvc.perform(get("/api/certificados/MM-0000-0000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe un certificado con el código MM-0000-0000"));
    }
}
