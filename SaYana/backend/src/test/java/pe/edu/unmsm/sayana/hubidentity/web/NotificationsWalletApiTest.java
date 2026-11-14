package pe.edu.unmsm.sayana.hubidentity.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class NotificationsWalletApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token(String correo) throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of("correo", correo, "password", "Sayana2026"));
        String respuesta = mockMvc.perform(post("/api/hub/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    @Test
    void bandejaListaConContador() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/notifications").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(1))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].tipo").value("EXPEDIENTE"))
                .andExpect(jsonPath("$.items[0].leida").value(false));
    }

    @Test
    void marcarLeidaReduceContador() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(post("/api/hub/notifications/1/read").header("Authorization", "Bearer " + t))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/hub/notifications").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(0));
    }

    @Test
    void marcarLeidaInexistenteResponde404() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(post("/api/hub/notifications/999999/read").header("Authorization", "Bearer " + t))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NO_ENCONTRADA"));
    }

    @Test
    void eventoSimuladoGeneraNotificacion() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(post("/api/hub/notifications/simular-evento").header("Authorization", "Bearer " + t))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("SOLICITUD"));
        mockMvc.perform(get("/api/hub/notifications").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(2))
                .andExpect(jsonPath("$.items.length()").value(3));
    }

    @Test
    void notificacionesSinTokenResponde401() throws Exception {
        mockMvc.perform(get("/api/hub/notifications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void eliminarNotificacionReduceLista() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(delete("/api/hub/notifications/1").header("Authorization", "Bearer " + t))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/hub/notifications").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(0))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void eliminarTodasDejaBandejaVacia() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(delete("/api/hub/notifications").header("Authorization", "Bearer " + t))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/hub/notifications").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noLeidas").value(0))
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void eliminarNotificacionAjenaResponde404() throws Exception {
        String t = token("tecnico@unmsm.edu.pe");
        mockMvc.perform(delete("/api/hub/notifications/1").header("Authorization", "Bearer " + t))
                .andExpect(status().isNotFound());
    }

    @Test
    void walletConComprobantes() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/wallet").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].subsistema",
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("KATU"))))
                .andExpect(jsonPath("$[0].tipo").value("BOLETA"))
                .andExpect(jsonPath("$[0].estado").value("EMITIDO"));
    }

    @Test
    void walletVaciaRespondeListaVacia() throws Exception {
        String t = token("tecnico@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/wallet").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void descargarComprobantePropio() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/wallet/1/descargar")
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("comprobante-boleta-00000123.pdf")))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void descargarComprobanteAjenoResponde404() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/wallet/3/descargar").header("Authorization", "Bearer " + t))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NO_ENCONTRADO"));
    }
}
