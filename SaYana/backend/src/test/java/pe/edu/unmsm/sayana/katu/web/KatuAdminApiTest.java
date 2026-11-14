package pe.edu.unmsm.sayana.katu.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.util.LinkedHashMap;
import java.util.List;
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
class KatuAdminApiTest {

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

    private Map<String, Object> servicio(String codigo, String nombre) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("codigo", codigo);
        cuerpo.put("nombre", nombre);
        cuerpo.put("descripcion", "Servicio de prueba");
        cuerpo.put("tipo", "SERVICIO");
        cuerpo.put("categoriaId", 1);
        cuerpo.put("precioInterno", 10.00);
        cuerpo.put("precioExterno", 20.00);
        cuerpo.put("incluyeTramites", 0);
        cuerpo.put("activo", true);
        return cuerpo;
    }

    @Test
    void adminListaElCatalogo() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        mockMvc.perform(get("/api/katu/admin/servicios").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(48));
        mockMvc.perform(get("/api/katu/admin/packs").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
        mockMvc.perform(get("/api/katu/admin/categorias").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(7));
        mockMvc.perform(get("/api/katu/admin/precios").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void adminCreaEditaDesactivaYEliminaServicio() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        String creado = mockMvc.perform(post("/api/katu/admin/servicios")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(servicio("TEST-01", "Servicio de prueba"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("TEST-01"))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(creado, "$.id");

        mockMvc.perform(put("/api/katu/admin/servicios/{id}", id)
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(servicio("TEST-01", "Servicio editado"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Servicio editado"));

        mockMvc.perform(patch("/api/katu/admin/servicios/{id}/estado", id)
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("activo", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));

        mockMvc.perform(delete("/api/katu/admin/servicios/{id}", id)
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminCreaPackConItemsYPrecioPorFacultad() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        Map<String, Object> pack = new LinkedHashMap<>();
        pack.put("codigo", "PACK-TEST");
        pack.put("nombre", "Pack de prueba");
        pack.put("descripcion", "Prueba");
        pack.put("precio", 30.00);
        pack.put("activo", true);
        pack.put("items", List.of(
                Map.of("servicioId", 1, "cantidad", 1),
                Map.of("servicioId", 2, "cantidad", 1)));

        String creado = mockMvc.perform(post("/api/katu/admin/packs")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pack)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        Integer packId = JsonPath.read(creado, "$.id");

        Map<String, Object> precio = Map.of("servicioId", 2, "facultadCodigo", "F0620", "precio", 18.00);
        String precioCreado = mockMvc.perform(post("/api/katu/admin/precios")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(precio)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.facultadCodigo").value("F0620"))
                .andReturn().getResponse().getContentAsString();
        Integer precioId = JsonPath.read(precioCreado, "$.id");

        mockMvc.perform(post("/api/katu/admin/precios")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(precio)))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/katu/admin/precios/{id}", precioId)
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/katu/admin/packs/{id}", packId)
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isNoContent());
    }

    @Test
    void supervisorSoloLeeElMantenimiento() throws Exception {
        String t = token("supervisor@unmsm.edu.pe");
        mockMvc.perform(get("/api/katu/admin/servicios").header("Authorization", "Bearer " + t))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/katu/admin/servicios")
                        .header("Authorization", "Bearer " + t)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(servicio("TEST-02", "No permitido"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminSubeImagenYSeSirvePublicamente() throws Exception {
        String t = token("admin@unmsm.edu.pe");
        MockMultipartFile archivo = new MockMultipartFile("archivo", "prueba.png", "image/png",
                new byte[] { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A });
        String respuesta = mockMvc.perform(multipart("/api/katu/admin/imagenes")
                        .file(archivo)
                        .header("Authorization", "Bearer " + t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagen").isString())
                .andReturn().getResponse().getContentAsString();
        String ruta = JsonPath.read(respuesta, "$.imagen");
        assertThat(ruta).startsWith("/api/katu/imagenes/");
        mockMvc.perform(get(ruta))
                .andExpect(status().isOk());
    }
}
