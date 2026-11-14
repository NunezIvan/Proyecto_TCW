package pe.edu.unmsm.sayana.hubidentity.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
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
class PerfilApiTest {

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
    void obtenerPerfil() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/profile").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("alumno@unmsm.edu.pe"))
                .andExpect(jsonPath("$.roles[0]").value("SOLICITANTE"))
                .andExpect(jsonPath("$.tipoDocumento").value("DNI"))
                .andExpect(jsonPath("$.nombres").isNotEmpty())
                .andExpect(jsonPath("$.celular").isNotEmpty());
    }

    @Test
    void actualizarPerfil() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(put("/api/hub/profile")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"Alumno Nuevo","apellidoPaterno":"Demo","apellidoMaterno":"Prueba",
                                 "celular":"999888777","correoPersonal":"nuevo@correo.com","sexo":"M",
                                 "estadoCivil":"Soltero","fechaNacimiento":"2003-11-05","distrito":"Lima"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Alumno Nuevo Demo Prueba"))
                .andExpect(jsonPath("$.celular").value("999888777"))
                .andExpect(jsonPath("$.apellidoPaterno").value("Demo"));
    }

    @Test
    void cambiarPasswordActualIncorrecta() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(put("/api/hub/profile/password")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"passwordActual\":\"incorrecta\",\"passwordNueva\":\"NuevaClave123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("PASSWORD_ACTUAL_INCORRECTA"));
    }

    @Test
    void cambiarPasswordCorrectamente() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(put("/api/hub/profile/password")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"passwordActual\":\"Sayana2026\",\"passwordNueva\":\"NuevaClave123\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void listarSesionesConDispositivo() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/profile/sessions").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[0].dispositivo").isNotEmpty())
                .andExpect(jsonPath("$[0].expiraEn").exists())
                .andExpect(jsonPath("$[0].actual").value(true));
    }

    @Test
    void revocarUnaSesion() throws Exception {
        token("alumno@unmsm.edu.pe");
        String t2 = token("alumno@unmsm.edu.pe");
        String cuerpo = mockMvc.perform(get("/api/hub/profile/sessions").header("Authorization", "Bearer " + t2))
                .andReturn().getResponse().getContentAsString();
        List<Integer> ids = JsonPath.read(cuerpo, "$[?(@.actual == false)].id");
        Integer idOtra = ids.get(0);

        mockMvc.perform(delete("/api/hub/profile/sessions/" + idOtra).header("Authorization", "Bearer " + t2))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/hub/profile/sessions").header("Authorization", "Bearer " + t2))
                .andExpect(jsonPath("$[?(@.id == " + idOtra + ")].revocada").value(true));
    }

    @Test
    void cerrarTodasLasDemasSesiones() throws Exception {
        token("alumno@unmsm.edu.pe");
        String t2 = token("alumno@unmsm.edu.pe");
        mockMvc.perform(delete("/api/hub/profile/sessions").header("Authorization", "Bearer " + t2))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/hub/profile/sessions").header("Authorization", "Bearer " + t2))
                .andExpect(jsonPath("$[?(@.actual == true)].revocada").value(false))
                .andExpect(jsonPath("$[?(@.actual == false)].revocada").value(true));
    }

    @Test
    void perfilSinTokenResponde401() throws Exception {
        mockMvc.perform(get("/api/hub/profile")).andExpect(status().isUnauthorized());
    }
}
