package pe.edu.unmsm.sayana.hubidentity.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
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
class AdminDashboardApiTest {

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

    private Map<String, Object> altaUsuario(String documento, String correo, String rol) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("tipoDocumento", "DNI");
        datos.put("numeroDocumento", documento);
        datos.put("nombres", "Nuevo");
        datos.put("apellidos", "Usuario");
        datos.put("correo", correo);
        datos.put("password", "ClaveSegura1");
        datos.put("rol", rol);
        datos.put("perfil", "ESTUDIANTE");
        return datos;
    }

    @Test
    void altaDeUsuarioOk() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(post("/api/hub/admin/users")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                altaUsuario("81000001", "nuevo.admin@unmsm.edu.pe", "SOLICITANTE"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]").value("SOLICITANTE"))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void altaDuplicadaPorCorreo() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(post("/api/hub/admin/users")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                altaUsuario("81000002", "alumno@unmsm.edu.pe", "SOLICITANTE"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("CORREO_DUPLICADO"));
    }

    @Test
    void altaDuplicadaPorDocumento() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(post("/api/hub/admin/users")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                altaUsuario("70000004", "otro.alumno@unmsm.edu.pe", "SOLICITANTE"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("DOCUMENTO_DUPLICADO"));
    }

    @Test
    void editarUsuarioCambiaRolYNombre() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        Map<String, Object> edicion = new HashMap<>();
        edicion.put("nombres", "Alumno Editado");
        edicion.put("apellidos", "Demo");
        edicion.put("correo", "alumno@unmsm.edu.pe");
        edicion.put("rol", "TECNICO");
        edicion.put("perfil", "ADMINISTRATIVO");
        mockMvc.perform(put("/api/hub/admin/users/4")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edicion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Alumno Editado Demo"))
                .andExpect(jsonPath("$.roles[0]").value("TECNICO"));
    }

    @Test
    void desactivarUsuarioBloqueaSuLogin() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(patch("/api/hub/admin/users/4/estado")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"activo\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));

        String cuerpo = objectMapper.writeValueAsString(Map.of("correo", "alumno@unmsm.edu.pe", "password", "Sayana2026"));
        mockMvc.perform(post("/api/hub/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("CUENTA_INACTIVA"));
    }

    @Test
    void administradorNoPuedeDesactivarseASiMismo() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(patch("/api/hub/admin/users/1/estado")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"activo\": false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("AUTO_DESACTIVACION"));
    }

    @Test
    void solicitanteNoAccedeAGestionDeUsuarios() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/admin/users").header("Authorization", "Bearer " + t))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SIN_PERMISO"));
    }

    @Test
    void listarCatalogoTipoDocumento() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/admin/catalogs/tipo-documento").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.codigo=='DNI')]").exists());
    }

    @Test
    void listarCatalogoRol() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/admin/catalogs/rol").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.codigo=='ADMINISTRADOR')]").exists())
                .andExpect(jsonPath("$[?(@.codigo=='SOLICITANTE')]").exists());
    }

    @Test
    void catalogoDesconocidoResponde404() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/admin/catalogs/parametro").header("Authorization", "Bearer " + t))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("CATALOGO_DESCONOCIDO"));
    }

    @Test
    void supervisorConsultaDashboard() throws Exception {
        String t = token("supervisor@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/dashboard/summary").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarios.total").isNumber())
                .andExpect(jsonPath("$.usuarios.porPerfil.ESTUDIANTE").isNumber())
                .andExpect(jsonPath("$.sesiones").isNumber())
                .andExpect(jsonPath("$.comprobantes.montoTotal").isNumber())
                .andExpect(jsonPath("$.solicitudes.total").isNumber())
                .andExpect(jsonPath("$.solicitudes.pendientes").isNumber())
                .andExpect(jsonPath("$.solicitudes.promedioAtencionDias").isNumber());
    }

    @Test
    void matrizDeRolesExponeCapacidades() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/admin/roles/matriz").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles.length()").value(5))
                .andExpect(jsonPath("$.capacidades[?(@.codigo=='REVISAR_KIPU')]").isNotEmpty())
                .andExpect(jsonPath("$.capacidades[?(@.codigo=='APROBAR_RESERVAS')]").isNotEmpty());
    }

    @Test
    void dashboardAnaliticoPorSubsistemas() throws Exception {
        String t = token("supervisor@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/dashboard/analytics").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.general.usuariosTotal").isNumber())
                .andExpect(jsonPath("$.katu.porEstado").isMap())
                .andExpect(jsonPath("$.kipu.total").isNumber())
                .andExpect(jsonPath("$.kipu.porEstado").isMap())
                .andExpect(jsonPath("$.kancha.reservas").isNumber())
                .andExpect(jsonPath("$.kancha.topEspacios").isArray());
    }

    @Test
    void dashboardRespetaRangoDeFechas() throws Exception {
        String t = token("supervisor@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/dashboard/summary")
                        .param("desde", LocalDate.now().toString())
                        .param("hasta", LocalDate.now().toString())
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sesiones").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/hub/dashboard/summary")
                        .param("desde", "2020-01-01")
                        .param("hasta", "2020-01-02")
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sesiones").value(0));
    }

    @Test
    void solicitanteNoAccedeAlDashboard() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/hub/dashboard/summary").header("Authorization", "Bearer " + t))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SIN_PERMISO"));
    }
}
