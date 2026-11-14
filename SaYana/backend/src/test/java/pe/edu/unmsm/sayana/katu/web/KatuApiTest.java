package pe.edu.unmsm.sayana.katu.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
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
class KatuApiTest {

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
    void catalogoConServiciosYPrecioDeFacultad() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/katu/catalogo").param("tamano", "30").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(48))
                .andExpect(jsonPath("$.contenido[0].precio").isNumber());
    }

    @Test
    void flujoCompraCompletoGeneraBoletaYPdf() throws Exception {
        String t = token("alumno@unmsm.edu.pe");

        mockMvc.perform(delete("/api/katu/carrito").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/katu/carrito/items")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("servicioId", 1, "cantidad", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadItems").value(1));

        String ordenJson = mockMvc.perform(post("/api/katu/ordenes")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "tipoComprobante", "BOLETA",
                                "docNumero", "70000004"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        String codigo = JsonPath.read(ordenJson, "$.codigo");
        assertThat(codigo).matches("P[A-Z0-9]{7}-[A-Z0-9]{2}");

        String pagoJson = mockMvc.perform(post("/api/katu/ordenes/{codigo}/pagar", codigo)
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("metodo", "YAPE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADA"))
                .andReturn().getResponse().getContentAsString();
        Integer comprobanteId = JsonPath.read(pagoJson, "$.comprobanteId");
        assertThat(comprobanteId).isNotNull();

        mockMvc.perform(get("/api/katu/comprobantes/{id}", comprobanteId).header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("BOLETA"))
                .andExpect(jsonPath("$.serie").value("B061"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.observacion").value("PAGO KATU: " + codigo));

        byte[] pdf = mockMvc.perform(get("/api/katu/comprobantes/{id}/pdf", comprobanteId)
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdf, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
        assertThat(pdf.length).isGreaterThan(1000);
    }

    @Test
    void facturaRequiereRucYOnceDigitos() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(delete("/api/katu/carrito").header("Authorization", "Bearer " + t));
        mockMvc.perform(post("/api/katu/carrito/items")
                .header("Authorization", "Bearer " + t)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("servicioId", 2, "cantidad", 1))));

        mockMvc.perform(post("/api/katu/ordenes")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "tipoComprobante", "FACTURA",
                                "docNumero", "123"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("DOC_INVALIDO"));
    }

    @Test
    void tecnicoTambienPuedeComprar() throws Exception {
        String t = token("tecnico@unmsm.edu.pe");
        mockMvc.perform(delete("/api/katu/carrito").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/katu/carrito/items")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("servicioId", 1, "cantidad", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadItems").value(1));
    }

    @Test
    void empresaPagaTarifaExterna() throws Exception {
        String t = token("empresa@proveedor.demo");
        mockMvc.perform(get("/api/katu/servicios/1").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(25.00));
    }

    @Test
    void facultadFueraDeAmbitoSeIgnora() throws Exception {
        String t = token("alumno@unmsm.edu.pe");
        mockMvc.perform(get("/api/katu/servicios/1").param("facultad", "F0601")
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(12.00));
    }
}
