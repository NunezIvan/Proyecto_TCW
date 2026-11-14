package pe.edu.unmsm.sayana.katu.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.katu.dto.CategoriaResponse;
import pe.edu.unmsm.sayana.katu.dto.PackResponse;
import pe.edu.unmsm.sayana.katu.dto.PaginaResponse;
import pe.edu.unmsm.sayana.katu.dto.ParaTiResponse;
import pe.edu.unmsm.sayana.katu.dto.ServicioResponse;
import pe.edu.unmsm.sayana.katu.service.KatuCatalogoService;

@RestController
@RequestMapping("/api/katu")
@RequiredArgsConstructor
public class KatuCatalogoController {

    private final KatuCatalogoService catalogoService;

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return catalogoService.categorias();
    }

    @GetMapping("/para-ti")
    public ParaTiResponse paraTi(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String facultad,
            Authentication authentication) {
        return catalogoService.paraTi(usuarioId(authentication), q, facultad);
    }

    @GetMapping("/catalogo")
    public PaginaResponse<ServicioResponse> catalogo(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String orden,
            @RequestParam(required = false) String facultad,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "9") int tamano,
            Authentication authentication) {
        return catalogoService.catalogo(usuarioId(authentication), q, categoria, tipo, orden, pagina, tamano,
                facultad);
    }

    @GetMapping("/servicios/{id}")
    public ServicioResponse servicio(@PathVariable Long id,
                                     @RequestParam(required = false) String facultad,
                                     Authentication authentication) {
        return catalogoService.servicio(id, usuarioId(authentication), facultad);
    }

    @GetMapping("/packs")
    public List<PackResponse> packs(@RequestParam(required = false) String facultad,
                                    Authentication authentication) {
        return catalogoService.packs(usuarioId(authentication), facultad);
    }

    @GetMapping("/packs/{id}")
    public PackResponse pack(@PathVariable Long id,
                             @RequestParam(required = false) String facultad,
                             Authentication authentication) {
        return catalogoService.pack(id, usuarioId(authentication), facultad);
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}
