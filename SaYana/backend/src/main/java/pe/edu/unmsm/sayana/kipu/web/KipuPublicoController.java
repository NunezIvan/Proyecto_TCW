package pe.edu.unmsm.sayana.kipu.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.kipu.dto.TramitePublicoResponse;
import pe.edu.unmsm.sayana.kipu.service.KipuCatalogoService;

@RestController
@RequestMapping("/api/kipu/publico")
@RequiredArgsConstructor
public class KipuPublicoController {

    private final KipuCatalogoService catalogoService;

    @GetMapping("/tramites")
    public List<TramitePublicoResponse> tramites(@RequestParam(required = false) String facultad,
                                                 @RequestParam(required = false) String q) {
        return catalogoService.publicos(facultad, q);
    }

    @GetMapping("/tramites/{id}")
    public TramitePublicoResponse tramite(@PathVariable Long id) {
        return catalogoService.publico(id);
    }

    @GetMapping("/tramites/{id}/plantillas/{plantillaId}/archivo")
    public ResponseEntity<byte[]> plantilla(@PathVariable Long id, @PathVariable Long plantillaId) {
        KipuCatalogoService.ArchivoPlantilla archivo = catalogoService.plantillaPublica(id, plantillaId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + archivo.nombre() + "\"")
                .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                .body(archivo.contenido());
    }
}
