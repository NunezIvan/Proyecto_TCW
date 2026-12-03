package pe.edu.unmsm.sayana.shared.resenas.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
class ResenaApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private String token(String correo) throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of("correo", correo, "password", "Sayana2026"));
        String respuesta = mockMvc.perform(post("/api/hub/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    @Test
    void rechazaResenaCuandoFlujoNoTermino() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "modulo", "KIPU", "tipo", "SOLICITUD", "referenciaId", 1,
                "calificacion", 5, "comentario", "Muy buen trámite"));
        mockMvc.perform(post("/api/resenas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void validaCalificacionFueraDeRango() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "modulo", "KANCHA", "tipo", "RESERVA", "referenciaId", 1,
                "calificacion", 9, "comentario", "x"));
        mockMvc.perform(post("/api/resenas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest());
    }
}
