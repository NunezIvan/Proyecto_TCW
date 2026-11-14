package pe.edu.unmsm.sayana.hubidentity.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.util.LinkedHashMap;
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
class AdminAcotadoApiTest {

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
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    @Test
    void listaSoloUsuariosDeSuFacultad() throws Exception {
        String t = token("admin.fisi@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/admin/users").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == 4)]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.id == 5)]").isEmpty());
    }

    @Test
    void noCreaUsuariosFueraDeSuFacultad() throws Exception {
        String t = token("admin.fisi@unmsm.edu.pe");
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("tipoDocumento", "DNI");
        cuerpo.put("numeroDocumento", "79999991");
        cuerpo.put("nombres", "Usuario");
        cuerpo.put("apellidos", "Ajeno");
        cuerpo.put("correo", "ajeno.acotado@unmsm.edu.pe");
        cuerpo.put("password", "Sayana2026");
        cuerpo.put("facultadCodigo", "F0601");
        mockMvc.perform(post("/api/hub/admin/users")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cuerpo)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SIN_PERMISO"));
    }

    @Test
    void noAdministraFacultadesNiCatalogos() throws Exception {
        String t = token("admin.fisi@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/admin/catalogs/tipo-documento").header("Authorization", "Bearer " + t))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/hub/admin/facultades")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"F9999\",\"nombre\":\"FACULTAD PRUEBA\",\"orden\":99}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void gestionaPreciosSoloDeSuFacultad() throws Exception {
        String t = token("admin.fisi@unmsm.edu.pe");
        mockMvc.perform(get("/api/katu/admin/precios").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.facultadCodigo != 'F0620')]").isEmpty());

        mockMvc.perform(post("/api/katu/admin/precios")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"servicioId\":2,\"facultadCodigo\":\"F0620\",\"precio\":30.00}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/katu/admin/precios")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"servicioId\":2,\"facultadCodigo\":\"F0601\",\"precio\":30.00}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SIN_PERMISO"));
    }

    @Test
    void meIncluyeAmbitosPorFacultad() throws Exception {
        String t = token("tecnico@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/auth/me").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ambitos[?(@.facultadCodigo == 'F0620')].roles[0]").value("TECNICO"))
                .andExpect(jsonPath("$.ambitos[?(@.facultadCodigo == 'F0607')].roles[0]").value("SUPERVISOR"));
    }
}
