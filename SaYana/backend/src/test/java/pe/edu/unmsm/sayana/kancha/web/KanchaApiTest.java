package pe.edu.unmsm.sayana.kancha.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KanchaApiTest {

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
    void espaciosYReservaConAprobacion() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        String supervisor = token("supervisor@unmsm.edu.pe");
        mockMvc.perform(get("/api/kancha/espacios").header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(5)));
        mockMvc.perform(get("/api/kancha/categorias").header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(3)));

        String fecha = LocalDate.now().plusDays(20).toString();
        Map<String, Object> reserva = Map.of(
                "espacioId", 1,
                "inicio", fecha + "T09:00:00",
                "fin", fecha + "T11:00:00",
                "motivo", "Reunión de prueba");
        String creada = mockMvc.perform(post("/api/kancha/reservas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reserva)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(creada, "$.id");

        mockMvc.perform(post("/api/kancha/reservas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reserva)))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/kancha/reservas/{id}/estado", id.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADA\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/kancha/reservas/{id}/estado", id.longValue())
                        .header("Authorization", "Bearer " + supervisor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));
    }

    @Test
    void incidenciaSeReportaAsignaYResuelve() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        Map<String, Object> incidencia = Map.of(
                "categoriaId", 1,
                "espacioId", 1,
                "prioridad", "ALTA",
                "descripcion", "Luminaria dañada en el aula.",
                "ubicacion", "Pabellón A, primer piso");
        String creada = mockMvc.perform(post("/api/kancha/incidencias")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(incidencia)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("REPORTADO"))
                .andExpect(jsonPath("$.fechaLimite").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(creada, "$.id");

        mockMvc.perform(patch("/api/kancha/incidencias/{id}/asignar", id.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADO"));

        mockMvc.perform(patch("/api/kancha/incidencias/{id}/estado", id.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_ATENCION\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_ATENCION"));

        MockMultipartFile foto = new MockMultipartFile("archivo", "foto.png", "image/png",
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0});
        mockMvc.perform(multipart("/api/kancha/incidencias/{id}/foto", id.longValue())
                        .file(foto).header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tieneFoto").value(true));

        mockMvc.perform(patch("/api/kancha/incidencias/{id}/estado", id.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"RESUELTO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RESUELTO"));
    }

    @Test
    void alumnoNoAccedeBandejaNiAdmin() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/kancha/bandeja/reservas").header("Authorization", "Bearer " + alumno))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/kancha/admin/espacios").header("Authorization", "Bearer " + alumno))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreaEspacioYCategoria() throws Exception {
        String admin = token("admin@unmsm.edu.pe");
        Map<String, Object> espacio = Map.of(
                "codigo", "AULA-TEST", "nombre", "Aula de prueba", "tipo", "AULA",
                "facultadCodigo", "F0620", "ubicacion", "Pabellón de prueba",
                "capacidad", 30, "tarifaHora", 10, "requiereAprobacion", true, "activo", true);
        mockMvc.perform(post("/api/kancha/admin/espacios")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(espacio)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("AULA-TEST"));
        mockMvc.perform(post("/api/kancha/admin/categorias")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Categoría de prueba\",\"icono\":\"pi-star\"}"))
                .andExpect(status().isCreated());
    }
}
