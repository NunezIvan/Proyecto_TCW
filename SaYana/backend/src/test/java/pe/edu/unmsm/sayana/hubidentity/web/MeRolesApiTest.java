package pe.edu.unmsm.sayana.hubidentity.web;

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
class MeRolesApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String obtenerToken(String correo, String password) throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of("correo", correo, "password", password));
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
    void meSinTokenRespondeNoAutenticado() throws Exception {
        mockMvc.perform(get("/api/hub/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("NO_AUTENTICADO"));
    }

    @Test
    void meConTokenInvalidoRespondeNoAutenticado() throws Exception {
        mockMvc.perform(get("/api/hub/auth/me").header("Authorization", "Bearer token.falso.invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("NO_AUTENTICADO"));
    }

    @Test
    void meConTokenValidoDevuelvePerfil() throws Exception {
        String token = obtenerToken("alumno@unmsm.edu.pe", "Sayana2026");
        mockMvc.perform(get("/api/hub/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("alumno@unmsm.edu.pe"))
                .andExpect(jsonPath("$.roles[0]").value("SOLICITANTE"))
                .andExpect(jsonPath("$.perfil").value("ESTUDIANTE"));
    }

    @Test
    void endpointAdminSinPermisoResponde403() throws Exception {
        String token = obtenerToken("alumno@unmsm.edu.pe", "Sayana2026");
        mockMvc.perform(get("/api/hub/admin/ping").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SIN_PERMISO"));
    }

    @Test
    void endpointAdminConAdministradorRespondeOk() throws Exception {
        String token = obtenerToken("admin@unmsm.edu.pe", "Sayana2026");
        mockMvc.perform(get("/api/hub/admin/ping").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }
}
