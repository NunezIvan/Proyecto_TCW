package pe.edu.unmsm.sayana.hubidentity.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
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
class AuthApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String json(Map<String, Object> datos) throws Exception {
        return objectMapper.writeValueAsString(datos);
    }

    private Map<String, Object> registroNatural(String dni, String correo) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("dni", dni);
        datos.put("nombres", "Ana");
        datos.put("apellidos", "Pérez");
        datos.put("correo", correo);
        datos.put("password", "ClaveSegura1");
        datos.put("telefono", "999111222");
        return datos;
    }

    private Map<String, Object> registroLegal(String ruc, String correo) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("ruc", ruc);
        datos.put("razonSocial", "Empresa Demo SAC");
        datos.put("representante", "Representante Demo");
        datos.put("correo", correo);
        datos.put("password", "ClaveSegura1");
        return datos;
    }

    @Test
    void registroNaturalOk() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/natural")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroNatural("80000001", "ana.perez@correo.com"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.roles[0]").value("SOLICITANTE"));
    }

    @Test
    void registroNaturalDniConFormatoInvalido() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/natural")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroNatural("1234", "corta@correo.com"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDACION"));
    }

    @Test
    void registroNaturalDniInexistente() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/natural")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroNatural("00000000", "nadie@correo.com"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("DNI_INVALIDO"));
    }

    @Test
    void registroNaturalCorreoDuplicado() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/natural")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroNatural("80000002", "alumno@unmsm.edu.pe"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("CORREO_DUPLICADO"));
    }

    @Test
    void registroNaturalDocumentoDuplicado() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/natural")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroNatural("70000004", "otro.correo@correo.com"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("DOCUMENTO_DUPLICADO"));
    }

    @Test
    void registroLegalOk() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/legal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroLegal("20987654326", "contacto@empresa-demo.com"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.organizacion").value("Empresa Demo SAC"));
    }

    @Test
    void registroLegalRucConDigitoInvalido() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/legal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroLegal("20987654321", "contacto2@empresa-demo.com"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("RUC_INVALIDO"));
    }

    @Test
    void registroLegalRucNoJuridico() throws Exception {
        mockMvc.perform(post("/api/hub/auth/register/legal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(registroLegal("10123456781", "contacto3@empresa-demo.com"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("RUC_NO_JURIDICO"));
    }

    @Test
    void loginOk() throws Exception {
        mockMvc.perform(post("/api/hub/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", "alumno@unmsm.edu.pe", "password", "Sayana2026"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.correo").value("alumno@unmsm.edu.pe"));
    }

    @Test
    void loginPasswordIncorrecta() throws Exception {
        mockMvc.perform(post("/api/hub/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", "alumno@unmsm.edu.pe", "password", "incorrecta"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("CREDENCIALES_INVALIDAS"));
    }

    @Test
    void loginCorreoDesconocido() throws Exception {
        mockMvc.perform(post("/api/hub/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", "nadie@unmsm.edu.pe", "password", "Sayana2026"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("CREDENCIALES_INVALIDAS"));
    }

    @Test
    void ssoInstitucionalOk() throws Exception {
        mockMvc.perform(post("/api/hub/auth/sso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", "admin@unmsm.edu.pe"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.roles[0]").value("ADMINISTRADOR"))
                .andExpect(jsonPath("$.usuario.perfil").value("ADMINISTRATIVO"));
    }

    @Test
    void ssoCorreoNoInstitucional() throws Exception {
        mockMvc.perform(post("/api/hub/auth/sso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", "usuario@gmail.com"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("SSO_NO_INSTITUCIONAL"));
    }

    @Test
    void ssoAprovisionaUsuarioNuevo() throws Exception {
        mockMvc.perform(post("/api/hub/auth/sso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("correo", "nuevo.institucional@unmsm.edu.pe"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.roles[0]").value("SOLICITANTE"))
                .andExpect(jsonPath("$.usuario.perfil").value("ESTUDIANTE"));
    }

    @Test
    void ssoAprovisionamientoIdempotente() throws Exception {
        String cuerpo = json(Map.of("correo", "repetido.institucional@unmsm.edu.pe"));
        mockMvc.perform(post("/api/hub/auth/sso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/hub/auth/sso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.correo").value("repetido.institucional@unmsm.edu.pe"));
    }
}
