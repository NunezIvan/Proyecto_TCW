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

    @Test
    void soloElSolicitantePuedeResenar() throws Exception {
        String tecnico = token("tecnico@unmsm.edu.pe");
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "modulo", "KANCHA", "tipo", "RESERVA", "referenciaId", 1,
                "calificacion", 5, "comentario", "Reseña de alguien ajeno"));
        mockMvc.perform(post("/api/resenas")
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SIN_PERMISO"));
    }

    @Test
    void solicitanteValidaFlujoAntesDeResenar() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "modulo", "KANCHA", "tipo", "RESERVA", "referenciaId", 1,
                "calificacion", 4, "comentario", "Proceso aún pendiente"));
        mockMvc.perform(post("/api/resenas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("FLUJO_NO_TERMINADO"));
    }

    @Test
    void solicitanteResenaSuSolicitudTerminada() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "modulo", "KIPU", "tipo", "SOLICITUD", "referenciaId", 1001,
                "calificacion", 5, "comentario", "Atención clara y rápida"));
        mockMvc.perform(post("/api/resenas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(5));
        mockMvc.perform(get("/api/resenas")
                        .param("modulo", "KIPU").param("tipo", "SOLICITUD").param("referenciaId", "1001")
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.miResena.calificacion").value(5));
    }

    @Test
    void staffPuedeVerResumenYUsuarioAjenoNo() throws Exception {
        String admin = token("admin@unmsm.edu.pe");
        String empresa = token("empresa@proveedor.demo");
        mockMvc.perform(get("/api/resenas")
                        .param("modulo", "KIPU").param("tipo", "SOLICITUD").param("referenciaId", "1001")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/resenas")
                        .param("modulo", "KIPU").param("tipo", "SOLICITUD").param("referenciaId", "1001")
                        .header("Authorization", "Bearer " + empresa))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("SIN_PERMISO"));
    }

    @Test
    void actualizarResenaExistenteNoDuplica() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String cuerpo = objectMapper.writeValueAsString(Map.of(
                "modulo", "KIPU", "tipo", "SOLICITUD", "referenciaId", 1001,
                "calificacion", 4, "comentario", "Primera"));
        mockMvc.perform(post("/api/resenas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk());
        cuerpo = objectMapper.writeValueAsString(Map.of(
                "modulo", "KIPU", "tipo", "SOLICITUD", "referenciaId", 1001,
                "calificacion", 5, "comentario", "Actualizada"));
        mockMvc.perform(post("/api/resenas")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(5));
        mockMvc.perform(get("/api/resenas")
                        .param("modulo", "KIPU").param("tipo", "SOLICITUD").param("referenciaId", "1001")
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void tecnicoPuedeLeerLaBandejaDeResenasDeSuFacultad() throws Exception {
        String tecnico = token("tecnico@unmsm.edu.pe");
        mockMvc.perform(get("/api/resenas/bandeja")
                        .param("modulo", "KIPU")
                        .param("facultad", "F0620")
                        .header("Authorization", "Bearer " + tecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modulo").value("KIPU"))
                .andExpect(jsonPath("$.distribucion").exists());
    }

    @Test
    void solicitanteNoAccedeALaBandejaDeResenas() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/resenas/bandeja")
                        .param("modulo", "KIPU")
                        .param("facultad", "F0620")
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isForbidden());
    }
}
