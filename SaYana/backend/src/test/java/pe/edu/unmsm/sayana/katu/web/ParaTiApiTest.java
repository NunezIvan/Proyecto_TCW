package pe.edu.unmsm.sayana.katu.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class ParaTiApiTest {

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
    void paraTiPersonalizaRecomendadosPorFacultad() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/katu/para-ti").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Alumno"))
                .andExpect(jsonPath("$.facultad").value("FACULTAD DE ING. DE SISTEMAS E INFORMATICA"))
                .andExpect(jsonPath("$.recomendados.length()").value(3))
                .andExpect(jsonPath("$.recomendados[0].precio").isNumber())
                .andExpect(jsonPath("$.populares").isArray())
                .andExpect(jsonPath("$.packs.length()").value(3));
    }

    @Test
    void adminGlobalSinFacultadNoFijaUnaFacultad() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(get("/api/katu/para-ti").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facultad").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.recomendados.length()").value(6));
    }

    @Test
    void paraTiSinFacultadUsaCatalogoGeneral() throws Exception {
        String t = token("empresa@proveedor.demo");
        mockMvc.perform(get("/api/katu/para-ti").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recomendados.length()").value(6))
                .andExpect(jsonPath("$.populares.length()").value(6));
    }
}
