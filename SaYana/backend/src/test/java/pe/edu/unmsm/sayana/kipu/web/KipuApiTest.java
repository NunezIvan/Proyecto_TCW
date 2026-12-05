package pe.edu.unmsm.sayana.kipu.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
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
import pe.edu.unmsm.sayana.katu.repository.OrdenRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KipuApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrdenRepository ordenRepository;

    private String token(String correo) throws Exception {
        String cuerpo = objectMapper.writeValueAsString(Map.of("correo", correo, "password", "Sayana2026"));
        String respuesta = mockMvc.perform(post("/api/hub/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private long crearSolicitud(String token) throws Exception {
        return crearSolicitud(token, 1);
    }

    private long crearSolicitud(String token, long tramiteId) throws Exception {
        String respuesta = mockMvc.perform(post("/api/kipu/solicitudes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("tramiteId", tramiteId,
                                "celular", "999888777", "correo", "alumno@unmsm.edu.pe"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("REGISTRADO"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(respuesta, "$.id")).longValue();
    }

    private void subirArchivo(String token, long id, long requisitoId) throws Exception {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "documento.pdf", "application/pdf",
                "%PDF-1.4".getBytes());
        mockMvc.perform(multipart("/api/kipu/solicitudes/{id}/requisitos/{rid}/archivo", id, requisitoId)
                        .file(archivo).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    private String pagarSolicitud(String token, long id) throws Exception {
        String pago = mockMvc.perform(post("/api/kipu/solicitudes/{id}/pago", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ordenCodigo").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String codigo = JsonPath.read(pago, "$.ordenCodigo");
        mockMvc.perform(post("/api/katu/ordenes/{codigo}/pagar", codigo)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"metodo\":\"YAPE\"}"))
                .andExpect(status().isOk());
        return codigo;
    }

    @Test
    void catalogoConTramitesYRequisitos() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/kipu/tramites").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(28)))
                .andExpect(jsonPath("$[0].disponible").value(true))
                .andExpect(jsonPath("$[0].precio").isNumber());
        mockMvc.perform(get("/api/kipu/tramites/1").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requisitos.length()").value(2))
                .andExpect(jsonPath("$.requierePago").value(true))
                .andExpect(jsonPath("$.plantillas.length()").value(1))
                .andExpect(jsonPath("$.plantillas[0].nombre").value("Formato de solicitud"));
    }

    @Test
    void plantillaDescargable() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        String detalle = mockMvc.perform(get("/api/kipu/tramites/1")
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number plantillaId = JsonPath.read(detalle, "$.plantillas[0].id");
        mockMvc.perform(get("/api/kipu/tramites/1/plantillas/{pid}/archivo", plantillaId.longValue())
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("%PDF")));
    }

    @Test
    void adminGlobalVeElCatalogoCompleto() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(get("/api/kipu/tramites").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(46));
    }

    @Test
    void solicitanteCreaCorrigeYTecnicoAprueba() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        long id = crearSolicitud(alumno);

        String detalle = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number requisito1 = JsonPath.read(detalle, "$.requisitos[0].id");
        Number requisito2 = JsonPath.read(detalle, "$.requisitos[1].id");
        subirArchivo(alumno, id, requisito1.longValue());
        subirArchivo(alumno, id, requisito2.longValue());

        mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puedePagar").value(true))
                .andExpect(jsonPath("$.puedeRevisar").value(false));
        mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + tecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puedePagar").value(false))
                .andExpect(jsonPath("$.puedeRevisar").value(false));

        mockMvc.perform(get("/api/kipu/bandeja").param("facultad", "F0620")
                        .header("Authorization", "Bearer " + tecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());

        pagarSolicitud(alumno, id);

        mockMvc.perform(get("/api/kipu/bandeja").param("facultad", "F0620")
                        .header("Authorization", "Bearer " + tecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isNotEmpty());

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito1.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"OBSERVADO\",\"observacion\":\"Adjunta el documento legible.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requisitos[0].estado").value("OBSERVADO"));

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"OBSERVADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("OBSERVADO"))
                .andExpect(jsonPath("$.observacion")
                        .value(org.hamcrest.Matchers.containsString("Adjunta el documento legible.")));

        mockMvc.perform(post("/api/kipu/solicitudes/{id}/corregir", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isBadRequest());

        subirArchivo(alumno, id, requisito1.longValue());
        mockMvc.perform(post("/api/kipu/solicitudes/{id}/corregir", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CORREGIDO"));

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito1.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito2.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk());

        String aprobada = mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.requisitos[*].estado")
                        .value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("VISTO"))))
                .andExpect(jsonPath("$.requisitos[0].revisadoPorNombre").isNotEmpty())
                .andExpect(jsonPath("$.pagoEstado").value("USADO"))
                .andExpect(jsonPath("$.documentos.length()").value(1))
                .andExpect(jsonPath("$.eventos.length()").value(6))
                .andReturn().getResponse().getContentAsString();
        Number documentoId = JsonPath.read(aprobada, "$.documentos[0].id");
        mockMvc.perform(get("/api/kipu/solicitudes/{id}/documentos/{did}/archivo", id, documentoId.longValue())
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("%PDF")));
        String codigoVerificacion = JsonPath.read(aprobada, "$.documentos[0].codigoVerificacion");
        mockMvc.perform(get("/api/kipu/verificar/{codigo}", codigoVerificacion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.solicitudCodigo").isNotEmpty());

        mockMvc.perform(get("/api/hub/notifications").header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.subsistema == 'KIPU')]").isNotEmpty());
    }

    @Test
    void documentoResultanteObligatorioAntesDeAprobar() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        long id = crearSolicitud(alumno, 6);

        String detalle = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requiereDocumentoResultado").value(true))
                .andExpect(jsonPath("$.documentosResultado.length()").value(0))
                .andReturn().getResponse().getContentAsString();
        Number requisito1 = JsonPath.read(detalle, "$.requisitos[0].id");
        Number requisito2 = JsonPath.read(detalle, "$.requisitos[1].id");
        subirArchivo(alumno, id, requisito1.longValue());
        subirArchivo(alumno, id, requisito2.longValue());
        pagarSolicitud(alumno, id);

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito1.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito2.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("DOCUMENTO_RESULTADO_REQUERIDO"));

        MockMultipartFile carta = new MockMultipartFile("archivo", "carta-presentacion.pdf",
                "application/pdf", "%PDF-1.4".getBytes());
        mockMvc.perform(multipart("/api/kipu/solicitudes/{id}/documentos-resultado", id)
                        .file(carta)
                        .param("nombre", "Carta de presentación")
                        .header("Authorization", "Bearer " + tecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentosResultado.length()").value(1))
                .andExpect(jsonPath("$.documentosResultado[0].nombre").value("Carta de presentación"));

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.documentosResultado.length()").value(1));

        String aprobada = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number documentoId = JsonPath.read(aprobada, "$.documentosResultado[0].id");
        mockMvc.perform(get("/api/kipu/solicitudes/{id}/documentos-resultado/{did}/archivo", id,
                        documentoId.longValue())
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("%PDF")));
    }

    @Test
    void solicitudSinAdjuntosPuedeObservarsePeroNoMarcarVisto() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        pagarSolicitud(alumno, id);

        String detalle = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number requisito = JsonPath.read(detalle, "$.requisitos[0].id");
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"OBSERVADO\",\"observacion\":\"No se adjuntó ningún documento.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("OBSERVADO"));
    }

    @Test
    void aprobacionBloqueadaHastaMarcarTodosLosDocumentos() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        String detalle = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number requisito1 = JsonPath.read(detalle, "$.requisitos[0].id");
        Number requisito2 = JsonPath.read(detalle, "$.requisitos[1].id");
        subirArchivo(alumno, id, requisito1.longValue());
        subirArchivo(alumno, id, requisito2.longValue());

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("PAGO_PENDIENTE"));

        pagarSolicitud(alumno, id);
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("REQUISITOS_PENDIENTES"));

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito1.longValue())
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito1.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/requisitos/{rid}/revision", id, requisito2.longValue())
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"));
    }

    @Test
    void tecnicoTambienSolicitaYAlumnoNoRevisa() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        mockMvc.perform(post("/api/kipu/solicitudes")
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tramiteId\":1}"))
                .andExpect(status().isCreated());
        long id = crearSolicitud(alumno);
        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminAcotadoSoloGestionaTramitesDeSuFacultad() throws Exception {
        String acotado = token("admin.fisi@unmsm.edu.pe");
        mockMvc.perform(get("/api/kipu/admin/tramites").header("Authorization", "Bearer " + acotado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.facultadCodigo != 'F0620')]").isEmpty());

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("codigo", "TEST-KIPU");
        cuerpo.put("nombre", "Trámite de prueba");
        cuerpo.put("categoriaId", 1);
        cuerpo.put("facultadCodigo", "F0620");
        cuerpo.put("tipo", "NO_TUPA");
        cuerpo.put("disponible", true);
        cuerpo.put("orden", 99);
        mockMvc.perform(post("/api/kipu/admin/tramites")
                        .header("Authorization", "Bearer " + acotado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cuerpo)))
                .andExpect(status().isCreated());

        cuerpo.put("facultadCodigo", "F0601");
        mockMvc.perform(post("/api/kipu/admin/tramites")
                        .header("Authorization", "Bearer " + acotado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cuerpo)))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazoDeSolicitudPagadaDejaReembolsoPendiente() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        String detalle = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number requisito1 = JsonPath.read(detalle, "$.requisitos[0].id");
        Number requisito2 = JsonPath.read(detalle, "$.requisitos[1].id");
        subirArchivo(alumno, id, requisito1.longValue());
        subirArchivo(alumno, id, requisito2.longValue());
        pagarSolicitud(alumno, id);

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"RECHAZADO\",\"observacion\":\"No cumple el requisito.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"))
                .andExpect(jsonPath("$.pagoEstado").value("REEMBOLSO_PENDIENTE"));
    }

    @Test
    void ordenVencidaSeRegeneraAlPagar() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        String primerPago = mockMvc.perform(post("/api/kipu/solicitudes/{id}/pago", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String primerCodigo = JsonPath.read(primerPago, "$.ordenCodigo");
        var orden = ordenRepository.findByCodigoAndUsuarioId(primerCodigo, 4L).orElseThrow();
        orden.setEstado("VENCIDA");
        orden.setExpiraEn(LocalDateTime.now().minusMinutes(1));
        ordenRepository.save(orden);

        String segundoPago = mockMvc.perform(post("/api/kipu/solicitudes/{id}/pago", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String segundoCodigo = JsonPath.read(segundoPago, "$.ordenCodigo");
        org.junit.jupiter.api.Assertions.assertNotEquals(primerCodigo, segundoCodigo);
    }

    @Test
    void pagoVencidoBloqueaAprobacionYReembolsoAdministrativo() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        String codigo = pagarSolicitud(alumno, id);
        var orden = ordenRepository.findByCodigoAndUsuarioId(codigo, 4L).orElseThrow();
        orden.setVigenteHasta(LocalDateTime.now().minusDays(1));
        ordenRepository.save(orden);

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"APROBADO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("PAGO_VENCIDO"));
    }

    @Test
    void reembolsoAdministrativoDeSolicitudRechazada() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        String admin = token("admin@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        pagarSolicitud(alumno, id);

        mockMvc.perform(patch("/api/kipu/solicitudes/{id}/estado", id)
                        .header("Authorization", "Bearer " + tecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"RECHAZADO\",\"observacion\":\"No corresponde.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagoEstado").value("REEMBOLSO_PENDIENTE"));

        mockMvc.perform(get("/api/kipu/admin/pagos").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.solicitudId == " + id + ")].pagoEstado")
                        .value(org.hamcrest.Matchers.hasItem("REEMBOLSO_PENDIENTE")));

        mockMvc.perform(patch("/api/kipu/admin/pagos/{id}/reembolso", id)
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":\"Devolución de prueba\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagoEstado").value("REEMBOLSADO"));
    }

    @Test
    void versionadoDeDocumentosYReporteCsv() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String tecnico = token("tecnico@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        String detalle = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number requisito = JsonPath.read(detalle, "$.requisitos[0].id");
        subirArchivo(alumno, id, requisito.longValue());
        subirArchivo(alumno, id, requisito.longValue());
        String actualizado = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requisitos[0].versiones.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        Number versionId = JsonPath.read(actualizado, "$.requisitos[0].versiones[0].id");
        mockMvc.perform(get("/api/kipu/solicitudes/{id}/requisitos/{rid}/versiones/{vid}/archivo",
                        id, requisito.longValue(), versionId.longValue())
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("%PDF")));

        mockMvc.perform(get("/api/kipu/reportes/solicitudes.csv").header("Authorization", "Bearer " + tecnico))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("codigo,")));
    }

    @Test
    void tupaPublicoSinSesion() throws Exception {
        mockMvc.perform(get("/api/kipu/publico/tramites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(10)))
                .andExpect(jsonPath("$[0].precio").doesNotExist());
        String detalle = mockMvc.perform(get("/api/kipu/publico/tramites/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plantillas.length()").value(1))
                .andReturn().getResponse().getContentAsString();
        Number plantillaId = JsonPath.read(detalle, "$.plantillas[0].id");
        mockMvc.perform(get("/api/kipu/publico/tramites/1/plantillas/{id}/archivo", plantillaId.longValue()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("%PDF")));
    }

    @Test
    void requisitoCondicionadoPorPerfilInstitucional() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        String adminFisi = token("admin.fisi@unmsm.edu.pe");
        mockMvc.perform(post("/api/kipu/solicitudes")
                        .header("Authorization", "Bearer " + alumno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tramiteId\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.requisitos.length()").value(2));
        mockMvc.perform(post("/api/kipu/solicitudes")
                        .header("Authorization", "Bearer " + adminFisi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tramiteId\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.requisitos.length()").value(1));
    }

    @Test
    void archivoConFirmaInvalidaEsRechazado() throws Exception {
        String alumno = token("alumno@unmsm.edu.pe");
        long id = crearSolicitud(alumno);
        String detalle = mockMvc.perform(get("/api/kipu/solicitudes/{id}", id)
                        .header("Authorization", "Bearer " + alumno))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number requisito = JsonPath.read(detalle, "$.requisitos[0].id");
        MockMultipartFile falso = new MockMultipartFile("archivo", "falso.pdf", "application/pdf",
                "texto plano".getBytes());
        mockMvc.perform(multipart("/api/kipu/solicitudes/{id}/requisitos/{rid}/archivo", id,
                        requisito.longValue())
                        .file(falso).header("Authorization", "Bearer " + alumno))
                .andExpect(status().isBadRequest());
    }
}
