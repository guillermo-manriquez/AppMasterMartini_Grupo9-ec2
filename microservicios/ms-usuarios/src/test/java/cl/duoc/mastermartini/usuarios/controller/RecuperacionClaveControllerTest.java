package cl.duoc.mastermartini.usuarios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.duoc.mastermartini.usuarios.dto.RestablecerClaveRequest;
import cl.duoc.mastermartini.usuarios.exception.ValidacionException;
import cl.duoc.mastermartini.usuarios.service.RecuperacionClaveService;
import cl.duoc.mastermartini.usuarios.service.UsuarioService;

/**
 * Pruebas MockMvc de POST /api/usuarios/recuperar y POST /api/usuarios/restablecer (M09).
 */
@WebMvcTest(UsuarioController.class)
class RecuperacionClaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService service;

    @MockitoBean
    private RecuperacionClaveService recuperacion;

    @Test
    void recuperarDevuelve202ConMensaje() throws Exception {
        mockMvc.perform(post("/api/usuarios/recuperar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"demo@mastermartini.cl\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.mensaje").value(RecuperacionClaveService.MENSAJE_SOLICITUD));

        verify(recuperacion).solicitar("demo@mastermartini.cl");
    }

    @Test
    void recuperarConCorreoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/usuarios/recuperar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"no-es-correo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.correo").value("El correo no tiene un formato válido"));

        verifyNoInteractions(recuperacion);
    }

    @Test
    void restablecerCorrectoDevuelve200() throws Exception {
        mockMvc.perform(post("/api/usuarios/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"demo@mastermartini.cl\",\"codigo\":\"123456\",\"nuevaClave\":\"Nueva2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Contraseña actualizada. Ya puedes iniciar sesión"));

        ArgumentCaptor<RestablecerClaveRequest> captor = ArgumentCaptor.forClass(RestablecerClaveRequest.class);
        verify(recuperacion).restablecer(captor.capture());
        org.assertj.core.api.Assertions.assertThat(captor.getValue().getNuevaClave()).isEqualTo("Nueva2026");
    }

    @Test
    void restablecerConCodigoInvalidoDevuelve400() throws Exception {
        doThrow(new ValidacionException("codigo", RecuperacionClaveService.MENSAJE_CODIGO_INVALIDO))
                .when(recuperacion).restablecer(any(RestablecerClaveRequest.class));

        mockMvc.perform(post("/api/usuarios/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"demo@mastermartini.cl\",\"codigo\":\"000000\",\"nuevaClave\":\"Nueva2026\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.codigo").value(RecuperacionClaveService.MENSAJE_CODIGO_INVALIDO));
    }

    @Test
    void restablecerConFormatoInvalidoDevuelve400SinLlamarAlServicio() throws Exception {
        mockMvc.perform(post("/api/usuarios/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"demo@mastermartini.cl\",\"codigo\":\"12ab\",\"nuevaClave\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").value("El código tiene 6 dígitos"))
                .andExpect(jsonPath("$.errores.nuevaClave").value("La clave debe tener entre 6 y 72 caracteres"));

        verify(recuperacion, never()).restablecer(any());
    }
}
